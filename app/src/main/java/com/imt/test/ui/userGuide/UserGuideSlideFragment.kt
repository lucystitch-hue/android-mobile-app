package com.imt.test.ui.userGuide

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.os.bundleOf
import androidx.fragment.app.Fragment
import com.imt.test.R
import com.imt.test.databinding.FragmentBottomsheetUserGuideSlideBinding

class UserGuideSlideFragment : Fragment() {
    private lateinit var binding: FragmentBottomsheetUserGuideSlideBinding
    private var pos = 0

    companion object {
        private const val POSITION = "POSITION"
        fun newInstance(position: Int) = UserGuideSlideFragment().apply {
            arguments = bundleOf(
                POSITION to position
            )
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        arguments?.let {
            pos = it.getInt(POSITION)
        }
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        binding = FragmentBottomsheetUserGuideSlideBinding.inflate(layoutInflater)
        displayGuide(pos)
        return binding.root
    }

    private fun displayGuide(pos: Int) {
        when (pos) {
            0 -> {
                binding.ivUserGuide.setImageResource(R.drawable.img_user_guide_first_page)
                binding.tvUserGuideText.text = getString(R.string.user_guide_first_step_text)
            }

            1 -> {
                binding.ivUserGuide.setImageResource(R.drawable.img_user_guide_second_page)
                binding.tvUserGuideText.text = getString(R.string.user_guide_second_step_text)
            }

            2 -> {
                binding.ivUserGuide.setImageResource(R.drawable.img_user_guide_third_page)
                binding.tvUserGuideText.text = getString(R.string.user_guide_third_step_text)
            }
        }
    }
}