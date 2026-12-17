package com.example.myapplicationlist.fragments

import androidx.fragment.app.Fragment
import androidx.viewpager2.adapter.FragmentStateAdapter
import com.example.myapplicationlist.data.Group

class GroupsPagerAdapter(fragment: Fragment) : FragmentStateAdapter(fragment) {

    private var groups: List<Group> = emptyList()

    fun submitList(list: List<Group>) {
        groups = list
        notifyDataSetChanged()
    }

    fun getGroupName(position: Int): String = groups.getOrNull(position)?.name ?: ""

    fun getGroupAt(position: Int): Group? = groups.getOrNull(position)

    override fun getItemCount(): Int = groups.size

    override fun getItemId(position: Int): Long = groups[position].id.toLong()

    override fun containsItem(itemId: Long): Boolean = groups.any { it.id.toLong() == itemId }

    override fun createFragment(position: Int): Fragment {
        return StudentsFragment.newInstance(groups[position].id)
    }
}