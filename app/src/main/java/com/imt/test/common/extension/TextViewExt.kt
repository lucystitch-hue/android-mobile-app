package com.imt.test.common.extension

import android.os.Build
import androidx.annotation.StyleRes
import androidx.appcompat.widget.AppCompatTextView

fun AppCompatTextView.setTextStyle(@StyleRes resId: Int) {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
        setTextAppearance(resId)
    } else {
        setTextAppearance(context, resId)
    }
}