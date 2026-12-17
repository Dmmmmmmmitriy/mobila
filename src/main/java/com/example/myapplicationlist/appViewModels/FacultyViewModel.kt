package com.example.myapplicationlist.appViewModels

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import com.example.myapplicationlist.data.Faculty
import com.example.myapplicationlist.data.Group
import com.example.myapplicationlist.data.Student
import com.example.myapplicationlist.repository.MainRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow

class FacultyViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = MainRepository.getInstance(application)

    val allFaculties: Flow<List<Faculty>> = repository.allFaculties
    val currentFaculty: StateFlow<Faculty?> = repository.currentFaculty

    fun appendFaculty(name: String) = repository.addFaculty(name)
    fun updateFaculty(faculty: Faculty) = repository.updateFaculty(faculty)
    fun deleteFaculty(faculty: Faculty) = repository.deleteFaculty(faculty)
    fun setCurrentFaculty(faculty: Faculty?) = repository.setCurrentFaculty(faculty)

    fun groupsOfFaculty(facultyId: Int): Flow<List<Group>> = repository.groupsOfFaculty(facultyId)
    fun addGroup(facultyId: Int, name: String) = repository.addGroup(facultyId, name)
    fun deleteGroup(group: Group) = repository.deleteGroup(group)

    fun studentsOfGroup(groupId: Int): Flow<List<Student>> = repository.studentsOfGroup(groupId)
    fun addStudent(groupId: Int, name: String, surname: String) = repository.addStudent(groupId, name, surname)
    fun updateStudent(student: Student) = repository.updateStudent(student)
    fun deleteStudent(student: Student) = repository.deleteStudent(student)
    suspend fun studentById(id: Int): Student? = repository.studentById(id)
}