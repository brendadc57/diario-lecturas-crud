package com.example.diario_lecturas_crud.repository

import androidx.lifecycle.LiveData
import com.example.diario_lecturas_crud.db.DiaryDao
import com.example.diario_lecturas_crud.db.models.Entry


class DiaryRepository(private val diaryDao: DiaryDao) {

    suspend fun insert(entry: Entry) {
        diaryDao.insertEntry(entry)
    }

    suspend fun update(entry: Entry) {
        diaryDao.updateEntry(entry)
    }

    suspend fun delete(entryId: Int) {
        diaryDao.deleteEntry(entryId)
    }

    fun all(): LiveData<List<Entry>> {
        return diaryDao.all()
    }

    suspend fun findById(entryId: Int): Entry {
        return diaryDao.findById(entryId)
    }
}
