package com.example.diario_lecturas_crud.states

import com.example.diario_lecturas_crud.db.models.Entry

data class DiaryState(
    val bookTitle: String = "",
    val authorName: String = "",
    val rating: Int = 0,
    val text: String = "",
    val showDialog: Boolean = false,
    val entries: List<Entry> = emptyList(),
    val editingEntryId: Int? = null,
    val readOnly: Boolean = false
)
