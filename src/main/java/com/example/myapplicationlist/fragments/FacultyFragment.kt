package com.example.myapplicationlist.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.myapplicationlist.R
import com.example.myapplicationlist.appViewModels.FacultyViewModel
import com.example.myapplicationlist.data.Faculty
import kotlinx.coroutines.launch

class FacultyFragment : Fragment() {

    private val viewModel: FacultyViewModel by lazy {
        ViewModelProvider(
            this,
            ViewModelProvider.AndroidViewModelFactory.getInstance(requireActivity().application)
        )[FacultyViewModel::class.java]
    }

    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: FacultyAdapter
    private lateinit var etInput: EditText
    private lateinit var btnAdd: Button
    private lateinit var btnUpdate: Button
    private lateinit var btnDelete: Button
    private lateinit var tvSelectedInfo: TextView

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_faculty, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        recyclerView = view.findViewById(R.id.recyclerView)
        etInput = view.findViewById(R.id.etFacultyName)
        btnAdd = view.findViewById(R.id.btnAdd)
        btnUpdate = view.findViewById(R.id.btnUpdate)
        btnDelete = view.findViewById(R.id.btnDelete)
        tvSelectedInfo = view.findViewById(R.id.tvSelectedInfo)

        setupRecyclerView()
        setupButtons()
        observeViewModel()
    }

    private fun setupRecyclerView() {
        adapter = FacultyAdapter(
            onItemClick = { faculty -> openGroups(faculty) },
            onItemLongClick = { faculty -> viewModel.setCurrentFaculty(faculty) }
        )
        recyclerView.layoutManager = LinearLayoutManager(requireContext())
        recyclerView.adapter = adapter
    }

    private fun openGroups(faculty: Faculty) {
        parentFragmentManager.beginTransaction()
            .replace(R.id.fragmentContainer, GroupsFragment.newInstance(faculty.id, faculty.name))
            .addToBackStack(null)
            .commit()
    }

    private fun setupButtons() {
        btnAdd.setOnClickListener {
            val name = etInput.text.toString().trim()
            if (!validateName(name)) return@setOnClickListener
            viewModel.appendFaculty(name)
            etInput.text.clear()
            Toast.makeText(requireContext(), "Факультет добавлен", Toast.LENGTH_SHORT).show()
        }

        btnUpdate.setOnClickListener {
            val faculty = viewModel.currentFaculty.value ?: run {
                Toast.makeText(requireContext(), "Сначала выберите факультет долгим нажатием", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            val name = etInput.text.toString().trim()
            if (!validateName(name)) return@setOnClickListener
            viewModel.updateFaculty(faculty.copy(name = name))
            etInput.text.clear()
            Toast.makeText(requireContext(), "Факультет обновлён", Toast.LENGTH_SHORT).show()
        }

        btnDelete.setOnClickListener {
            val faculty = viewModel.currentFaculty.value ?: run {
                Toast.makeText(requireContext(), "Сначала выберите факультет долгим нажатием", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            viewModel.deleteFaculty(faculty)
            etInput.text.clear()
            Toast.makeText(requireContext(), "Факультет удалён вместе с группами", Toast.LENGTH_SHORT).show()
        }
    }

    private fun observeViewModel() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    viewModel.allFaculties.collect { list ->
                        adapter.submitList(list)
                    }
                }
                launch {
                    viewModel.currentFaculty.collect { faculty ->
                        adapter.setSelectedId(faculty?.id)
                        tvSelectedInfo.text = if (faculty != null) {
                            "Выбрано: ${faculty.name}"
                        } else {
                            "Ничего не выбрано"
                        }
                    }
                }
            }
        }
    }

    private fun validateName(name: String): Boolean {
        if (name.isEmpty()) {
            showError("Введите название")
            return false
        }
        if (name.length < 2) {
            showError("Название слишком короткое (минимум 2 символа)")
            return false
        }
        if (name.length > 50) {
            showError("Название слишком длинное (максимум 50 символов)")
            return false
        }
        val pattern = Regex("^[\\p{L}\\p{N}\\s\\-]+$")
        if (!pattern.matches(name)) {
            showError("Название должно содержать только буквы, цифры, пробелы и дефисы")
            return false
        }
        return true
    }

    private fun showError(message: String) {
        etInput.error = message
        etInput.requestFocus()
    }

    companion object {
        @JvmStatic
        fun newInstance() = FacultyFragment()
    }
}