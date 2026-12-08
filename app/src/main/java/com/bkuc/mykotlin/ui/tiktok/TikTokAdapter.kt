package com.bkuc.mykotlin.ui.tiktok

import android.content.res.ColorStateList
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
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
    private val onOpenVideo: (ShortVideo) -> Unit,
    private val onMore: (ShortVideo, View) -> Unit
) : RecyclerView.Adapter<TikTokAdapter.VideoViewHolder>() {

    private val videos = mutableListOf<ShortVideo>()

    fun submitVideos(newVideos: List<ShortVideo>) {
        videos.clear()
        videos.addAll(newVideos)
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VideoViewHolder {
        val binding = ItemTiktokVideoBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return VideoViewHolder(binding)
    }

    override fun onBindViewHolder(holder: VideoViewHolder, position: Int) {
        holder.bind(videos[position])
    }

    override fun getItemCount(): Int = videos.size

    inner class VideoViewHolder(private val binding: ItemTiktokVideoBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(video: ShortVideo) {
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

            binding.tiktokVideoArtwork.setOnClickListener { onOpenVideo(video) }
            binding.tiktokLike.setOnClickListener { onLike(video) }
            binding.tiktokComments.setOnClickListener { onComments(video) }
            binding.tiktokShare.setOnClickListener { onShare(video) }
            binding.tiktokSave.setOnClickListener { onSave(video) }
            binding.tiktokFollow.setOnClickListener { onFollow(video) }
            binding.tiktokMore.setOnClickListener { onMore(video, binding.tiktokMore) }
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
