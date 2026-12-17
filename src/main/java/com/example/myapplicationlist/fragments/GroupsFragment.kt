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
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.viewpager2.widget.ViewPager2
import com.example.myapplicationlist.R
import com.example.myapplicationlist.appViewModels.FacultyViewModel
import com.google.android.material.tabs.TabLayout
import com.google.android.material.tabs.TabLayoutMediator
import kotlinx.coroutines.launch

class GroupsFragment : Fragment() {

    private val viewModel: FacultyViewModel by lazy {
        ViewModelProvider(
            this,
            ViewModelProvider.AndroidViewModelFactory.getInstance(requireActivity().application)
        )[FacultyViewModel::class.java]
    }

    private var facultyId: Int = 0
    private var facultyName: String = ""

    private lateinit var tvFacultyHeader: TextView
    private lateinit var tabLayout: TabLayout
    private lateinit var viewPager: ViewPager2
    private lateinit var tvEmptyGroups: TextView
    private lateinit var etGroupName: EditText
    private lateinit var btnAddGroup: Button
    private lateinit var btnDeleteGroup: Button

    private lateinit var pagerAdapter: GroupsPagerAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        arguments?.let {
            facultyId = it.getInt(ARG_FACULTY_ID)
            facultyName = it.getString(ARG_FACULTY_NAME, "")
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_groups, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        tvFacultyHeader = view.findViewById(R.id.tvFacultyHeader)
        tabLayout = view.findViewById(R.id.tabLayout)
        viewPager = view.findViewById(R.id.viewPager)
        tvEmptyGroups = view.findViewById(R.id.tvEmptyGroups)
        etGroupName = view.findViewById(R.id.etGroupName)
        btnAddGroup = view.findViewById(R.id.btnAddGroup)
        btnDeleteGroup = view.findViewById(R.id.btnDeleteGroup)

        tvFacultyHeader.text = facultyName

        pagerAdapter = GroupsPagerAdapter(this)
        viewPager.adapter = pagerAdapter

        TabLayoutMediator(tabLayout, viewPager) { tab, position ->
            tab.text = pagerAdapter.getGroupName(position)
        }.attach()

        btnAddGroup.setOnClickListener {
            val name = etGroupName.text.toString().trim()
            if (name.isEmpty()) {
                etGroupName.error = "Введите название группы"
                return@setOnClickListener
            }
            viewModel.addGroup(facultyId, name)
            etGroupName.text.clear()
            Toast.makeText(requireContext(), "Группа добавлена", Toast.LENGTH_SHORT).show()
        }

        btnDeleteGroup.setOnClickListener {
            val group = pagerAdapter.getGroupAt(viewPager.currentItem)
            if (group == null) {
                Toast.makeText(requireContext(), "Нет групп для удаления", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            viewModel.deleteGroup(group)
            Toast.makeText(requireContext(), "Группа удалена", Toast.LENGTH_SHORT).show()
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.groupsOfFaculty(facultyId).collect { groups ->
                pagerAdapter.submitList(groups)
                tvEmptyGroups.visibility = if (groups.isEmpty()) View.VISIBLE else View.GONE
            }
        }
    }

    companion object {
        private const val ARG_FACULTY_ID = "faculty_id"
        private const val ARG_FACULTY_NAME = "faculty_name"

        @JvmStatic
        fun newInstance(facultyId: Int, facultyName: String) = GroupsFragment().apply {
            arguments = Bundle().apply {
                putInt(ARG_FACULTY_ID, facultyId)
                putString(ARG_FACULTY_NAME, facultyName)
            }
        }
    }
}