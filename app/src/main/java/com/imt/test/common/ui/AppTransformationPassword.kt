package com.imt.test.common.ui

import android.os.Handler
import android.os.Looper
import android.text.method.PasswordTransformationMethod
import android.view.View


class AsteriskPasswordTransformationMethod : PasswordTransformationMethod() {
    var lastActionWasDelete = false
    override fun getTransformation(source: CharSequence, view: View): CharSequence {
        return PasswordCharSequence(source)
    }

    override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
        super.onTextChanged(s, start, before, count)
        lastActionWasDelete = before > count
    }

    private inner class PasswordCharSequence(var source: CharSequence) :CharSequence{
        override val length: Int
            get() = source.length

        override fun get(index: Int): Char {
            //This is the check which makes sure the last character is shown
            if (!lastActionWasDelete && index == source.length - 1) {
                return source[index]
            }
            return '⚫'
        }

        override fun subSequence(startIndex: Int, endIndex: Int): CharSequence {
            return source.subSequence(startIndex,endIndex)
        }

    }
}