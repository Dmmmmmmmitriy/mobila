package com.example.myapplicationlist.repository

import android.content.Context
import com.example.myapplicationlist.data.AppDatabase
import com.example.myapplicationlist.data.Faculty
import com.example.myapplicationlist.data.Group
import com.example.myapplicationlist.data.Student
import com.example.myapplicationlist.dao.FacultyDao
import com.example.myapplicationlist.dao.GroupDao
import com.example.myapplicationlist.dao.StudentDao
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class MainRepository private constructor(context: Context) {

    private val facultyDao: FacultyDao
    private val groupDao: GroupDao
    private val studentDao: StudentDao
    private val scope = CoroutineScope(Dispatchers.IO)

    val allFaculties: Flow<List<Faculty>>

    private val _currentFaculty = MutableStateFlow<Faculty?>(null)
    val currentFaculty: StateFlow<Faculty?> = _currentFaculty

    companion object {
        @Volatile
        private var INSTANCE: MainRepository? = null

        fun getInstance(context: Context): MainRepository {
            return INSTANCE ?: synchronized(this) {
                val instance = MainRepository(context)
                INSTANCE = instance
                instance
            }
        }
    }

    init {
        val db = AppDatabase.getDatabase(context)
        facultyDao = db.facultyDao()
        groupDao = db.groupDao()
        studentDao = db.studentDao()
        allFaculties = facultyDao.getAll()
    }

    fun addFaculty(name: String) {
        scope.launch { facultyDao.insert(Faculty(name = name)) }
    }

    fun updateFaculty(faculty: Faculty) {
        scope.launch { facultyDao.update(faculty) }
    }

    fun deleteFaculty(faculty: Faculty) {
        scope.launch {
            facultyDao.delete(faculty)
            _currentFaculty.value = null
        }
    }

    fun setCurrentFaculty(faculty: Faculty?) {
        _currentFaculty.value = faculty
    }

    fun groupsOfFaculty(facultyId: Int): Flow<List<Group>> = groupDao.getGroupsByFaculty(facultyId)

    fun addGroup(facultyId: Int, name: String) {
        scope.launch { groupDao.insert(Group(facultyId = facultyId, name = name)) }
    }

    fun deleteGroup(group: Group) {
        scope.launch { groupDao.delete(group) }
    }

    fun studentsOfGroup(groupId: Int): Flow<List<Student>> = studentDao.getStudentsByGroup(groupId)

    fun addStudent(groupId: Int, name: String, surname: String) {
        scope.launch {
            studentDao.insert(Student(groupId = groupId, name = name, surname = surname))
        }
    }

    fun updateStudent(student: Student) {
        scope.launch { studentDao.update(student) }
    }

    fun deleteStudent(student: Student) {
        scope.launch { studentDao.delete(student) }
    }

    suspend fun studentById(id: Int): Student? = studentDao.getById(id)
}