package com.example.wordlearning.data   // package is like a big folder

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface WordDao {
    @Insert
    suspend fun insert(word: Word)

    @Query("SELECT * FROM words")
    fun getAllWords(): Flow<List<Word>>

    @Query("SELECT * FROM words WHERE id = :id")
    fun getWord(id: Int): Flow<Word?>

    @Update
    suspend fun update(word: Word)

    @Delete
    suspend fun delete(word: Word)
}