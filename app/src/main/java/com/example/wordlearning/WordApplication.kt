package com.example.wordlearning

import android.app.Application
import androidx.room.Room
import com.example.wordlearning.data.WordDatabase

class WordApplication : Application()
{
    val database: WordDatabase by lazy {
        Room.databaseBuilder(this, WordDatabase::class.java, "word_database").build()
    }
}