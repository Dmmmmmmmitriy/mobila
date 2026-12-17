package com.example.myapplicationlist.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "faculties")
data class Faculty(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    var name: String = ""
)