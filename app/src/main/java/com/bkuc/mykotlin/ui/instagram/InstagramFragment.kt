package com.bkuc.mykotlin.ui.instagram

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.fragment.app.viewModels
import com.bkuc.mykotlin.databinding.FragmentInstagramBinding
import com.bkuc.mykotlin.ui.common.VideoCardActions
import com.bkuc.mykotlin.ui.common.VideoCardAdapter
import com.bkuc.mykotlin.ui.main.MainViewModel

class InstagramFragment : Fragment() {
    private var _binding: FragmentInstagramBinding? = null
    private val binding get() = _binding!!
    private val viewModel: InstagramViewModel by viewModels()
    private val mainViewModel: MainViewModel by activityViewModels()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentInstagramBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        viewModel.videos.observe(viewLifecycleOwner) { videos ->
            VideoCardAdapter.populate(requireContext(), binding.videoList, videos) { video ->
                VideoCardActions.show(
                    context = requireContext(),
                    video = video,
                    initiallySaved = viewModel.isSaved(video.id),
                    onToggleSaved = { viewModel.toggleSaved(video.id) },
                    onSupport = { mainViewModel.askSupport("Help me with ${video.title}") }
                )
            }
        }
    }

    override fun onDestroyView() {
        _binding = null
        super.onDestroyView()
    }

    companion object { const val TAG = "fragment_instagram" }
}
