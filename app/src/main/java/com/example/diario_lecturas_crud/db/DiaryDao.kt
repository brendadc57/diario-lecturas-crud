package com.example.diario_lecturas_crud.db

import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.example.diario_lecturas_crud.db.models.Entry

@Dao
interface DiaryDao {

    @Insert
    fun insertEntry(entry: Entry)

    @Update
    fun updateEntry(entry: Entry)

    @Query("DELETE FROM entry WHERE id = :entryId")
    fun deleteEntry(entryId: Int)

    @Query("SELECT * FROM entry")
    fun all(): LiveData<List<Entry>>

    @Query("SELECT * FROM entry WHERE id = :entryId")
    suspend fun findById(entryId: Int): Entry
}
