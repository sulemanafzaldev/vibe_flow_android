package com.bkuc.mykotlin.ui.tiktok

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.appcompat.widget.PopupMenu
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.viewpager2.widget.ViewPager2
import com.bkuc.mykotlin.databinding.FragmentTiktokBinding
import com.bkuc.mykotlin.data.model.ShortVideo
import com.bkuc.mykotlin.data.model.TikTokUiState

class TikTokFragment : Fragment() {
    private var _binding: FragmentTiktokBinding? = null
    private val binding get() = _binding!!
    private val viewModel: TikTokViewModel by viewModels()
    private lateinit var videoAdapter: TikTokAdapter
    private var pagerCallback: ViewPager2.OnPageChangeCallback? = null

    override fun onHiddenChanged(hidden: Boolean) {
        super.onHiddenChanged(hidden)
        if (!::videoAdapter.isInitialized) return
        if (hidden) videoAdapter.pausePlayback()
        else if (_binding != null) videoAdapter.playAt(binding.tiktokPager.currentItem)
    }

    override fun onPause() {
        if (::videoAdapter.isInitialized) videoAdapter.pausePlayback()
        super.onPause()
    }

    override fun onResume() {
        super.onResume()
        if (::videoAdapter.isInitialized && !isHidden && _binding != null) {
            videoAdapter.playAt(binding.tiktokPager.currentItem)
        }
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentTiktokBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        videoAdapter = TikTokAdapter(
            onLike = { viewModel.toggleLike(it.id) },
            onComments = { Toast.makeText(requireContext(), "Comments are not available from this API yet", Toast.LENGTH_SHORT).show() },
            onShare = ::shareVideo,
            onSave = { video ->
                viewModel.toggleSaved(video.id)
                Toast.makeText(requireContext(), if (video.isSaved) "Removed from saved" else "Saved to your library", Toast.LENGTH_SHORT).show()
            },
            onFollow = { video ->
                viewModel.toggleFollow(video.id)
                Toast.makeText(requireContext(), if (video.isFollowing) "Unfollowed ${video.sourceName}" else "Following ${video.sourceName}", Toast.LENGTH_SHORT).show()
            },
            onMore = ::showVideoOptions
        )
        binding.tiktokPager.orientation = ViewPager2.ORIENTATION_VERTICAL
        binding.tiktokPager.adapter = videoAdapter
        binding.tiktokRetry.setOnClickListener { viewModel.retry() }
        pagerCallback = object : ViewPager2.OnPageChangeCallback() {
            override fun onPageSelected(position: Int) {
                videoAdapter.playAt(position)
                if (videoAdapter.itemCount > 0 && position >= videoAdapter.itemCount - 2) {
                    viewModel.loadNextPage()
                }
            }
        }
        binding.tiktokPager.registerOnPageChangeCallback(pagerCallback!!)
        viewModel.uiState.observe(viewLifecycleOwner, ::render)
    }

    private fun render(state: TikTokUiState) {
        videoAdapter.submitVideos(state.videos)
        if (state.videos.isNotEmpty()) videoAdapter.playAt(binding.tiktokPager.currentItem)
        binding.tiktokPager.isVisible = state.videos.isNotEmpty()
        binding.tiktokLoading.isVisible = state.isInitialLoading || state.isLoadingMore
        val showEmptyMessage = state.videos.isEmpty() && !state.isInitialLoading && state.error == null
        binding.tiktokErrorPanel.isVisible = state.error != null || showEmptyMessage
        binding.tiktokErrorMessage.text = state.error ?: if (showEmptyMessage) "No shorts found." else ""
        binding.tiktokRetry.isVisible = state.error != null
    }

    private fun shareVideo(video: ShortVideo) {
        val shareText = buildString {
            append(video.title)
            if (video.watchUrl.isNotBlank()) append("\n${video.watchUrl}")
        }
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, shareText)
        }
        startActivity(Intent.createChooser(intent, "Share video"))
    }

    private fun openVideo(video: ShortVideo) {
        val url = video.watchUrl.ifBlank { video.sourceUrl }
        if (url.isBlank()) {
            Toast.makeText(requireContext(), "Video link is unavailable", Toast.LENGTH_SHORT).show()
            return
        }
        try {
            startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
        } catch (_: ActivityNotFoundException) {
            Toast.makeText(requireContext(), "No app can open this video", Toast.LENGTH_SHORT).show()
        }
    }

    private fun showVideoOptions(video: ShortVideo, anchor: View) {
        PopupMenu(requireContext(), anchor).apply {
            menu.add("Open video").setOnMenuItemClickListener {
                openVideo(video)
                true
            }
            menu.add("Share video").setOnMenuItemClickListener {
                shareVideo(video)
                true
            }
        }.show()
    }

    override fun onDestroyView() {
        pagerCallback?.let(binding.tiktokPager::unregisterOnPageChangeCallback)
        pagerCallback = null
        videoAdapter.release()
        binding.tiktokPager.adapter = null
        _binding = null
        super.onDestroyView()
    }

    companion object { const val TAG = "fragment_tiktok" }
}
