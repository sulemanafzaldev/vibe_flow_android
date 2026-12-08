package com.bkuc.mykotlin.ui.common

import android.content.Context
import android.content.Intent
import android.graphics.drawable.GradientDrawable
import android.view.LayoutInflater
import android.view.View
import android.widget.LinearLayout
import android.widget.Toast
import com.bkuc.mykotlin.R
import com.bkuc.mykotlin.data.model.VibeVideo
import com.bkuc.mykotlin.databinding.BottomSheetVideoActionsBinding
import com.bkuc.mykotlin.databinding.ItemVideoCardBinding
import com.google.android.material.bottomsheet.BottomSheetDialog

object VideoCardAdapter {
    fun populate(
        context: Context,
        container: LinearLayout,
        videos: List<VibeVideo>,
        onVideoAction: (VibeVideo) -> Unit
    ) {
        container.removeAllViews()
        videos.forEach { video ->
            val binding = ItemVideoCardBinding.inflate(LayoutInflater.from(context), container, false)
            binding.videoArtwork.setBackgroundResource(artworkResource(video.artworkKey))
            binding.artworkCaption.text = video.artworkCaption
            binding.platformBadge.apply {
                text = video.platform.uppercase()
                background = GradientDrawable().apply {
                    setColor(platformColor(context, video.platform))
                    cornerRadius = context.dp(18).toFloat()
                }
            }
            binding.videoDuration.text = video.duration
            binding.videoTitle.text = video.title
            binding.creatorName.text = video.creator
            binding.creatorAvatar.text = initials(video.creator)
            binding.videoMeta.text = "${video.views} · ${video.age}"

            val openActions = View.OnClickListener { onVideoAction(video) }
            binding.root.setOnClickListener(openActions)
            binding.videoMore.setOnClickListener(openActions)
            container.addView(binding.root)
        }
    }

    private fun artworkResource(key: String): Int = when (key) {
        "travel" -> R.drawable.bg_art_travel
        "tech" -> R.drawable.bg_art_tech
        "music" -> R.drawable.bg_art_music
        "dance" -> R.drawable.bg_art_dance
        "studio" -> R.drawable.bg_art_studio
        else -> R.drawable.bg_art_coast
    }

    private fun platformColor(context: Context, platform: String): Int = when (platform) {
        "TikTok" -> context.getColor(R.color.vibe_tiktok)
        "Instagram" -> 0xFFAB477D.toInt()
        else -> context.getColor(R.color.vibe_youtube)
    }

    private fun initials(name: String): String =
        name.split(" ").mapNotNull { it.firstOrNull()?.toString() }.take(2).joinToString("").uppercase()
}

object VideoCardActions {
    fun show(
        context: Context,
        video: VibeVideo,
        initiallySaved: Boolean,
        onToggleSaved: () -> Boolean,
        onSupport: () -> Unit
    ) {
        val dialog = BottomSheetDialog(context)
        val binding = BottomSheetVideoActionsBinding.inflate(LayoutInflater.from(context))
        binding.sheetVideoTitle.text = "${video.title}\n${video.creator} · ${video.platform}"
        binding.actionSaveTitle.text = if (initiallySaved) "Remove from saved" else "Save video"

        binding.actionPlay.setOnClickListener {
            dialog.dismiss()
            val playbackUrl = video.playbackUrl
            if (playbackUrl.isNullOrBlank()) {
                Toast.makeText(context, "This demo card does not include a playable video URL yet", Toast.LENGTH_SHORT).show()
            } else {
                VideoPlaybackDialog.show(context, playbackUrl)
            }
        }
        binding.actionSave.setOnClickListener {
            val saved = onToggleSaved()
            Toast.makeText(context, if (saved) "Saved to your library" else "Removed from saved", Toast.LENGTH_SHORT).show()
            dialog.dismiss()
        }
        binding.actionSupport.setOnClickListener {
            dialog.dismiss()
            onSupport()
        }
        binding.actionShare.setOnClickListener {
            dialog.dismiss()
            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, "${video.title} · ${video.handle} on VibeFlow")
            }
            context.startActivity(Intent.createChooser(shareIntent, "Share video"))
        }
        dialog.setContentView(binding.root)
        dialog.show()
    }
}

internal fun Context.dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()
