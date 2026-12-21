package com.example.wordlearning.ui

import android.os.Bundle
import android.view.*
import androidx.core.os.bundleOf
import androidx.core.view.isVisible
import androidx.core.widget.doAfterTextChanged
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.GridLayoutManager
import com.example.wordlearning.R
import com.example.wordlearning.WordApplication
import com.example.wordlearning.databinding.DialogSortBinding
import com.example.wordlearning.databinding.FragmentHomeBinding
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.tabs.TabLayout

class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!

    private val viewModel: WordViewModel by activityViewModels {
        // Check this line against your project
        WordViewModelFactory((requireActivity().application as WordApplication).database.wordDao())
    }

    private lateinit var adapter: WordAdapter

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, state: Bundle?): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        adapter = WordAdapter { word ->
            findNavController().navigate(R.id.action_home_to_details, bundleOf("wordId" to word.id))
        }
        binding.recyclerView.adapter = adapter
        binding.recyclerView.layoutManager =
            GridLayoutManager(requireContext(), resources.getInteger(R.integer.span_count))

        // Select the saved tab before adding the listener
        binding.tabLayout.getTabAt(if (viewModel.showCompleted) 1 else 0)?.select()
        binding.tabLayout.addOnTabSelectedListener(object : TabLayout.OnTabSelectedListener {
            override fun onTabSelected(tab: TabLayout.Tab) {
                viewModel.showCompleted = tab.position == 1
                updateList()
            }
            override fun onTabUnselected(tab: TabLayout.Tab) {}
            override fun onTabReselected(tab: TabLayout.Tab) {}
        })

        binding.searchEditText.doAfterTextChanged { updateList() }
        binding.sortButton.setOnClickListener { showSortDialog() }
        binding.addButton.setOnClickListener {
            findNavController().navigate(R.id.action_home_to_addEdit)
        }

        viewModel.allWords.observe(viewLifecycleOwner) { updateList() }
    }

    private fun updateList() {
        val query = binding.searchEditText.text.toString()
        val words = viewModel.filterAndSort(viewModel.allWords.value.orEmpty(), query)
        adapter.submitList(words)

        binding.recyclerView.isVisible = words.isNotEmpty()
        binding.emptyLayout.isVisible = words.isEmpty()
        binding.emptyText.text = when {
            query.isNotBlank() -> "No matching word"
            viewModel.showCompleted -> "You have no completed word yet"
            else -> "You have no word yet"
        }
    }

    private fun showSortDialog() {
        val dialog = DialogSortBinding.inflate(layoutInflater)
        if (viewModel.sortByTitle)
        {
            dialog.radioTitle.isChecked = true
        }
        else
        {
            dialog.radioDate.isChecked = true
        }

        if (viewModel.ascending)
        {
            dialog.radioAscending.isChecked = true
        }
        else
        {
            dialog.radioDescending.isChecked = true
        }

        MaterialAlertDialogBuilder(requireContext())
            .setTitle("Sort by")
            .setView(dialog.root)
            .setNegativeButton("Cancel", null)
            .setPositiveButton("OK") { _, _ ->
                viewModel.sortByTitle = dialog.radioTitle.isChecked
                viewModel.ascending = dialog.radioAscending.isChecked
                updateList()
            }
            .show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}