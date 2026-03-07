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

// กำหนดให้ class นี้เป็นตารางใน database ชื่อ users
@Entity(tableName = "users")
data class UserEntity(

    // Primary Key ของตาราง และให้ auto generate id
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,

    // email ของ user
    val email: String,

    // password ของ user
    val password: String
)


// ตาราง tasks ใช้เก็บรายการ task
@Entity(tableName = "tasks")
data class TaskEntity(

    // Primary Key ของ task
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    // id ของ user เจ้าของ task
    val userId: Int,
    // ชื่อ task
    val title: String,
    // หมวดหมู่
    val category: String,
    // รายละเอียด
    val note: String,
    // วันเวลา
    val dateTime: String,
    // สถานะเสร็จหรือยัง
    val isCompleted: Boolean = false
)


// ตารางเก็บหมวดหมู่
@Entity(tableName = "categories")
data class CategoryEntity(
    // Primary Key
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    // ชื่อหมวดหมู่
    val name: String
)


@Dao
interface UserDao {

    // Insert user ลง database
    @Insert
    suspend fun insert(user: UserEntity)

    // Query ตรวจสอบ login
    @Query("SELECT * FROM users WHERE email = :email AND password = :password")
    suspend fun login(email: String, password: String): UserEntity?

    // เช็คว่า email ซ้ำไหม
    @Query("SELECT * FROM users WHERE email = :email")
    suspend fun checkEmail(email: String): UserEntity?
}


@Dao
interface TaskDao {

    // เพิ่ม task
    @Insert
    suspend fun insert(task: TaskEntity)

    // อัพเดท task
    @Update
    suspend fun update(task: TaskEntity)

    // ลบ task
    @Delete
    suspend fun delete(task: TaskEntity)

    //ดึง task ที่ยังไม่เสร็จ
    @Query("SELECT * FROM tasks WHERE userId = :userId AND isCompleted = 0")
    fun getActiveTasks(userId: Int): Flow<List<TaskEntity>>
    //ดึง task ที่เสร็จแล้ว
    @Query("SELECT * FROM tasks WHERE userId = :userId AND isCompleted = 1")
    fun getCompletedTasks(userId: Int): Flow<List<TaskEntity>>
    //Search Task
    @Query("""
        SELECT * FROM tasks
        WHERE userId = :userId AND
        (title LIKE '%' || :query || '%'
        OR category LIKE '%' || :query || '%'
        OR note LIKE '%' || :query || '%')
    """)
    fun search(userId: Int, query: String): Flow<List<TaskEntity>>
    //ดึง task ตาม id
    @Query("SELECT * FROM tasks WHERE id = :taskId")
    suspend fun getTaskById(taskId: Int): TaskEntity?
}

//---------------Database--------------------
@Database(
    entities = [UserEntity::class, TaskEntity::class, CategoryEntity::class],
    version = 1
)
abstract class AppDatabase : RoomDatabase() {
    //ใช้เรียก Dao
    abstract fun userDao(): UserDao
    abstract fun taskDao(): TaskDao

    //ป้องกันการสร้าง database หลายครั้ง
    companion object {
        @Volatile private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder( //สร้าง database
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

//Repository เป็น ตัวกลางระหว่าง ViewModel กับ Database
class TodoRepository(private val db: AppDatabase) {

    private val userDao = db.userDao()
    private val taskDao = db.taskDao()

    //สมัครสมาชิก
    suspend fun register(email: String, password: String) {
        userDao.insert(UserEntity(email = email, password = password))
    }
    //Login
    suspend fun login(email: String, password: String)
            = userDao.login(email, password)

    //task function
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

//ViewModel สำหรับ login
class LoginViewModel(
    private val repository: TodoRepository
) : ViewModel() {
//ใช้ส่ง error ไป UI
    private val _errorMessage = MutableStateFlow("")
    val errorMessage: StateFlow<String> = _errorMessage.asStateFlow()

    //login function
    fun login(
        email: String,
        password: String,
        onSuccess: (UserEntity) -> Unit
    ) {
        viewModelScope.launch {
            //ตรวจ email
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


//---------------HomeViewModel----------------------
class HomeViewModel(
    private val repository: TodoRepository,
    private val userId: Int
) : ViewModel() {
    //ใช้ Flow เพื่อให้ UI update อัตโนมัติ
    val activeTasks = repository
        .getActiveTasks(userId)
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    //Completed Tasks
    val completedTasks = repository
        .getCompletedTasks(userId)
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    //สร้าง task ใหม่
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

    //เปลี่ยนสถานะเป็นเสร็จ
    fun completeTask(task: TaskEntity) {
        viewModelScope.launch {
            repository.updateTask(
                task.copy(isCompleted = true)
            )
        }
    }

    //Delete Task
    fun deleteTask(task: TaskEntity) {
        viewModelScope.launch {
            repository.deleteTask(task)
        }
    }

    //Search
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

//--------------------SearchViewModel----------------------------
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


//-------------------------session--------------------------

//เก็บ userId ลง SharedPreferences
fun saveSession(context: Context, userId: Int) {
    val pref = context.getSharedPreferences("session", Context.MODE_PRIVATE)
    pref.edit().putInt("userId", userId).apply()
}
//อ่าน userId
fun getSession(context: Context): Int {
    val pref = context.getSharedPreferences("session", Context.MODE_PRIVATE)
    return pref.getInt("userId", -1)
}
//logout
fun clearSession(context: Context) {
    val pref = context.getSharedPreferences("session", Context.MODE_PRIVATE)
    pref.edit().clear().apply()
}