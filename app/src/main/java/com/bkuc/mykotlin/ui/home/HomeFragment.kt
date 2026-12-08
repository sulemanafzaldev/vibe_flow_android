package com.bkuc.mykotlin.ui.home

import android.os.Bundle
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.fragment.app.viewModels
import com.bkuc.mykotlin.R
import com.bkuc.mykotlin.databinding.FragmentHomeBinding
import com.bkuc.mykotlin.ui.common.VideoCardActions
import com.bkuc.mykotlin.ui.common.VideoCardAdapter
import com.bkuc.mykotlin.ui.main.MainViewModel

class HomeFragment : Fragment() {
    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!
    private val viewModel: HomeViewModel by viewModels()
    private val mainViewModel: MainViewModel by activityViewModels()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        viewModel.uiState.observe(viewLifecycleOwner, ::render)
    }

    private fun render(state: HomeUiState) {
        renderCategories(state.categories, state.selectedCategory)
        VideoCardAdapter.populate(requireContext(), binding.videoList, state.videos) { video ->
            VideoCardActions.show(
                context = requireContext(),
                video = video,
                initiallySaved = viewModel.isSaved(video.id),
                onToggleSaved = { viewModel.toggleSaved(video.id) },
                onSupport = { mainViewModel.askSupport("Help me with ${video.title}") }
            )
        }
    }

    private fun renderCategories(categories: List<String>, selected: String) {
        val categoryList = binding.categoryList
        categoryList.removeAllViews()
        categories.forEach { category ->
            val isSelected = category == selected
            val chip = TextView(requireContext()).apply {
                text = category
                textSize = 12f
                setTextColor(requireContext().getColor(if (isSelected) R.color.vibe_text else R.color.vibe_muted))
                setTypeface(typeface, if (isSelected) android.graphics.Typeface.BOLD else android.graphics.Typeface.NORMAL)
                gravity = Gravity.CENTER
                setPadding(dp(16), dp(9), dp(16), dp(9))
                setBackgroundResource(if (isSelected) R.drawable.bg_chip_selected else R.drawable.bg_chip_default)
                layoutParams = LinearLayout.LayoutParams(-2, dp(36)).apply { marginEnd = dp(8) }
                setOnClickListener { viewModel.selectCategory(category) }
            }
            categoryList.addView(chip)
        }
    }

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()

    override fun onDestroyView() {
        _binding = null
        super.onDestroyView()
    }

    companion object { const val TAG = "fragment_home" }
}
