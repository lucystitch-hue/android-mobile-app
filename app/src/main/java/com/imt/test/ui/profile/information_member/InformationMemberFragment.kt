package com.imt.test.ui.profile.information_member

import android.annotation.SuppressLint
import android.content.Context
import android.content.res.ColorStateList
import android.graphics.Color
import android.os.Bundle
import android.text.Editable
import android.text.Spannable
import android.text.SpannableString
import android.text.TextWatcher
import android.text.method.PasswordTransformationMethod
import android.text.method.SingleLineTransformationMethod
import android.text.style.ForegroundColorSpan
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.InputMethodManager
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.EditText
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.activity.OnBackPressedCallback
import androidx.core.content.res.ResourcesCompat
import androidx.core.view.isVisible
import androidx.core.widget.doOnTextChanged
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import com.imt.test.R
import com.imt.test.common.Constants
import com.imt.test.common.ui.BaseFragment
import com.imt.test.common.util.Utils
import com.imt.test.common.util.blockUi
import com.imt.test.common.util.navigateSafely
import com.imt.test.common.util.removeStyling
import com.imt.test.common.util.setAllEnabled
import com.imt.test.common.util.setAllEnabledWithException
import com.imt.test.data.network.common.Status
import com.imt.test.databinding.FragmentInformationMemberBinding
import dagger.hilt.android.AndroidEntryPoint
import java.time.LocalDate
import java.time.YearMonth
import java.util.Calendar
import kotlin.math.min

/*
* Oct 19, 2023: Update password policy
* */

@AndroidEntryPoint
class InformationMemberFragment :
    BaseFragment<RegisterViewModel, FragmentInformationMemberBinding>() {

    override val mViewModel: RegisterViewModel by activityViewModels<RegisterViewModel>()
    private lateinit var yearArray: ArrayList<String>
    private lateinit var monthArray: ArrayList<String>
    private var dateArray: ArrayList<String> = arrayListOf()
    private var previousText = ""
//    private var isShow = false

    override fun createViewBinding(inflater: LayoutInflater): FragmentInformationMemberBinding {
        return FragmentInformationMemberBinding.inflate(inflater)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        mViewBinding.edPostCodeInformationMember.removeStyling()

        mViewBinding.edPostCodeInformationMember.importantForAutofill = EditText.IMPORTANT_FOR_AUTOFILL_NO

        mViewBinding.edPostCodeInformationMember.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {
                previousText = s.toString()
            }

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                // No action needed here
            }

            override fun afterTextChanged(s: Editable?) {
                val currentText = s.toString()
                if (currentText != previousText) {
                    val cursorPosition = mViewBinding.edPostCodeInformationMember.selectionStart
                    mViewBinding.edPostCodeInformationMember.removeTextChangedListener(this)
                    mViewBinding.edPostCodeInformationMember.setText(currentText)
                    mViewBinding.edPostCodeInformationMember.setSelection(min(cursorPosition, currentText.length))
                    mViewBinding.edPostCodeInformationMember.addTextChangedListener(this)
                }
            }
        })

        setUpDateOfBirthDropdown()
        implement()

        //hide soft keyboard
        mViewBinding.ctContent.setOnClickListener {
            val imm = context?.getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
            imm.hideSoftInputFromWindow(view.windowToken, 0)
        }

        mViewBinding.btnNextInformationMember.setOnClickListener {
            mViewBinding.root.setAllEnabled(false)
            requireActivity().blockUi(true)
            changeTextColour(false)
            requireActivity().currentFocus?.let {
                val inputManager =
                    requireActivity().getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
                inputManager.hideSoftInputFromWindow(view.windowToken, InputMethodManager.HIDE_NOT_ALWAYS)
            }
            requireActivity().onBackPressedDispatcher.addCallback(
                viewLifecycleOwner,
                object : OnBackPressedCallback(true) {
                    override fun handleOnBackPressed() {
                    }
                })
            getInput()
        }

        mViewBinding.tvLoginInquiries.setOnClickListener {
            Utils.goToInquiryExternal(mContext, 2)
        }

        mViewModel.setEmail(this.arguments?.getString(getString(R.string.email_key), "") ?: "")
        mViewModel.setUserId(this.arguments?.getString(getString(R.string.userId_key), "") ?: "")
        mViewBinding.edMailAddress.setText(mViewModel.getEmail())
        mViewBinding.edMailAddress.isEnabled = false

