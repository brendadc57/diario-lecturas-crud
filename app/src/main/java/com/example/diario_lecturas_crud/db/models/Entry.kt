package com.example.diario_lecturas_crud.db.models

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.ColumnInfo

@Entity(tableName = "entry")
data class Entry(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "id")
    var id: Int? = null,

    @ColumnInfo(name = "bookTitle")
    var bookTitle: String,

    @ColumnInfo(name = "authorName")
    var authorName: String,

    @ColumnInfo(name = "rating")
    var rating: Int,

    @ColumnInfo(name = "text")
    var text: String,

    @ColumnInfo(name = "timestamp")
    var timestamp: Long
)