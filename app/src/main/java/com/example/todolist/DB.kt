package com.example.todolist

import android.content.Context
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Delete
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.Update
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn

@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val email: String,
    val password: String
)

@Entity(tableName = "tasks")
data class TaskEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val userId: Int,
    val title: String,
    val category: String,
    val note: String,
    val dateTime: String,
    val isCompleted: Boolean = false
)

@Entity(tableName = "categories")
data class CategoryEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val name: String
)

@Dao
interface UserDao {

    @Insert
    suspend fun insert(user: UserEntity)

    @Query("SELECT * FROM users WHERE email = :email AND password = :password")
    suspend fun login(email: String, password: String): UserEntity?

    @Query("SELECT * FROM users WHERE email = :email")
    suspend fun checkEmail(email: String): UserEntity?
}

@Dao
interface TaskDao {

    @Insert
    suspend fun insert(task: TaskEntity)

    @Update
    suspend fun update(task: TaskEntity)

    @Delete
    suspend fun delete(task: TaskEntity)

    @Query("SELECT * FROM tasks WHERE userId = :userId AND isCompleted = 0")
    fun getActiveTasks(userId: Int): Flow<List<TaskEntity>>

    @Query("SELECT * FROM tasks WHERE userId = :userId AND isCompleted = 1")
    fun getCompletedTasks(userId: Int): Flow<List<TaskEntity>>

    @Query("""
        SELECT * FROM tasks
        WHERE userId = :userId AND
        (title LIKE '%' || :query || '%'
        OR category LIKE '%' || :query || '%'
        OR note LIKE '%' || :query || '%')
    """)
    fun search(userId: Int, query: String): Flow<List<TaskEntity>>

    @Query("SELECT * FROM tasks WHERE id = :taskId")
    suspend fun getTaskById(taskId: Int): TaskEntity?
}


@Database(
    entities = [UserEntity::class, TaskEntity::class, CategoryEntity::class],
    version = 1
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun userDao(): UserDao
    abstract fun taskDao(): TaskDao

    companion object {
        @Volatile private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "todo_db"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}


class TodoRepository(private val db: AppDatabase) {

    private val userDao = db.userDao()
    private val taskDao = db.taskDao()

    suspend fun register(email: String, password: String) {
        userDao.insert(UserEntity(email = email, password = password))
    }

    suspend fun login(email: String, password: String)
            = userDao.login(email, password)

    fun getActiveTasks(userId: Int) =
        taskDao.getActiveTasks(userId)

    fun getCompletedTasks(userId: Int) =
        taskDao.getCompletedTasks(userId)

    fun search(userId: Int, query: String) =
        taskDao.search(userId, query)

    suspend fun insertTask(task: TaskEntity) =
        taskDao.insert(task)

    suspend fun updateTask(task: TaskEntity) =
        taskDao.update(task)

    suspend fun deleteTask(task: TaskEntity) =
        taskDao.delete(task)

    suspend fun getTaskById(taskId: Int) =
        taskDao.getTaskById(taskId)
}


class LoginViewModel(
    private val repository: TodoRepository
) : ViewModel() {

    private val _errorMessage = MutableStateFlow("")
    val errorMessage: StateFlow<String> = _errorMessage.asStateFlow()

    fun login(
        email: String,
        password: String,
        onSuccess: (UserEntity) -> Unit
    ) {
        viewModelScope.launch {

            if (!email.contains("@")) {
                _errorMessage.value = "Email must contain @"
                return@launch
            }

            if (password.length < 6) {
                _errorMessage.value = "Password must be at least 6 characters"
                return@launch
            }

            val user = repository.login(email, password)

            if (user != null) {
                onSuccess(user)
            } else {
                _errorMessage.value = "Invalid credentials"
            }
        }
    }
}

class HomeViewModel(
    private val repository: TodoRepository,
    private val userId: Int
) : ViewModel() {

    val activeTasks = repository
        .getActiveTasks(userId)
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    val completedTasks = repository
        .getCompletedTasks(userId)
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    fun addTask(
        title: String,
        category: String,
        note: String,
        dateTime: String
    ) {
        viewModelScope.launch {
            repository.insertTask(
                TaskEntity(
                    userId = userId,
                    title = title,
                    category = category,
                    note = note,
                    dateTime = dateTime
                )
            )
        }
    }

    fun completeTask(task: TaskEntity) {
        viewModelScope.launch {
            repository.updateTask(
                task.copy(isCompleted = true)
            )
        }
    }

    fun deleteTask(task: TaskEntity) {
        viewModelScope.launch {
            repository.deleteTask(task)
        }
    }
    private val _searchQuery = MutableStateFlow("")
    val searchQuery = _searchQuery

    val searchResults = _searchQuery
        .flatMapLatest { query ->
            if (query.isBlank()) {
                flowOf(emptyList())
            } else {
                repository.search(userId, query)
            }
        }
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }
}


class SearchViewModel(
    private val repository: TodoRepository,
    private val userId: Int
) : ViewModel() {

    private val _query = MutableStateFlow("")
    val query = _query

    val results = _query
        .flatMapLatest { text ->
            if (text.isBlank()) {
                flowOf(emptyList())
            } else {
                repository.search(userId, text)
            }
        }
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    fun updateQuery(text: String) {
        _query.value = text
    }
}


//------session---------

fun saveSession(context: Context, userId: Int) {
    val pref = context.getSharedPreferences("session", Context.MODE_PRIVATE)
    pref.edit().putInt("userId", userId).apply()
}

fun getSession(context: Context): Int {
    val pref = context.getSharedPreferences("session", Context.MODE_PRIVATE)
    return pref.getInt("userId", -1)
}

fun clearSession(context: Context) {
    val pref = context.getSharedPreferences("session", Context.MODE_PRIVATE)
    pref.edit().clear().apply()
}