//        mViewBinding.edPasswordInformationMember.removeStyling()
//        mViewBinding.edConfirmPasswordInformationMember.removeStyling()

        mViewBinding.ivPasswordVisibility.setOnClickListener {
            if (mViewBinding.edPasswordInformationMember.transformationMethod is PasswordTransformationMethod) {
                mViewBinding.ivPasswordVisibility.setImageDrawable(
                    ResourcesCompat.getDrawable(resources, R.drawable.ic_password_invisible, null)
                )
                mViewBinding.edPasswordInformationMember.transformationMethod = SingleLineTransformationMethod()
            } else {
                mViewBinding.edPasswordInformationMember.transformationMethod = PasswordTransformationMethod()
                mViewBinding.ivPasswordVisibility.setImageDrawable(
                    ResourcesCompat.getDrawable(resources, R.drawable.ic_password_visible, null)
                )
            }
            mViewBinding.edPasswordInformationMember.setSelection(mViewBinding.edPasswordInformationMember.text.length)
        }

        mViewBinding.ivPasswordConfirmVisibility.setOnClickListener {
            if (mViewBinding.edConfirmPasswordInformationMember.transformationMethod is PasswordTransformationMethod) {
                mViewBinding.ivPasswordConfirmVisibility.setImageDrawable(
                    ResourcesCompat.getDrawable(resources, R.drawable.ic_password_invisible, null)
                )
                mViewBinding.edConfirmPasswordInformationMember.transformationMethod = SingleLineTransformationMethod()
            } else {
                mViewBinding.edConfirmPasswordInformationMember.transformationMethod = PasswordTransformationMethod()
                mViewBinding.ivPasswordConfirmVisibility.setImageDrawable(
                    ResourcesCompat.getDrawable(resources, R.drawable.ic_password_visible, null)
                )
            }
            mViewBinding.edConfirmPasswordInformationMember.setSelection(mViewBinding.edConfirmPasswordInformationMember.text.length)
        }

        setBtnState()
    }

    private fun setTextTitle(title: String, textView: TextView) {
        val spannable = SpannableString(title)
        spannable.setSpan(
            ForegroundColorSpan(Color.RED),
            title.length - 1,
            title.length,
            Spannable.SPAN_INCLUSIVE_EXCLUSIVE
        )
        textView.text = spannable
    }

    private fun implement() {
//        val passWordInformation = getString(R.string.password_information) + " *"
//        val confirmPassWordInformation = getString(R.string.confirm_password_information) + " *"
//        val postCodeInformationMember = getString(R.string.post_code_information_member) + " *"
//        val gender = getString(R.string.gender) + " *"
////        val dayOrBirth = getString(R.string.day_or_birth) + " *"
//        val profession = getString(R.string.profession) + " *"
//        val horseInformationMember =
//            getString(R.string.horse_racing_start_year_information_member) + " *"
//        val spannablePassword = SpannableString(passWordInformation)
//        val spannableConfirmPassword = SpannableString(confirmPassWordInformation)
//        val spannablePostCode = SpannableString(postCodeInformationMember)
//        val spannableGender = SpannableString(gender)
//        val spannableProfession = SpannableString(profession)
//        val spannableHorse = SpannableString(horseInformationMember)
//        val spannableDayOrBirth = SpannableString(dayOrBirth)

        setTextTitle(getString(R.string.password_information) + " *", mViewBinding.tvPasswordInformationMember)
        setTextTitle(
            getString(R.string.confirm_password_information) + " *",
            mViewBinding.tvConfirmPasswordInformationMember
        )
        setTextTitle(
            getString(R.string.post_code_information_member) + " *",
            mViewBinding.tvPostCodeInformationMember
        )
        setTextTitle(getString(R.string.gender) + " *", mViewBinding.tvGenderInformationMember)
        setTextTitle(getString(R.string.profession) + " *", mViewBinding.tvProfessionInformationMember)
        setTextTitle(
            getString(R.string.horse_racing_start_year_information_member) + " *",
            mViewBinding.tvHorseInformationMember
        )
        setTextTitle(getString(R.string.day_or_birth) + " *", mViewBinding.tvDayOrBirth)

//        handleEditTextChanges(
//            mViewBinding.edConfirmPasswordInformationMember,
//            mViewBinding.tvConfirmPasswordInformationMember,
//            getString(R.string.confirm_password_information),
//            confirmPassWordInformation, spannableConfirmPassword,
//            isNameLastName = false, isNameFurigana = false
//        )
//        handleEditTextChanges(
//            mViewBinding.edPostCodeInformationMember,
//            mViewBinding.tvPostCodeInformationMember,
//            getString(R.string.post_code_information_member),
//            postCodeInformationMember, spannablePostCode,
//            isNameLastName = false, isNameFurigana = false
//        )
//        handleEditTextChanges(
//            mViewBinding.edPasswordInformationMember,
//            mViewBinding.tvPasswordInformationMember,
//            getString(R.string.password_information),
//            passWordInformation,
//            spannablePassword,
//            isNameLastName = false,
//            isNameFurigana = false
//        )

        //implement spinner
        val lisGender = mViewModel.getGenderList().toTypedArray()
        handleTvColorSpinner(
            lisGender,
            mViewBinding.spnGenderInformationMember,
//            spannableGender,
//            mViewBinding.tvGenderInformationMember,
//            getString(R.string.gender),
//            gender,
            false
        )

        val jobList = mViewModel.getJobList().toTypedArray()
        handleTvColorSpinner(
            jobList,
            mViewBinding.spnProfessionInformationMember,
//            spannableProfession,
//            mViewBinding.tvProfessionInformationMember,
//            getString(R.string.profession),
//            profession,
            false
        )

        var listHorseInformation = arrayOf("Option")
        val calendar: Calendar = Calendar.getInstance()
        val year: Int = calendar.get(Calendar.YEAR)
        for (i in 1945..year) {
            listHorseInformation += i.toString()
        }
        handleTvColorSpinner(
            listHorseInformation,
            mViewBinding.spnHorseInformationMember,
//            spannableHorse,
//            mViewBinding.tvHorseInformationMember,
//            getString(R.string.horse_racing_start_year_information_member),
//            horseInformationMember,
            false
        )

        mViewBinding.edPostCodeInformationMember.doOnTextChanged { _, _, _, _ -> setBtnState() }
        mViewBinding.edPasswordInformationMember.doOnTextChanged { _, _, _, _ -> setBtnState() }
        mViewBinding.edConfirmPasswordInformationMember.doOnTextChanged { _, _, _, _ ->
//            if (!isShow) {
//                isShow = true
//                viewLifecycleOwner.lifecycleScope.launch {
//                    delay(3000L)
//                    isShow = false
//                }
//                if (!Utils.isValidPassword(mViewBinding.edPasswordInformationMember.text.toString())) {
//                    showValidation(getString(R.string.incorrect_password_format))
//                }
//            }
            setBtnState()
        }
    }


