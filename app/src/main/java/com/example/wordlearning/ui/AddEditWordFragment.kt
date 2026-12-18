package com.example.wordlearning.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.example.wordlearning.R
import com.example.wordlearning.WordApplication
import com.example.wordlearning.data.Word
import com.example.wordlearning.databinding.FragmentAddEditWordBinding
import kotlinx.coroutines.launch

/**
 * One screen for both "Add New Word" and "Update Word" (DRY).
 * wordId = -1 -> Add mode, any other id -> Update mode.
 */
class AddEditWordFragment : Fragment()
{

    private var _binding: FragmentAddEditWordBinding? = null
    private val binding get() = _binding!!

    private val viewModel: WordViewModel by activityViewModels {
        WordViewModelFactory((requireActivity().application as WordApplication).database.wordDao())
    }

    private var wordId = -1
    private var currentWord: Word? = null   // the word being updated (null in Add mode)

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View
    {
        _binding = FragmentAddEditWordBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?)
    {
        super.onViewCreated(view, savedInstanceState)

        wordId = requireArguments().getInt("wordId", -1)

        if (wordId == -1)
        {
            binding.screenTitle.setText(R.string.title_add_word)
            binding.saveButton.setText(R.string.action_add)
        }
        else
        {
            binding.screenTitle.setText(R.string.title_update_word)
            binding.saveButton.setText(R.string.action_update)

            // Fill the form with the existing word
            viewModel.getWord(wordId).observe(viewLifecycleOwner) { word ->
                if (word != null && currentWord == null)
                {
                    currentWord = word
                    binding.titleEditText.setText(word.title)
                    binding.meaningEditText.setText(word.meaning)
                    binding.synonymsEditText.setText(word.synonyms)
                    binding.detailsEditText.setText(word.details)
                }
            }
        }

        binding.saveButton.setOnClickListener { saveWord() }
    }

    /** Checks that Title and Meaning are filled in. Shows an error under empty fields. */
    private fun isInputValid(title: String, meaning: String): Boolean
    {
        binding.titleLayout.error = if (title.isEmpty()) getString(R.string.error_title_required) else null
        binding.meaningLayout.error = if (meaning.isEmpty()) getString(R.string.error_meaning_required) else null
        return title.isNotEmpty() && meaning.isNotEmpty()
    }

    private fun saveWord()
    {
        val title = binding.titleEditText.text.toString().trim()
        val meaning = binding.meaningEditText.text.toString().trim()
        val synonyms = binding.synonymsEditText.text.toString().trim()
        val details = binding.detailsEditText.text.toString().trim()

        if (!isInputValid(title, meaning)) return
        if (wordId != -1 && currentWord == null) return  // word not loaded yet

        viewLifecycleOwner.lifecycleScope.launch {
            try
            {
                val oldWord = currentWord
                if (oldWord == null)
                {
                    // CREATE
                    viewModel.addWord(Word(title = title, meaning = meaning, synonyms = synonyms, details = details))
                    Toast.makeText(requireContext(), R.string.message_word_added, Toast.LENGTH_SHORT).show()
                }
                else
                {
                    // UPDATE (copy keeps the same id, date and completed status)
                    viewModel.updateWord(oldWord.copy(title = title, meaning = meaning, synonyms = synonyms, details = details))
                    Toast.makeText(requireContext(), R.string.message_word_updated, Toast.LENGTH_SHORT).show()
                }
                findNavController().navigateUp()
            }
            catch (e: Exception)
            {
                Toast.makeText(requireContext(), R.string.error_generic, Toast.LENGTH_SHORT).show()
            }
        }
    }

    override fun onDestroyView()
    {
        super.onDestroyView()
        _binding = null
    }
}
