package com.bkuc.mykotlin

import android.os.Bundle
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import androidx.fragment.app.Fragment
import com.bkuc.mykotlin.databinding.FragmentYoutubeBinding

class YouTubeFragment : Fragment() {
    private var _binding: FragmentYoutubeBinding? = null
    private val binding get() = _binding!!
    private var selectedCategory = "All"

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentYoutubeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        renderCategories(binding.categoryList, binding.videoList)
    }

    private fun renderCategories(categoryList: LinearLayout, videoList: LinearLayout) {
        categoryList.removeAllViews()
        listOf("All", "Trending", "Technology", "Music").forEach { category ->
            val selected = category == selectedCategory
            val chip = TextView(requireContext()).apply {
                text = category
                textSize = 12f
                setTextColor(requireContext().getColor(if (selected) R.color.vibe_text else R.color.vibe_muted))
                gravity = Gravity.CENTER
                setPadding(dp(16), dp(9), dp(16), dp(9))
                setBackgroundResource(if (selected) R.drawable.bg_chip_selected else R.drawable.bg_chip_default)
                val params = LinearLayout.LayoutParams(-2, dp(36))
                params.marginEnd = dp(8)
                layoutParams = params
                setOnClickListener {
                    selectedCategory = category
                    renderCategories(categoryList, videoList)
                }
            }
            categoryList.addView(chip)
        }
        val filtered = VideoCatalog.videos.filter { it.platform == "YouTube" }
            .filter { selectedCategory == "All" || it.category.equals(selectedCategory, true) }
        VideoCardAdapter.populate(requireContext(), videoList, filtered)
    }

    private fun dp(value: Int): Int = (value * requireContext().resources.displayMetrics.density).toInt()

    override fun onDestroyView() {
        _binding = null
        super.onDestroyView()
    }

    companion object { const val TAG = "fragment_youtube" }
}