//        var lstYear = arrayOf("Year", "～1953Year")
//        for (i in 1954 until year + 1) {
//            lstYear += i.toString() + "Year"
//        }
//        handleYearSpinner(
//            lstYear,
//            mViewBinding.spnYear,
//            spannableDayOrBirth,
//            mViewBinding.tvDayOrBirth,
//            getString(R.string.day_or_birth),
//            dayOrBirth
//        )
//
//        val lstMonth = arrayOf(
//            "Month", "1Month", "2Month", "3Month", "4Month", "5Month",
//            "6Month", "7Month", "8Month", "9Month", "10Month", "11Month", "12Month"
//        )
//        handleMonthSpinner(
//            lstMonth,
//            mViewBinding.spnMonth,
//            spannableDayOrBirth,
//            mViewBinding.tvDayOrBirth,
//            getString(R.string.day_or_birth),
//            dayOrBirth,
//        )
//
//        val lstDays = arrayOf("Day")
//        handleTvColorSpinner(
//            lstDays,
//            mViewBinding.spnDay,
//            spannableDayOrBirth,
//            mViewBinding.tvDayOrBirth,
//            getString(R.string.day_or_birth),
//            dayOrBirth,
//            true
//        )

//    @SuppressLint("ClickableViewAccessibility")
//    private fun handleMonthSpinner(
//        listString: Array<String>,
//        spinner: Spinner,
//        spannable: SpannableString,
//        textView: TextView,
//        defaultText: String,
//        newText: String
//    ) {
//        val adapterSpinner = object : ArrayAdapter<String>(mContext, android.R.layout.simple_spinner_item, listString) {
//            override fun isEnabled(position: Int): Boolean {
//                return true
//            }
//
//            override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
//                // Get the item view
//                val view = super.getDropDownView(
//                    position, convertView, parent
//                )
//                val textView = view as TextView
//                if (position == 0) {
//                    // Set the hint text color gray
//                    textView.setTextColor(resources.getColor(R.color.text_disable_color))
//                } else {
//                    textView.setTextColor(Color.BLACK)
//                }
//                return view
//            }
//
//            override fun getDropDownView(
//                position: Int,
//                convertView: View?,
//                parent: ViewGroup
//            ): View {
//                // Get the item view
//                val view = super.getDropDownView(
//                    position, convertView, parent
//                )
//                val textView = view as TextView
//                if (position == 0) {
//                    // Set the hint text color gray
//                    textView.setTextColor(resources.getColor(R.color.text_disable_color))
//                } else {
//                    textView.setTextColor(Color.BLACK)
//                }
//                return view
//            }
//        }
//        adapterSpinner.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
//        spinner.adapter = adapterSpinner
//        spinner.onItemSelectedListener =
//            object : AdapterView.OnItemSelectedListener {
//                override fun onItemSelected(
//                    parent: AdapterView<*>?,
//                    view: View?,
//                    position: Int,
//                    id: Long
//                ) {
//                    var lstDays = arrayOf("Day")
//                    val dayOrBirth = getString(R.string.day_or_birth) + " *"
//                    val spannableDayOrBirth = SpannableString(dayOrBirth)
//                    if (position == 2) {
//                        if (mViewBinding.spnYear.selectedItemId.toInt().rem(4) == 0) {
//                            for (i in 1 until 30) {
//                                lstDays += i.toString() + "Day"
//                            }
//                        } else {
//                            for (i in 1 until 29) {
//                                lstDays += i.toString() + "Day"
//                            }
//                        }
//                    } else if (position == 4
//                        || position == 6
//                        || position == 9
//                        || position == 11
//                    ) {
//                        for (i in 1 until 31) {
//                            lstDays += i.toString() + "Day"
//                        }
//                    } else {
//                        for (i in 1 until 32) {
//                            lstDays += i.toString() + "Day"
//                        }
//
//                    }
//                    handleTvColorSpinner(
//                        lstDays,
//                        mViewBinding.spnDay,
//                        spannableDayOrBirth,
//                        mViewBinding.tvDayOrBirth,
//                        getString(R.string.day_or_birth),
//                        dayOrBirth,
//                        true
//                    )
//                }
//
//                override fun onNothingSelected(parent: AdapterView<*>?) {
//                    spannable.setSpan(
//                        resources.getColor(R.color.colorPrimary),
//                        0, defaultText.length,
//                        Spannable.SPAN_EXCLUSIVE_EXCLUSIVE
//                    )
//                    spannable.setSpan(
//                        ForegroundColorSpan(Color.RED),
//                        defaultText.length,
//                        newText.length,
//                        Spannable.SPAN_EXCLUSIVE_EXCLUSIVE
//                    )
//                    textView.text = spannable
//                }
//            }
//        spinner.setOnTouchListener { _, _ ->
//            val imm = context?.getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
//            imm.hideSoftInputFromWindow(view?.windowToken, 0)
//            false
//        }
//    }


