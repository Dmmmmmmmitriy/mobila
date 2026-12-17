package com.example.myapplicationlist.fragments

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.myapplicationlist.R
import com.example.myapplicationlist.data.Group

class GroupAdapter(
    private val onItemClick: (Group) -> Unit
) : RecyclerView.Adapter<GroupAdapter.GroupViewHolder>() {

    private var groups: List<Group> = emptyList()
    private var selectedId: Int? = null

    fun submitList(list: List<Group>) {
        groups = list
        notifyDataSetChanged()
    }

    fun setSelectedId(id: Int?) {
        val oldId = selectedId
        selectedId = id
        groups.forEachIndexed { index, group ->
            if (group.id == oldId || group.id == id) {
                notifyItemChanged(index)
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): GroupViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_group, parent, false)
        return GroupViewHolder(view)
    }

    override fun onBindViewHolder(holder: GroupViewHolder, position: Int) {
        holder.bind(groups[position])
    }

    override fun getItemCount(): Int = groups.size

    inner class GroupViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val tvName: TextView = itemView.findViewById(R.id.tvGroupName)

        fun bind(group: Group) {
            tvName.text = group.name
            val isSelected = group.id == selectedId
            itemView.setBackgroundColor(
                if (isSelected) Color.parseColor("#334CAF50") else Color.TRANSPARENT
            )
            itemView.setOnClickListener { onItemClick(group) }
        }
    }
}