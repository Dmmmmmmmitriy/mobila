package com.example.myapplicationlist.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import com.example.myapplicationlist.R
import com.example.myapplicationlist.appViewModels.FacultyViewModel
import com.example.myapplicationlist.data.Student
import kotlinx.coroutines.launch

class StudentEditFragment : Fragment() {

    private val viewModel: FacultyViewModel by lazy {
        ViewModelProvider(
            this,
            ViewModelProvider.AndroidViewModelFactory.getInstance(requireActivity().application)
        )[FacultyViewModel::class.java]
    }

    private var groupId: Int = 0
    private var studentId: Int = -1
    private var loadedStudent: Student? = null

    private lateinit var etName: EditText
    private lateinit var etSurname: EditText
    private lateinit var btnSave: Button
    private lateinit var btnDeleteStudent: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        arguments?.let {
            groupId = it.getInt(ARG_GROUP_ID)
            studentId = it.getInt(ARG_STUDENT_ID, -1)
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_student_edit, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        etName = view.findViewById(R.id.etStudentName)
        etSurname = view.findViewById(R.id.etStudentSurname)
        btnSave = view.findViewById(R.id.btnSaveStudent)
        btnDeleteStudent = view.findViewById(R.id.btnDeleteStudent)

        if (studentId == -1) {
            btnDeleteStudent.visibility = View.GONE
        } else {
            viewLifecycleOwner.lifecycleScope.launch {
                viewModel.studentById(studentId)?.let { student ->
                    loadedStudent = student
                    etName.setText(student.name)
                    etSurname.setText(student.surname)
                }
            }
        }

        btnSave.setOnClickListener {
            val name = etName.text.toString().trim()
            val surname = etSurname.text.toString().trim()
            if (name.isEmpty()) {
                etName.error = "Введите имя"
                return@setOnClickListener
            }
            if (surname.isEmpty()) {
                etSurname.error = "Введите фамилию"
                return@setOnClickListener
            }
            val existing = loadedStudent
            if (existing == null) {
                viewModel.addStudent(groupId, name, surname)
            } else {
                viewModel.updateStudent(existing.copy(name = name, surname = surname))
            }
            parentFragmentManager.popBackStack()
        }

        btnDeleteStudent.setOnClickListener {
            loadedStudent?.let { viewModel.deleteStudent(it) }
            parentFragmentManager.popBackStack()
        }
    }

    companion object {
        private const val ARG_GROUP_ID = "group_id"
        private const val ARG_STUDENT_ID = "student_id"

        @JvmStatic
        fun newInstance(groupId: Int, studentId: Int) = StudentEditFragment().apply {
            arguments = Bundle().apply {
                putInt(ARG_GROUP_ID, groupId)
                putInt(ARG_STUDENT_ID, studentId)
            }
        }
    }
}