//    @SuppressLint("ClickableViewAccessibility")
//    private fun handleYearSpinner(
//        listString: Array<String>,
//        spinner: Spinner,
//        spannable: SpannableString,
//        textView: TextView,
//        defaultText: String,
//        newText: String
//    ) {
//
//        val adapterSpinner = object : ArrayAdapter<String>(mContext, android.R.layout.simple_spinner_item, listString) {
//            override fun isEnabled(position: Int): Boolean {
//                return true
//            }
//
//            override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
//                // Get the item view
//                val view = super.getDropDownView(
//                    position, convertView, parent
//                )
//                val textView = view as TextView
//                if (position == 0) {
//                    // Set the hint text color gray
//                    textView.setTextColor(resources.getColor(R.color.text_disable_color))
//                } else {
//                    textView.setTextColor(Color.BLACK)
//                }
//                return view
//            }
//
//            override fun getDropDownView(
//                position: Int,
//                convertView: View?,
//                parent: ViewGroup
//            ): View {
//                // Get the item view
//                val view = super.getDropDownView(
//                    position, convertView, parent
//                )
//                val textView = view as TextView
//                if (position == 0) {
//                    // Set the hint text color gray
//                    textView.setTextColor(resources.getColor(R.color.text_disable_color))
//                } else {
//                    textView.setTextColor(Color.BLACK)
//                }
//                return view
//            }
//        }
//        adapterSpinner.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
//        spinner.adapter = adapterSpinner
//        spinner.onItemSelectedListener =
//            object : AdapterView.OnItemSelectedListener {
//                override fun onItemSelected(
//                    parent: AdapterView<*>?,
//                    view: View?,
//                    position: Int,
//                    id: Long
//                ) {
//                    var lstDays = arrayOf("Day")
//                    val dayOrBirth = getString(R.string.day_or_birth) + " *"
//                    val spannableDayOrBirth = SpannableString(dayOrBirth)
//                    val month = mViewBinding.spnMonth.selectedItemId.toInt()
//                    if (month == 2) {
//                        if (position.rem(4) == 0) {
//                            for (i in 1 until 30) {
//                                lstDays += i.toString() + "Day"
//                            }
//                        } else {
//                            for (i in 1 until 29) {
//                                lstDays += i.toString() + "Day"
//                            }
//                        }
//                    } else if (month == 4
//                        || month == 6
//                        || month == 9
//                        || month == 11
//                    ) {
//                        for (i in 1 until 31) {
//                            lstDays += i.toString() + "Day"
//                        }
//                    } else {
//                        for (i in 1 until 32) {
//                            lstDays += i.toString() + "Day"
//                        }
//
//                    }
//                    handleTvColorSpinner(
//                        lstDays,
//                        mViewBinding.spnDay,
//                        spannableDayOrBirth,
//                        mViewBinding.tvDayOrBirth,
//                        getString(R.string.day_or_birth),
//                        dayOrBirth,
//                        true
//                    )
//                }
//
//                override fun onNothingSelected(parent: AdapterView<*>?) {
//                    spannable.setSpan(
//                        resources.getColor(R.color.colorPrimary),
//                        0, defaultText.length,
//                        Spannable.SPAN_EXCLUSIVE_EXCLUSIVE
//                    )
//                    spannable.setSpan(
//                        ForegroundColorSpan(Color.RED),
//                        defaultText.length,
//                        newText.length,
//                        Spannable.SPAN_EXCLUSIVE_EXCLUSIVE
//                    )
//                    textView.text = spannable
//                }
//            }
//        spinner.setOnTouchListener { _, _ ->
//            val imm = context?.getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
//            imm.hideSoftInputFromWindow(view?.windowToken, 0)
//            false
//        }
//    }

    @SuppressLint("ClickableViewAccessibility")
    private fun handleTvColorSpinner(
        listString: Array<String>,
        spinner: Spinner,
//        spannable: SpannableString,
//        textView: TextView,
//        defaultText: String,
//        newText: String,
        isDayOrBirth: Boolean
    ) {
        val adapterSpinner = object : ArrayAdapter<String>(mContext, android.R.layout.simple_spinner_item, listString) {
            override fun isEnabled(position: Int): Boolean {
                return true
            }

            override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
                // Get the item view
                val view = super.getDropDownView(
                    position, convertView, parent
                )
                val textView = view as TextView
                if (position == 0) {
                    // Set the hint text color gray
                    textView.setTextColor(resources.getColor(R.color.text_disable_color, null))
                } else {
//                    textView.setTextColor(Color.BLACK)
                }
                return view
            }

            override fun getDropDownView(
                position: Int,
                convertView: View?,
                parent: ViewGroup
            ): View {
                // Get the item view
                val view = super.getDropDownView(
                    position, convertView, parent
                )
                val textView = view as TextView
                if (position == 0) {
                    // Set the hint text color gray
                    textView.setTextColor(resources.getColor(R.color.text_disable_color, null))
                } else {
                    textView.setTextColor(resources.getColor(R.color.text_primary_color, null))
                }
                return view
            }
        }
        adapterSpinner.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinner.adapter = adapterSpinner
        spinner.onItemSelectedListener =
            object : AdapterView.OnItemSelectedListener {
                override fun onItemSelected(
                    parent: AdapterView<*>?,
                    view: View?,
                    position: Int,
                    id: Long
                ) {
//                    if (isDayOrBirth) {
//                        if (position != 0 && mViewBinding.spnYear.selectedItemPosition != 0 &&
//                            mViewBinding.spnMonth.selectedItemPosition != 0 &&
//                            mViewBinding.spnDay.selectedItemPosition != 0
//                        ) {
//                            textView.text = defaultText
//                        } else {
//                            spannable.setSpan(
//                                resources.getColor(R.color.colorPrimary),
//                                0, defaultText.length,
//                                Spannable.SPAN_EXCLUSIVE_EXCLUSIVE
//                            )
//                            spannable.setSpan(
//                                ForegroundColorSpan(Color.RED),
//                                defaultText.length,
//                                newText.length,
//                                Spannable.SPAN_EXCLUSIVE_EXCLUSIVE
//                            )
//                            textView.text = spannable
//                        }
//                    } else {
//                        if (position == 0) {
//                            spannable.setSpan(
//                                resources.getColor(R.color.colorPrimary),
//                                0, defaultText.length,
//                                Spannable.SPAN_EXCLUSIVE_EXCLUSIVE
//                            )
//                            spannable.setSpan(
//                                ForegroundColorSpan(Color.RED),
//                                defaultText.length,
//                                newText.length,
//                                Spannable.SPAN_EXCLUSIVE_EXCLUSIVE
//                            )
//                            textView.text = spannable
//                        } else {
//                            textView.text = defaultText
//                        }
//                    }
                    setBtnState()
                }

                override fun onNothingSelected(parent: AdapterView<*>?) {

//                    spannable.setSpan(
//                        resources.getColor(R.color.colorPrimary),
//                        0, defaultText.length,
//                        Spannable.SPAN_EXCLUSIVE_EXCLUSIVE
//                    )
//                    spannable.setSpan(
//                        ForegroundColorSpan(Color.RED),
//                        defaultText.length,
//                        newText.length,
//                        Spannable.SPAN_EXCLUSIVE_EXCLUSIVE
//                    )
//                    textView.text = spannable
                }
            }
        spinner.setOnTouchListener { _, _ ->
            val imm = context?.getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
            imm.hideSoftInputFromWindow(view?.windowToken, 0)
            false
        }
    }

    private fun handleEditTextChanges(
        editText: EditText,
        textView: TextView,
        defaultText: String,
        newText: String,
        spannable: SpannableString,
        isNameLastName: Boolean,
        isNameFurigana: Boolean
    ) {
        handleColorDefaultTextView(editText, textView, defaultText, newText, spannable)
        editText.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {

            }

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {

            }

            override fun afterTextChanged(s: Editable?) {
                if (s.isNullOrEmpty() && !isNameLastName && !isNameFurigana) {
                    spannable.setSpan(
                        resources.getColor(R.color.colorPrimary, null),
                        0, defaultText.length,
                        Spannable.SPAN_EXCLUSIVE_EXCLUSIVE
                    )
                    spannable.setSpan(
                        ForegroundColorSpan(Color.RED),
                        defaultText.length,
                        newText.length,
                        Spannable.SPAN_EXCLUSIVE_EXCLUSIVE
                    )
                    textView.text = spannable
                } else {
                    textView.text = defaultText
                }
            }

        })
    }

    private fun handleColorDefaultTextView(
        editText: EditText,
        textView: TextView,
        defaultText: String,
        newText: String,
        spannable: SpannableString,
    ) {
        if (editText.text.isNullOrEmpty()) {
            spannable.setSpan(
                resources.getColor(R.color.colorPrimary, null),
                0, defaultText.length,
                Spannable.SPAN_EXCLUSIVE_EXCLUSIVE
            )
            spannable.setSpan(
                ForegroundColorSpan(Color.RED),
                defaultText.length,
                newText.length,
                Spannable.SPAN_EXCLUSIVE_EXCLUSIVE
            )
            textView.text = spannable
        } else {
            textView.text = defaultText
        }
    }

    private fun getInput() {
        if (validate()) {
            if (mViewBinding.edPostCodeInformationMember.text.toString() == Constants.OVERSEA_ZIPCODE) moveToNext()
            else mViewModel.checkPostalCode(mViewBinding.edPostCodeInformationMember.text.toString())
                .observe(viewLifecycleOwner) {
                    when (it.status) {
                        Status.LOADING -> {
                            mViewBinding.progressIndicatorRegisterInfo.isVisible = true
                        }

                        Status.SUCCESS -> {
                            mViewBinding.progressIndicatorRegisterInfo.isVisible = false
                            it.data?.let { response ->
                                if (response.status == 200 && response.results != null) {
                                    moveToNext()
                                } else {
                                    requireActivity().blockUi(false)
                                    changeTextColour(true)
                                    mViewBinding.root.setAllEnabledWithException(true, mViewBinding.edMailAddress)
                                    requireActivity().onBackPressedDispatcher.addCallback(
                                        viewLifecycleOwner,
                                        object : OnBackPressedCallback(true) {
                                            override fun handleOnBackPressed() {
                                                findNavController().popBackStack()
                                            }
                                        })
                                    Toast.makeText(
                                        requireContext(),
                                        getString(R.string.enter_postal_code),
                                        Toast.LENGTH_SHORT
                                    )
                                        .show()
                                }
                            }
                        }

                        Status.ERROR -> {
                            mViewBinding.root.setAllEnabledWithException(true, mViewBinding.edMailAddress)
                            requireActivity().blockUi(false)
                            changeTextColour(true)
                            requireActivity().onBackPressedDispatcher.addCallback(
                                viewLifecycleOwner,
                                object : OnBackPressedCallback(true) {
                                    override fun handleOnBackPressed() {
                                        findNavController().popBackStack()
                                    }
                                })
                            mViewBinding.progressIndicatorRegisterInfo.isVisible = false
                            Toast.makeText(requireContext(), it.message, Toast.LENGTH_SHORT)
                                .show()
                        }
                    }
                }

        } else {
            mViewBinding.root.setAllEnabledWithException(true, mViewBinding.edMailAddress)
            requireActivity().blockUi(false)
            changeTextColour(true)
            requireActivity().onBackPressedDispatcher.addCallback(
                viewLifecycleOwner,
                object : OnBackPressedCallback(true) {
                    override fun handleOnBackPressed() {
                        findNavController().popBackStack()
                    }
                })
        }
    }

    private fun validate(): Boolean {
        if (mViewBinding.spnYear.text == "Year") {
            showValidation(getString(R.string.select_birth_year))
            return false
        } else if (mViewBinding.spnMonth.text == "Month") {
            showValidation(getString(R.string.select_birth_month))
            return false
        } else if (mViewBinding.spnDay.text == "Day") {
            showValidation(getString(R.string.select_birth_day))
            return false
        } else if (mViewBinding.spnGenderInformationMember.selectedItemPosition == 0) {
            showValidation(getString(R.string.select_gender))
            return false
        } else if (mViewBinding.edPostCodeInformationMember.text?.isEmpty() == true) {
            showValidation(getString(R.string.enter_postal_code))
            return false
        } else if (mViewBinding.spnProfessionInformationMember.selectedItemPosition == 0) {
            showValidation(getString(R.string.select_occupation))
            return false
        } else if (mViewBinding.spnHorseInformationMember.selectedItemPosition == 0) {
            showValidation(getString(R.string.select_horse_racing_year))
            return false
        } else if (mViewBinding.edPasswordInformationMember.text.isEmpty()) {
            showValidation(getString(R.string.enter_password))
            return false
        } else if (!Utils.isValidPassword(mViewBinding.edPasswordInformationMember.text.toString())) {
            showValidation(getString(R.string.incorrect_password_format))
            return false
        } else if (mViewBinding.edConfirmPasswordInformationMember.text.isEmpty()) {
            showValidation(getString(R.string.confirm_password_register))
            return false
        } else if (mViewBinding.edPasswordInformationMember.text.toString() != mViewBinding.edConfirmPasswordInformationMember.text.toString()) {
            showValidation(getString(R.string.passwords_not_match))
            return false
        }
        return true
    }

    private fun showValidation(text: String) {
        Toast.makeText(requireContext(), text, Toast.LENGTH_SHORT).show()
    }

    private fun setUpDateOfBirthDropdown() {
        val dayOrBirth = getString(R.string.day_or_birth) + " *"
        val spannableDayOrBirth = SpannableString(dayOrBirth)


//        populateSpinner(yearArray, mViewBinding.spnYear, spannableDayOrBirth)
//        populateSpinner(monthArray, mViewBinding.spnMonth, spannableDayOrBirth)
//        populateSpinner(dateArray, mViewBinding.spnDay, spannableDayOrBirth)


        val currentYear = LocalDate.now().year
        yearArray = arrayListOf("Year")
        for (i in 1900..currentYear) {
            yearArray += i.toString()
        }
        if (dateArray.isEmpty()) {
            dateArray =
                arrayListOf("Day")
            for (i in 1..31) {
                dateArray += i.toString()
            }
        }
        monthArray = arrayListOf(
            "Month", "January", "February", "March", "April", "May",
            "June", "July", "August", "September", "October", "November", "December"
        )

        val dropdownHeight = if (resources.displayMetrics.density > 2.0) 1000 else 800
        // YEAR
        mViewBinding.spnYear.text = mViewModel.tempYear
        if (mViewBinding.spnYear.text == "Year") mViewBinding.spnYear.setTextColor(
            resources.getColor(
                R.color.text_disable_color,
                null
            )
        )
        mViewBinding.clSpnYear.post {
            mViewBinding.clSpnYear.setOnClickListener {
                SpinnerPopupWindow().show(
                    requireActivity(),
                    mViewBinding.clSpnYear.measuredWidth,
                    height = dropdownHeight,
                    view = mViewBinding.root,
                    yearArray,
//                    mViewBinding.clSpnYear.left,
//                    mViewBinding.spnYear.bottom - resources.getDimension(R.dimen.padding5).toInt(),
                    SpinnerType.YearSpinner,
                    mViewBinding.spnYear,
                    mViewBinding.spnDay,
                    mViewBinding.spnMonth,
                    mViewBinding.spnYear,
                    dateArray,
                    { setBtnState() },
                    it
                )
            }
        }

        // MONTH
        mViewBinding.spnMonth.text = mViewModel.tempMonth
        if (mViewBinding.spnMonth.text == "Month") mViewBinding.spnMonth.setTextColor(
            resources.getColor(
                R.color.text_disable_color,
                null
            )
        )
        mViewBinding.clSpnMonth.post {
            mViewBinding.clSpnMonth.setOnClickListener {
                SpinnerPopupWindow().show(
                    requireActivity(),
                    mViewBinding.clSpnMonth.measuredWidth,
                    height = dropdownHeight,
                    view = mViewBinding.root,
                    monthArray,
//                    mViewBinding.clSpnMonth.left,
//                    mViewBinding.spnMonth.bottom - resources.getDimension(R.dimen.padding5).toInt(),
                    SpinnerType.MonthSpinner,
                    mViewBinding.spnMonth,
                    mViewBinding.spnDay,
                    mViewBinding.spnMonth,
                    mViewBinding.spnYear,
                    dateArray,
                    { setBtnState() },
                    it
                )
            }
        }

        // DATE
        mViewBinding.spnDay.text = mViewModel.tempDate
        if (mViewBinding.spnDay.text == "Day") mViewBinding.spnDay.setTextColor(
            resources.getColor(
                R.color.text_disable_color,
                null
            )
        )
        mViewBinding.spnDay.text = mViewModel.tempDate
        mViewBinding.clSpnDay.post {
            mViewBinding.clSpnDay.setOnClickListener {
                SpinnerPopupWindow().show(
                    requireActivity(),
                    mViewBinding.clSpnDay.measuredWidth,
                    height = dropdownHeight,
                    view = mViewBinding.root,
                    dateArray,
//                    mViewBinding.clSpnDay.left,
//                    mViewBinding.spnDay.bottom - resources.getDimension(R.dimen.padding5).toInt(),
                    SpinnerType.DateSpinner,
                    mViewBinding.spnDay,
                    mViewBinding.spnDay,
                    mViewBinding.spnMonth,
                    mViewBinding.spnYear,
                    dateArray,
                    { setBtnState() },
                    it
                )
            }
        }
    }

    private fun setBtnState() {
        if (mViewBinding.spnYear.text == "Year" || mViewBinding.spnMonth.text == "Month" || mViewBinding.spnDay.text == "Day"
            || mViewBinding.spnGenderInformationMember.selectedItemPosition == 0
            || mViewBinding.edPostCodeInformationMember.text?.isEmpty() != false
            || mViewBinding.spnProfessionInformationMember.selectedItemPosition == 0
            || mViewBinding.spnHorseInformationMember.selectedItemPosition == 0
            || mViewBinding.edPasswordInformationMember.text.isEmpty()
            || mViewBinding.edConfirmPasswordInformationMember.text.isEmpty()
//            || !Utils.isValidPassword(mViewBinding.edPasswordInformationMember.text.toString())
//            || mViewBinding.edPasswordInformationMember.text.toString() != mViewBinding.edConfirmPasswordInformationMember.text.toString()
        ) {
            mViewBinding.btnNextInformationMember.isEnabled = false
            mViewBinding.btnNextInformationMember.backgroundTintList =
                ColorStateList.valueOf(ResourcesCompat.getColor(resources, R.color.button_disable, null))
        } else {
            mViewBinding.btnNextInformationMember.isEnabled = true
            mViewBinding.btnNextInformationMember.backgroundTintList =
                ColorStateList.valueOf(ResourcesCompat.getColor(resources, R.color.button_enable, null))
        }
    }

    private fun populateSpinner(valueList: ArrayList<String>, spinner: Spinner, spannable: SpannableString) {
        val arrayAdapter =
            object : ArrayAdapter<String>(requireContext(), R.layout.item_spinner_custom, valueList) {
                override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
                    // Get the item view
                    val view = super.getDropDownView(
                        position, convertView, parent
                    )
                    val textView = view as TextView
                    if (position == 0) {
                        // Set the hint text color gray
                        textView.setTextColor(resources.getColor(R.color.text_disable_color, null))
                    } else {
                        textView.setTextColor(Color.BLACK)
                    }
                    return view
                }

                override fun getDropDownView(
                    position: Int,
                    convertView: View?,
                    parent: ViewGroup
                ): View {
                    // Get the item view
                    val view = super.getDropDownView(
                        position, convertView, parent
                    )
                    val textView = view as TextView
                    if (position == 0) {
                        // Set the hint text color gray
                        textView.setTextColor(resources.getColor(R.color.text_disable_color, null))
                    } else {
                        textView.setTextColor(Color.BLACK)
                    }
                    return view
                }
            }
        arrayAdapter.setDropDownViewResource(R.layout.item_spinner_dropdown_custom)
        spinner.adapter = arrayAdapter
