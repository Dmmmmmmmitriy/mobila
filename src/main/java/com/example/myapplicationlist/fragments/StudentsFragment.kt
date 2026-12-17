package com.example.myapplicationlist.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.myapplicationlist.R
import com.example.myapplicationlist.appViewModels.FacultyViewModel
import kotlinx.coroutines.launch

class StudentsFragment : Fragment() {

    private val viewModel: FacultyViewModel by lazy {
        ViewModelProvider(
            this,
            ViewModelProvider.AndroidViewModelFactory.getInstance(requireActivity().application)
        )[FacultyViewModel::class.java]
    }

    private var groupId: Int = 0
    private lateinit var recyclerView: RecyclerView
    private lateinit var btnAddStudent: Button
    private lateinit var adapter: StudentAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        groupId = arguments?.getInt(ARG_GROUP_ID) ?: 0
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_students, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        recyclerView = view.findViewById(R.id.recyclerViewStudents)
        btnAddStudent = view.findViewById(R.id.btnAddStudent)

        adapter = StudentAdapter { student -> openStudent(student.id) }
        recyclerView.layoutManager = LinearLayoutManager(requireContext())
        recyclerView.adapter = adapter

        btnAddStudent.setOnClickListener { openStudent(-1) }

        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.studentsOfGroup(groupId).collect { list ->
                adapter.submitList(list)
            }
        }
    }

    private fun openStudent(studentId: Int) {
        requireActivity().supportFragmentManager.beginTransaction()
            .replace(R.id.fragmentContainer, StudentEditFragment.newInstance(groupId, studentId))
            .addToBackStack(null)
            .commit()
    }

    companion object {
        private const val ARG_GROUP_ID = "group_id"

        @JvmStatic
        fun newInstance(groupId: Int) = StudentsFragment().apply {
            arguments = Bundle().apply {
                putInt(ARG_GROUP_ID, groupId)
            }
        }
    }
}