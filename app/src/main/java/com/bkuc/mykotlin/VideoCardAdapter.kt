package com.bkuc.mykotlin

import android.content.Context
import android.content.Intent
import android.graphics.drawable.GradientDrawable
import android.view.LayoutInflater
import android.view.View
import android.widget.LinearLayout
import android.widget.Toast
import com.bkuc.mykotlin.databinding.BottomSheetVideoActionsBinding
import com.bkuc.mykotlin.databinding.ItemVideoCardBinding
import com.google.android.material.bottomsheet.BottomSheetDialog

object VideoCardAdapter {
    fun populate(context: Context, container: LinearLayout, videos: List<VibeVideo>) {
        container.removeAllViews()
        videos.forEach { video ->
            val binding = ItemVideoCardBinding.inflate(LayoutInflater.from(context), container, false)
            binding.videoArtwork.setBackgroundResource(video.artworkRes)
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

            val openActions = View.OnClickListener { VideoCardActions.show(context, video) }
            binding.root.setOnClickListener(openActions)
            binding.videoMore.setOnClickListener(openActions)
            container.addView(binding.root)
        }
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
    fun show(context: Context, video: VibeVideo) {
        val dialog = BottomSheetDialog(context)
        val binding = BottomSheetVideoActionsBinding.inflate(LayoutInflater.from(context))
        binding.sheetVideoTitle.text = "${video.title}\n${video.creator} · ${video.platform}"
        binding.actionSaveTitle.text = if (VideoCatalog.savedIds.contains(video.id)) "Remove from saved" else "Save video"

        binding.actionPlay.setOnClickListener {
            dialog.dismiss()
            Toast.makeText(context, "Video player is the next screen to build", Toast.LENGTH_SHORT).show()
        }
        binding.actionSave.setOnClickListener {
            if (!VideoCatalog.savedIds.add(video.id)) VideoCatalog.savedIds.remove(video.id)
            val saved = VideoCatalog.savedIds.contains(video.id)
            Toast.makeText(context, if (saved) "Saved to your library" else "Removed from saved", Toast.LENGTH_SHORT).show()
            dialog.dismiss()
        }
        binding.actionSupport.setOnClickListener {
            dialog.dismiss()
            Toast.makeText(context, "Vibe AI is a demo until an AI service is connected", Toast.LENGTH_LONG).show()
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