//        if(spinner == mViewBinding.spnYear){
//            spinner.setSelection(91)//default 1990
//        }
        spinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                // not Month & not Year
                if (mViewBinding.spnMonth.text != "Month"
                    && mViewBinding.spnYear.text != "Year"
                ) {
                    val selectedYear = mViewBinding.spnYear.text.toString().toInt()
                    val selectedMonth = monthArray.indexOf(mViewBinding.spnMonth.text.toString())
                    val daysInMonth = YearMonth.of(selectedYear, selectedMonth).lengthOfMonth()
                    val newDateArray = arrayListOf("Day")
                    for (i in 1..daysInMonth) {
                        newDateArray += i.toString()
                    }
                    dateArray.clear()
                    dateArray.addAll(newDateArray)
                }
                if (mViewBinding.spnDay.text.toString() !in dateArray)
                    mViewBinding.spnDay.text = dateArray.last().toString()


                // Red dot for on missing input field
//                val defaultText = getString(R.string.day_or_birth)
//                val newText = getString(R.string.day_or_birth) + " *"
//                if (position != 0 && mViewBinding.spnYear.selectedItemPosition != 0 &&
//                    mViewBinding.spnMonth.selectedItemPosition != 0 &&
//                    mViewBinding.spnDay.selectedItemPosition != 0
//                ) {
//                    mViewBinding.tvDayOrBirth.text = defaultText
//                } else {
//                    spannable.setSpan(
//                        resources.getColor(R.color.colorPrimary),
//                        0, defaultText.length,
//                        Spannable.SPAN_EXCLUSIVE_EXCLUSIVE
//                    )
//                    spannable.setSpan(
//                        ForegroundColorSpan(Color.RED),
//                        defaultText.length,
//                        newText.length,
//                        Spannable.SPAN_EXCLUSIVE_EXCLUSIVE
//                    )
//                    mViewBinding.tvDayOrBirth.text = spannable
//                }
            }

            override fun onNothingSelected(parent: AdapterView<*>?) {
            }
        }
    }

    private fun moveToNext() {
        mViewModel.tempYear = mViewBinding.spnYear.text.toString()
        mViewModel.tempMonth = mViewBinding.spnMonth.text.toString()
        mViewModel.tempDate = mViewBinding.spnDay.text.toString()
        var postCode = mViewBinding.edPostCodeInformationMember.text.toString()
        if(containsFullWidthNumerals(mViewBinding.edPostCodeInformationMember.text.toString())){
            postCode = convertFullWidthToHalfWidth(mViewBinding.edPostCodeInformationMember.text.toString())
        }
        mViewModel.getMemberInfo(
            birthYear = mViewBinding.spnYear.text.toString().dropLast(1).padStart(4, '0'),
            birthMonth = mViewBinding.spnMonth.text.toString().dropLast(1)
                .padStart(2, '0'),
            birthDay = mViewBinding.spnDay.text.toString().dropLast(1).padStart(2, '0'),
            password = mViewBinding.edPasswordInformationMember.text.toString(),
            postCode = postCode.ifEmpty { "0000000" },
            sex = mViewBinding.spnGenderInformationMember.selectedItemPosition,
            job = mViewBinding.spnProfessionInformationMember.selectedItemPosition,
            racingStartYear = mViewBinding.spnHorseInformationMember.selectedItem.toString()
        )
        findNavController().navigateSafely(
            InformationMemberFragmentDirections.showServicesInUseFragment()
        )
    }

    override fun onDestroyView() {
        super.onDestroyView()
        requireActivity().blockUi(false)
        requireActivity().onBackPressedDispatcher.addCallback(
            viewLifecycleOwner,
            object : OnBackPressedCallback(true) {
                override fun handleOnBackPressed() {
                    findNavController().popBackStack()
                }
            })
    }

    private fun changeTextColour(isEnable: Boolean) {
        if (isEnable) {
            mViewBinding.spnYear.setTextColor(mContext.getColor(R.color.text_primary_color))
            mViewBinding.spnMonth.setTextColor(mContext.getColor(R.color.text_primary_color))
            mViewBinding.spnDay.setTextColor(mContext.getColor(R.color.text_primary_color))
        } else {
            Color.parseColor("#808080").apply {
                mViewBinding.spnYear.setTextColor(this)
                mViewBinding.spnMonth.setTextColor(this)
                mViewBinding.spnDay.setTextColor(this)
            }
        }
    }

    fun containsFullWidthNumerals(input: String): Boolean {
        val fullWidthNumeralsPattern = Regex("[\\uFF10-\\uFF19]")
        return fullWidthNumeralsPattern.containsMatchIn(input)
    }

    fun convertFullWidthToHalfWidth(input: String): String {
        val fullWidthNumerals = arrayOf('０', '１', '２', '３', '４', '５', '６', '７', '８', '９')
        val halfWidthNumerals = arrayOf('0', '1', '2', '3', '4', '5', '6', '7', '8', '9')

        var output = input
        for (i in fullWidthNumerals.indices) {
            output = output.replace(fullWidthNumerals[i], halfWidthNumerals[i])
        }
        return output
    }
}