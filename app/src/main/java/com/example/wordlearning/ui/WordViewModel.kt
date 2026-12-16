package com.example.wordlearning.ui

import androidx.lifecycle.LiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.asLiveData
import com.example.wordlearning.data.Word
import com.example.wordlearning.data.WordDao

class WordViewModel(private val wordDao: WordDao) : ViewModel()
{
    val allWords: LiveData<List<Word>> = wordDao.getAllWords().asLiveData()

    var showCompleted = false
    var sortByTitle = true
    var ascending = true

    fun getWord(id: Int): LiveData<Word?> = wordDao.getWord(id).asLiveData()

    suspend fun addWord(word: Word) = wordDao.insert(word)
    suspend fun updateWord(word: Word) = wordDao.update(word)
    suspend fun deleteWord(word: Word) = wordDao.delete(word)

    fun filterAndSort(words: List<Word>, query: String): List<Word>
    {
        val search = query.trim()

        val filtered = words.filter { word ->
            word.isCompleted == showCompleted &&
                    (word.title.contains(search, ignoreCase = true) ||
                            word.meaning.contains(search, ignoreCase = true) ||
                            word.synonyms.contains(search, ignoreCase = true))
        }

        val sorted = if (sortByTitle)
        {
            filtered.sortedBy { it.title.lowercase() }
        }
        else
        {
            filtered.sortedBy { it.createdAt }
        }

        return if (ascending) sorted else sorted.reversed()
    }
}

class WordViewModelFactory(private val wordDao: WordDao) : ViewModelProvider.Factory
{
    override fun <T : ViewModel> create(modelClass: Class<T>): T
    {
        if (modelClass.isAssignableFrom(WordViewModel::class.java))
        {
            @Suppress("UNCHECKED_CAST")
            return WordViewModel(wordDao) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}