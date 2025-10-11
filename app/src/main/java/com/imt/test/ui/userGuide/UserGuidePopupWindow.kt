package com.imt.test.ui.userGuide

import android.annotation.SuppressLint
import android.app.Activity
import android.content.Context
import android.graphics.Rect
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.widget.ImageView
import android.widget.PopupWindow
import android.widget.TextView
import androidx.fragment.app.FragmentManager
import androidx.lifecycle.Lifecycle
import androidx.viewpager2.widget.ViewPager2
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.imt.test.R
import com.imt.test.common.util.SharedPrefUtils
import com.imt.test.common.util.Utils
import com.imt.test.ui.MainActivity


class UserGuidePopupWindow {
    //PopupWindow display method
    @SuppressLint("InternalInsetResource", "DiscouragedApi", "InflateParams")
    fun showPopupWindow(
        view: View,
        activity: Activity,
        fragmentManager: FragmentManager,
        lifecycle: Lifecycle
    ) {
        val userId = Utils.getUserId(view.context)
        val skipUserGuideKey = SharedPrefUtils.SKIP_USER_GUIDE + userId
        SharedPrefUtils.saveData(view.context, skipUserGuideKey, true)

        val r = Rect()
        (activity as MainActivity).mViewBinding.root.getWindowVisibleDisplayFrame(r)
        val screenHeight = r.bottom - r.top
        val bottomNav = activity.findViewById<BottomNavigationView>(R.id.bottomNavigationView)
        val toolbar = activity.findViewById<MaterialToolbar>(R.id.toolbar)
        val availableScreenHeight =
            screenHeight - toolbar.measuredHeight - bottomNav.measuredHeight

        var navigationBarHeight = 0
        val resourceId: Int =
            activity.resources.getIdentifier("navigation_bar_height", "dimen", "android")
        if (resourceId > 0) {
            navigationBarHeight = activity.resources.getDimensionPixelSize(resourceId)
        }

//        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
//            navigationBarHeight =
//                activity.windowManager.currentWindowMetrics.windowInsets.getInsets(WindowInsets.Type.navigationBars()).bottom
//        } else {
//            activity.windowManager.defaultDisplay.getMetrics(DisplayMetrics())
//        }
//        ViewCompat.setOnApplyWindowInsetsListener(view) { v, insets ->
//            navigationBarHeight = insets.getInsets(WindowInsetsCompat.Type.systemBars()).bottom
//            return@setOnApplyWindowInsetsListener insets
//        }
//        val statusBarHeight = Rect().apply {
//            activity.window.decorView.getWindowVisibleDisplayFrame(this)
//        }.top
//        val bottomNavHeight = activity.findViewById<BottomNavigationView>(R.id.bottomNavigationView).height
//        val toolbarHeight = activity.findViewById<MaterialToolbar>(R.id.toolbar).measuredHeight
//        val height = context.resources.displayMetrics.heightPixels - toolbarHeight - bottomNavHeight
        val width = view.context.resources.displayMetrics.widthPixels

        PopupWindow(width, availableScreenHeight).apply {
            isFocusable = true
            isOutsideTouchable = true
            val inflater = view.context.getSystemService(Context.LAYOUT_INFLATER_SERVICE) as LayoutInflater
            contentView = inflater.inflate(R.layout.fragment_bottomsheet_user_guide, null)
            contentView.apply {
                val viewPagerUserGuide = contentView.findViewById<ViewPager2>(R.id.viewPager_userGuide)
                val tvNext = contentView.findViewById<TextView>(R.id.tv_next)
                val ivCircleIndicator = contentView.findViewById<ImageView>(R.id.iv_circleIndicator)
                val tvTitle = contentView.findViewById<TextView>(R.id.tv_userGuideTitle)
                val spacer = contentView.findViewById<View>(R.id.view_userGuide)
                spacer.setOnClickListener {
//                    dismiss()
                }

                setOnDismissListener {
                    val skipNumberLinkDialogKey = SharedPrefUtils.SKIP_LINK_NUMBER_DIALOG + userId
                    val shouldSkipNumberLinkDialog = SharedPrefUtils.getBooleanData(context, skipNumberLinkDialogKey)
                    if (!shouldSkipNumberLinkDialog && !Utils.isUserUnderage(context)) {
                        activity.showLinkNumberDialog()
                        SharedPrefUtils.saveData(view.context, skipNumberLinkDialogKey, true)
                    }
                }

                viewPagerUserGuide.adapter = ViewPagerAdapter(fragmentManager, lifecycle)
                viewPagerUserGuide.registerOnPageChangeCallback(object : ViewPager2.OnPageChangeCallback() {
                    override fun onPageSelected(position: Int) {
                        super.onPageSelected(position)
                        tvNext.text = context.getString(R.string.next)
                        tvNext.setOnClickListener {
                            viewPagerUserGuide.currentItem += 1
                        }
                        when (position) {
                            0 -> {
                                tvTitle.text = context.getString(R.string.user_guide_first_step_number)
                                ivCircleIndicator.setImageResource(R.drawable.ic_indicator_first_step)
                            }

                            1 -> {
                                tvTitle.text = context.getString(R.string.user_guide_second_step_number)
                                ivCircleIndicator.setImageResource(R.drawable.ic_indicator_second_step)
                            }

                            2 -> {
                                tvTitle.text = context.getString(R.string.user_guide_third_step_number)
                                ivCircleIndicator.setImageResource(R.drawable.ic_indicator_third_step)
                                tvNext.text = context.getString(R.string.finished)
                                tvNext.setOnClickListener {
                                    dismiss()
                                }
                            }
                        }
                    }
                })
            }
        }.also {
            it.showAtLocation(
                view,
                Gravity.BOTTOM,
                0,
                bottomNav.measuredHeight + navigationBarHeight
            )
        }
    }
}