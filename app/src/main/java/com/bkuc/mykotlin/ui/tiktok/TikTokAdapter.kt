package com.bkuc.mykotlin.ui.tiktok

import android.content.res.ColorStateList
import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.webkit.WebChromeClient
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import coil3.load
import coil3.request.crossfade
import coil3.request.error
import coil3.request.placeholder
import com.bkuc.mykotlin.R
import com.bkuc.mykotlin.data.model.ShortVideo
import com.bkuc.mykotlin.databinding.ItemTiktokVideoBinding

class TikTokAdapter(
    private val onLike: (ShortVideo) -> Unit,
    private val onComments: (ShortVideo) -> Unit,
    private val onShare: (ShortVideo) -> Unit,
    private val onSave: (ShortVideo) -> Unit,
    private val onFollow: (ShortVideo) -> Unit,
    private val onMore: (ShortVideo, View) -> Unit
) : RecyclerView.Adapter<TikTokAdapter.VideoViewHolder>() {

    private val videos = mutableListOf<ShortVideo>()
    private val holders = mutableSetOf<VideoViewHolder>()
    private var activePosition = RecyclerView.NO_POSITION

    fun submitVideos(newVideos: List<ShortVideo>) {
        videos.clear()
        videos.addAll(newVideos)
        notifyDataSetChanged()
    }

    fun playAt(position: Int) {
        if (position !in videos.indices) return
        activePosition = position
        holders.forEach { holder ->
            if (holder.bindingAdapterPosition == activePosition) holder.play()
            else holder.pause()
        }
    }

    fun pausePlayback() {
        activePosition = RecyclerView.NO_POSITION
        holders.forEach(VideoViewHolder::pause)
    }

    fun release() {
        holders.forEach { it.release() }
        holders.clear()
        activePosition = RecyclerView.NO_POSITION
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VideoViewHolder {
        val binding = ItemTiktokVideoBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return VideoViewHolder(binding).also { holders.add(it) }
    }

    override fun onBindViewHolder(holder: VideoViewHolder, position: Int) {
        holder.bind(videos[position])
        if (position == activePosition) holder.play()
    }

    override fun getItemCount(): Int = videos.size

    override fun onViewAttachedToWindow(holder: VideoViewHolder) {
        super.onViewAttachedToWindow(holder)
        if (holder.bindingAdapterPosition == activePosition) holder.play()
    }

    override fun onViewDetachedFromWindow(holder: VideoViewHolder) {
        holder.pause()
        super.onViewDetachedFromWindow(holder)
    }

    override fun onViewRecycled(holder: VideoViewHolder) {
        holder.pause()
        holder.clearVideo()
        super.onViewRecycled(holder)
    }

    inner class VideoViewHolder(private val binding: ItemTiktokVideoBinding) :
        RecyclerView.ViewHolder(binding.root) {

        private var currentVideo: ShortVideo? = null
        private var isActive = false
        private var requestedUrl: String? = null

        init {
            binding.tiktokPlayer.apply {
                setBackgroundColor(Color.BLACK)
                settings.javaScriptEnabled = true
                settings.domStorageEnabled = true
                settings.mediaPlaybackRequiresUserGesture = false
                settings.useWideViewPort = true
                settings.loadWithOverviewMode = true
                setOnTouchListener { view, event ->
                    when (event.actionMasked) {
                        android.view.MotionEvent.ACTION_DOWN -> view.parent?.requestDisallowInterceptTouchEvent(true)
                        android.view.MotionEvent.ACTION_MOVE,
                        android.view.MotionEvent.ACTION_UP,
                        android.view.MotionEvent.ACTION_CANCEL -> view.parent?.requestDisallowInterceptTouchEvent(false)
                    }
                    false
                }
                webChromeClient = WebChromeClient()
                webViewClient = object : WebViewClient() {
                    override fun onPageFinished(view: WebView, url: String) {
                        super.onPageFinished(view, url)
                        if (isActive && requestedUrl != null && url != "about:blank") {
                            binding.tiktokVideoArtwork.visibility = View.GONE
                            binding.tiktokPlayer.visibility = View.VISIBLE
                        }
                    }

                    override fun onReceivedError(
                        view: WebView,
                        request: WebResourceRequest,
                        error: WebResourceError
                    ) {
                        super.onReceivedError(view, request, error)
                        if (request.isForMainFrame && isActive) {
                            binding.tiktokPlayer.visibility = View.GONE
                            binding.tiktokVideoArtwork.visibility = View.VISIBLE
                            requestedUrl = null
                        }
                    }
                }
            }
        }

        fun bind(video: ShortVideo) {
            if (currentVideo?.id != video.id) pause()
            currentVideo = video
            binding.tiktokPlayer.visibility = View.GONE
            binding.tiktokVideoArtwork.visibility = View.VISIBLE
            val context = binding.root.context
            binding.tiktokVideoArtwork.contentDescription = video.title
            binding.tiktokVideoArtwork.load(video.thumbnail) {
                crossfade(true)
                placeholder(R.drawable.bg_art_coast)
                error(R.drawable.bg_art_coast)
            }
            binding.tiktokCreator.text = video.sourceName
            binding.tiktokCaption.text = video.title.ifBlank { video.description }
            binding.tiktokSound.text = listOf("Shorts", video.country.takeIf { it.isNotBlank() })
                .filterNotNull()
                .joinToString(" · ")
            binding.tiktokLikeCount.text = formatCount(video.likesCount)
            binding.tiktokCommentsCount.text = formatCount(video.commentsCount)
            binding.tiktokFollow.text = if (video.isFollowing) "Following" else "Follow"
            binding.tiktokSaveLabel.text = if (video.isSaved) "Saved" else "Save"
            binding.tiktokLike.imageTintList = ColorStateList.valueOf(
                ContextCompat.getColor(context, if (video.isLiked) R.color.vibe_instagram else R.color.white)
            )
            binding.tiktokSave.imageTintList = ColorStateList.valueOf(
                ContextCompat.getColor(context, if (video.isSaved) R.color.vibe_violet_soft else R.color.white)
            )

            if (video.sourceImageUrl.isNotBlank()) {
                binding.tiktokSourceImage.load(video.sourceImageUrl) {
                    crossfade(true)
                    placeholder(R.drawable.bg_avatar)
                    error(R.drawable.bg_avatar)
                }
            } else {
                binding.tiktokSourceImage.setImageDrawable(null)
            }

            binding.tiktokVideoArtwork.setOnClickListener { play() }
            binding.tiktokLike.setOnClickListener { onLike(video) }
            binding.tiktokComments.setOnClickListener { onComments(video) }
            binding.tiktokShare.setOnClickListener { onShare(video) }
            binding.tiktokSave.setOnClickListener { onSave(video) }
            binding.tiktokFollow.setOnClickListener { onFollow(video) }
            binding.tiktokMore.setOnClickListener { onMore(video, binding.tiktokMore) }
        }

        fun play() {
            val video = currentVideo ?: return
            val sourceUrl = video.sourceUrl.ifBlank {
                video.videoId.takeIf(String::isNotBlank)?.let {
                    "https://www.youtube.com/embed/$it?autoplay=1&mute=1&controls=1&playsinline=1"
                }.orEmpty()
            }
            val url = if (sourceUrl.contains("youtube.com/embed/") && !sourceUrl.contains("playsinline=")) {
                "$sourceUrl${if ('?' in sourceUrl) "&" else "?"}playsinline=1"
            } else {
                sourceUrl
            }
            if (!url.startsWith("https://")) return

            isActive = true
            val player = binding.tiktokPlayer
            if (requestedUrl == url) {
                player.onResume()
                binding.tiktokVideoArtwork.visibility = View.GONE
                player.visibility = View.VISIBLE
                return
            }
            requestedUrl = url
            player.visibility = View.INVISIBLE
            binding.tiktokVideoArtwork.visibility = View.VISIBLE
            player.loadUrl(url, mapOf("Referer" to "https://${binding.root.context.packageName}"))
        }

        fun pause() {
            isActive = false
            val player = binding.tiktokPlayer
            if (requestedUrl != null) {
                player.stopLoading()
                player.onPause()
                player.loadUrl("about:blank")
                requestedUrl = null
            }
            player.visibility = View.GONE
            binding.tiktokVideoArtwork.visibility = View.VISIBLE
        }

        fun clearVideo() {
            pause()
            currentVideo = null
        }

        fun release() {
            pause()
            val player = binding.tiktokPlayer
            player.stopLoading()
            player.webChromeClient = null
            player.webViewClient = WebViewClient()
            player.removeAllViews()
            player.destroy()
        }
    }

    private fun formatCount(value: Long): String = when {
        value >= 1_000_000 -> compactCount(value, 1_000_000, "M")
        value >= 1_000 -> compactCount(value, 1_000, "K")
        else -> value.toString()
    }

    private fun compactCount(value: Long, divisor: Long, suffix: String): String {
        val whole = value / divisor
        val decimal = (value % divisor) * 10 / divisor
        return if (decimal == 0L) "$whole$suffix" else "$whole.$decimal$suffix"
    }
}
