package com.example.myapplicationlist.fragments

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.myapplicationlist.R
import com.example.myapplicationlist.data.Faculty

class FacultyAdapter(
    private val onItemClick: (Faculty) -> Unit,
    private val onItemLongClick: (Faculty) -> Unit
) : RecyclerView.Adapter<FacultyAdapter.FacultyViewHolder>() {

    private var faculties: List<Faculty> = emptyList()
    private var selectedId: Int? = null

    fun submitList(list: List<Faculty>) {
        faculties = list
        notifyDataSetChanged()
    }

    fun setSelectedId(id: Int?) {
        val oldId = selectedId
        selectedId = id
        faculties.forEachIndexed { index, faculty ->
            if (faculty.id == oldId || faculty.id == id) {
                notifyItemChanged(index)
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): FacultyViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_faculty, parent, false)
        return FacultyViewHolder(view)
    }

    override fun onBindViewHolder(holder: FacultyViewHolder, position: Int) {
        holder.bind(faculties[position])
    }

    override fun getItemCount(): Int = faculties.size

    inner class FacultyViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val tvName: TextView = itemView.findViewById(R.id.tvFacultyName)

        fun bind(faculty: Faculty) {
            tvName.text = faculty.name
            val isSelected = faculty.id == selectedId
            itemView.setBackgroundColor(
                if (isSelected) Color.parseColor("#334CAF50") else Color.TRANSPARENT
            )
            itemView.setOnClickListener { onItemClick(faculty) }
            itemView.setOnLongClickListener {
                onItemLongClick(faculty)
                true
            }
        }
    }
}