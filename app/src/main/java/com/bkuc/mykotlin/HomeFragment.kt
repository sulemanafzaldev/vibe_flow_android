package com.bkuc.mykotlin

import android.os.Bundle
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import androidx.fragment.app.Fragment
import com.bkuc.mykotlin.databinding.FragmentHomeBinding

class HomeFragment : Fragment() {
    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!
    private var selectedCategory = "All"

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        renderCategories(binding.categoryList, binding.videoList)
        renderVideos(binding.videoList)
    }

    private fun renderCategories(categoryList: LinearLayout, videoList: LinearLayout) {
        categoryList.removeAllViews()
        VideoCatalog.categories.forEach { category ->
            val selected = category == selectedCategory
            val chip = TextView(requireContext()).apply {
                text = category
                textSize = 12f
                setTextColor(requireContext().getColor(if (selected) R.color.vibe_text else R.color.vibe_muted))
                setTypeface(typeface, if (selected) android.graphics.Typeface.BOLD else android.graphics.Typeface.NORMAL)
                gravity = Gravity.CENTER
                setPadding(dp(16), dp(9), dp(16), dp(9))
                setBackgroundResource(if (selected) R.drawable.bg_chip_selected else R.drawable.bg_chip_default)
                val params = LinearLayout.LayoutParams(-2, dp(36))
                params.marginEnd = dp(8)
                layoutParams = params
                setOnClickListener {
                    selectedCategory = category
                    renderCategories(categoryList, videoList)
                    renderVideos(videoList)
                }
            }
            categoryList.addView(chip)
        }
    }

    private fun renderVideos(videoList: LinearLayout) {
        val filtered = if (selectedCategory == "All") {
            VideoCatalog.videos.take(5)
        } else {
            VideoCatalog.videos.filter { it.category.equals(selectedCategory, ignoreCase = true) }
        }
        VideoCardAdapter.populate(requireContext(), videoList, filtered)
    }

    private fun dp(value: Int): Int = (value * requireContext().resources.displayMetrics.density).toInt()

    override fun onDestroyView() {
        _binding = null
        super.onDestroyView()
    }

    companion object { const val TAG = "fragment_home" }
}
