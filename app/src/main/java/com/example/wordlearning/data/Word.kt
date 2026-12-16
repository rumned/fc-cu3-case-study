package com.example.wordlearning.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "words")            // Room label that says "make a database table from this class".
data class Word(
    @PrimaryKey(autoGenerate = true)    // Room numbers each row for you
    val id: Int = 0,
    val title: String,
    val meaning: String,
    val synonyms: String = "",
    val details: String = "",
    val isCompleted: Boolean = false,   // false = New tab, true = Completed tab
    val createdAt: Long = System.currentTimeMillis()  // used for Sort by Date
)