package com.example.myapplicationlist.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.myapplicationlist.data.Faculty
import kotlinx.coroutines.flow.Flow

@Dao
interface FacultyDao {
    @Query("SELECT * FROM faculties")
    fun getAll(): Flow<List<Faculty>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(faculty: Faculty)

    @Update
    suspend fun update(faculty: Faculty)

    @Delete
    suspend fun delete(faculty: Faculty)
}