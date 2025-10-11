package com.imt.test.ui.userGuide


//class UserGuideBottomSheetFragment(isMainActivity: Int?) : BottomSheetDialogFragment() {
//    private lateinit var binding: FragmentBottomsheetUserGuideBinding
//    private var isMain: Boolean = isMainActivity == 0 //0 = from ProfileActivity, 0 = from MainActivity
//
//    override fun onCreate(savedInstanceState: Bundle?) {
//        super.onCreate(savedInstanceState)
//        setStyle(STYLE_NORMAL, R.style.TransparentBottomSheetDialog)
//    }
//
//    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
//        binding = FragmentBottomsheetUserGuideBinding.inflate(layoutInflater)
//        binding.viewPagerUserGuide.adapter = ViewPagerAdapter(this)
//        binding.viewPagerUserGuide.registerOnPageChangeCallback(object : OnPageChangeCallback() {
//
//            override fun onPageSelected(position: Int) {
//                super.onPageSelected(position)
//                binding.tvNext.text = getString(R.string.next)
//                binding.tvNext.setOnClickListener {
//                    binding.viewPagerUserGuide.currentItem += 1
//                }
//                when (position) {
//                    0 -> {
//                        binding.tvUserGuideTitle.text = requireContext().getString(R.string.user_guide_first_step_number)
//                        binding.ivCircleIndicator.setImageResource(R.drawable.ic_indicator_first_step)
//                    }
//                    1 -> {
//                        binding.tvUserGuideTitle.text = requireContext().getString(R.string.user_guide_second_step_number)
//                        binding.ivCircleIndicator.setImageResource(R.drawable.ic_indicator_second_step)
//                    }
//                    2 -> {
//                        binding.tvUserGuideTitle.text = requireContext().getString(R.string.user_guide_third_step_number)
//                        binding.ivCircleIndicator.setImageResource(R.drawable.ic_indicator_third_step)
//                        binding.tvNext.text = getString(R.string.finished)
//                        binding.tvNext.setOnClickListener {
//                            onClickDismiss()
//                        }
//                    }
//                }
//            }
//        })
//        (dialog as? BottomSheetDialog)?.behavior?.state = STATE_EXPANDED
//        setUpClickEvent()
//        return binding.root
//    }
//
//    private fun setUpClickEvent() {
//        binding.tvNext.setOnClickListener {
//            binding.viewPagerUserGuide.currentItem += 1
//        }
//    }
//    fun onClickDismiss() {
//        if (isMain) (this.activity as MainActivity).showLinkNumberDialog()
//        dialog?.dismiss()
//    }
//}




