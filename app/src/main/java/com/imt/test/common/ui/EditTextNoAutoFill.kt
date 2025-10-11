package com.imt.test.common.ui

import android.content.Context
import android.util.AttributeSet
import androidx.appcompat.widget.AppCompatEditText

class EditTextNoAutoFill (context: Context, attrs: AttributeSet? = null) :
    AppCompatEditText(context, attrs) {
    override fun getAutofillType(): Int {
        // Return the desired autofill type here
         return AUTOFILL_TYPE_NONE //Example: Disable autofill for this EditText
    }
}