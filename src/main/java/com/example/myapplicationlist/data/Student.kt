package com.example.myapplicationlist.data

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "students",
    foreignKeys = [ForeignKey(
        entity = Group::class,
        parentColumns = ["id"],
        childColumns = ["groupId"],
        onDelete = ForeignKey.CASCADE
    )],
    indices = [Index("groupId")]
)
data class Student(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val groupId: Int,
    var name: String = "",
    var surname: String = ""
)