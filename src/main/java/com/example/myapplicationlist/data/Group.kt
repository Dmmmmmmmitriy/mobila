package com.example.myapplicationlist.data

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "groups",
    foreignKeys = [ForeignKey(
        entity = Faculty::class,
        parentColumns = ["id"],
        childColumns = ["facultyId"],
        onDelete = ForeignKey.CASCADE
    )],
    indices = [Index("facultyId")]
)
data class Group(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val facultyId: Int,
    var name: String = ""
)