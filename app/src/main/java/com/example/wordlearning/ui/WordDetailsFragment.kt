package com.example.wordlearning.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.core.os.bundleOf
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import android.content.res.ColorStateList
import androidx.core.content.ContextCompat
import com.example.wordlearning.databinding.DialogConfirmBinding
import com.example.wordlearning.R
import com.example.wordlearning.WordApplication
import com.example.wordlearning.data.Word
import com.example.wordlearning.databinding.FragmentWordDetailsBinding
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import kotlinx.coroutines.launch

/** Shows one word with Done, Update and Delete buttons. */
class WordDetailsFragment : Fragment()
{

    private var _binding: FragmentWordDetailsBinding? = null
    private val binding get() = _binding!!

    private val viewModel: WordViewModel by activityViewModels {
        WordViewModelFactory((requireActivity().application as WordApplication).database.wordDao())
    }

    private var currentWord: Word? = null

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View
    {
        _binding = FragmentWordDetailsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?)
    {
        super.onViewCreated(view, savedInstanceState)

        val wordId = requireArguments().getInt("wordId")

        // Load the word and show it. Updates automatically after editing.
        viewModel.getWord(wordId).observe(viewLifecycleOwner) { word ->
            if (word != null)
            {
                currentWord = word
                showWord(word)
            }
        }

        binding.doneButton.setOnClickListener {
            confirm(getString(R.string.dialog_message_complete), getString(R.string.action_yes), getString(R.string.action_no), isDanger = false, confirmOnLeft = true) {
                val word = currentWord ?: return@confirm
                saveChange(getString(R.string.message_word_completed)) {
                    viewModel.updateWord(word.copy(isCompleted = true))
                }
            }
        }

        binding.updateButton.setOnClickListener {
            findNavController().navigate(R.id.action_details_to_addEdit, bundleOf("wordId" to wordId))
        }

        binding.deleteButton.setOnClickListener {
            confirm(getString(R.string.dialog_message_delete), getString(R.string.action_delete), getString(R.string.action_cancel)) {
                val word = currentWord ?: return@confirm
                saveChange(getString(R.string.message_word_deleted)) {
                    viewModel.deleteWord(word)
                }
            }
        }
    }

    private fun showWord(word: Word)
    {
        binding.wordTitle.text = word.title
        binding.meaningText.text = word.meaning
        binding.synonymText.text = word.synonyms.ifBlank { "-" }
        binding.detailsText.text = word.details.ifBlank { "-" }
        // A completed word cannot be completed again, so hide the Done button
        binding.doneButton.visibility = if (word.isCompleted) View.GONE else View.VISIBLE
    }

    /**
     * Reusable "Are you sure?" dialog for both Done and Delete (DRY).
     * onYes is only run if the user presses the confirm button.
     */
    private fun confirm(
        message: String,
        yesText: String,
        noText: String,
        isDanger: Boolean = true,
        confirmOnLeft: Boolean = false,
        onYes: () -> Unit
    ) {
        val dialogBinding = DialogConfirmBinding.inflate(layoutInflater)
        dialogBinding.confirmMessage.text = message
        dialogBinding.cancelButton.text = noText
        dialogBinding.confirmButton.text = yesText

        if (!isDanger) {
            dialogBinding.confirmButton.backgroundTintList =
                ColorStateList.valueOf(ContextCompat.getColor(requireContext(), R.color.accent))
        }

        // Move the confirm button to the front of the row (left side)
        if (confirmOnLeft) {
            dialogBinding.buttonRow.removeView(dialogBinding.confirmButton)
            dialogBinding.buttonRow.addView(dialogBinding.confirmButton, 0)
        }

        val dialog = MaterialAlertDialogBuilder(requireContext())
            .setView(dialogBinding.root)
            .create()

        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)

        dialogBinding.cancelButton.setOnClickListener { dialog.dismiss() }
        dialogBinding.confirmButton.setOnClickListener {
            dialog.dismiss()
            onYes()
        }
        dialog.show()
        // Make the popup 85% as wide a screen so it's not too big
        dialog.window?.setLayout((resources.displayMetrics.widthPixels * 0.85).toInt(), ViewGroup.LayoutParams.WRAP_CONTENT)
    }

    /** Runs a database change, then goes back to Home. Shows an error if it fails. */
    private fun saveChange(successMessage: String, action: suspend () -> Unit) {
        viewLifecycleOwner.lifecycleScope.launch {
            try
            {
                action()
                Toast.makeText(requireContext(), successMessage, Toast.LENGTH_SHORT).show()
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
