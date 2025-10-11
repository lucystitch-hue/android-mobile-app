/*
* Date: March 7, 2024
* Description: Remove Encryption
* */
package com.imt.test.ui.profile.change_infomation_user

import android.annotation.SuppressLint
import android.content.Context
import android.content.res.ColorStateList
import android.graphics.Color
import android.os.Bundle
import android.text.Editable
import android.text.Spannable
import android.text.SpannableString
import android.text.TextWatcher
import android.text.style.ForegroundColorSpan
import android.util.Log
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
import androidx.core.content.res.ResourcesCompat.getColor
import androidx.core.view.isVisible
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import com.google.gson.Gson
import com.imt.test.R
import com.imt.test.common.Constants
import com.imt.test.common.ui.BaseFragment
import com.imt.test.common.util.SharedPrefUtils
import com.imt.test.common.util.blockUi
import com.imt.test.common.util.genderList
import com.imt.test.common.util.jobList
import com.imt.test.common.util.removeStyling
import com.imt.test.common.util.setAllEnabled
import com.imt.test.data.network.common.Status
import com.imt.test.databinding.FragmentInputChangeInformationUserBinding
import com.imt.test.ui.models.UserInfoDataUiModel
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.YearMonth
import java.util.Calendar

@AndroidEntryPoint
class InputChangeInformationUserFragment :
    BaseFragment<InputChangeInformationUserViewModel, FragmentInputChangeInformationUserBinding>() {
    override val mViewModel: InputChangeInformationUserViewModel by viewModels()
    var validForm = false
    private var userInfo: UserInfoDataUiModel? = null
    private var count = 0
    private val args: InputChangeInformationUserFragmentArgs by navArgs()
    private val TAG = "InputChangeInformationUserFragment"

    private lateinit var yearArray: ArrayList<String>
    private lateinit var monthArray: ArrayList<String>
    private lateinit var dateArray: ArrayList<String>
    private var isSuccess = false


    override fun createViewBinding(inflater: LayoutInflater): FragmentInputChangeInformationUserBinding {
        return FragmentInputChangeInformationUserBinding.inflate(inflater)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setUpDateOfBirthDropdown()
        implementSpinner()
        mViewBinding.edPostCodeInformationMember.removeStyling()

        mViewBinding.btnNextInformationMember.setOnClickListener {
            mViewBinding.root.setAllEnabled(false)
            requireActivity().blockUi(true)
            isLoading = true
            count = 0
            val job = lifecycleScope.launch {
                delay(100)
                count += 100
            }

            if (mViewBinding.edPostCodeInformationMember.text.toString() == Constants.OVERSEA_ZIPCODE) {
                updateInfo(count)
            } else mViewModel.checkPostalCode(mViewBinding.edPostCodeInformationMember.text.toString())
                .observe(viewLifecycleOwner) {
                    when (it.status) {
                        Status.LOADING -> {
                            mViewBinding.progressIndicatorUpdateUserInfo.isVisible = true
                        }

                        Status.SUCCESS -> {
                            job.cancel()
                            it.data?.let { response ->
                                if (response.status == 200 && response.results != null) {
                                    updateInfo(count)
                                } else {
                                    isLoading = false
                                    mViewBinding.root.setAllEnabled(true)
                                    requireActivity().blockUi(false)
                                    mViewBinding.progressIndicatorUpdateUserInfo.isVisible = false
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
                            isLoading = false
                            mViewBinding.root.setAllEnabled(true)
                            requireActivity().blockUi(false)
                            job.cancel()
                            mViewBinding.progressIndicatorUpdateUserInfo.isVisible = false
                            Toast.makeText(
                                requireContext(),
                                it.message,
                                Toast.LENGTH_SHORT
                            )
                                .show()
                        }
                    }
                }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        requireActivity().blockUi(false)
    }

    private fun implementSpinner() {
//        val nameKanji = getString(R.string.name_kanji) + " *"
//        val nameFurigana = getString(R.string.name_furigana) + " *"
        val postCodeInformationMember = getString(R.string.post_code_information_member) + " *"
        val gender = getString(R.string.gender) + " *"
        val profession = getString(R.string.profession) + " *"
        val horseInformationMember = getString(R.string.horse_racing_start_year_information_member) + " *"
//        val spannableNameKanji = SpannableString(nameKanji)
//        val spannableNameFurigana = SpannableString(nameFurigana)
        val spannablePostCode = SpannableString(postCodeInformationMember)
        val spannableGender = SpannableString(gender)
        val spannableProfession = SpannableString(profession)
        val spannableHorse = SpannableString(horseInformationMember)

        handleEditTextChanges(
            editText = mViewBinding.edPostCodeInformationMember,
            textView = mViewBinding.tvPostCodeInformationMember,
            defaultText = getString(R.string.post_code_information_member),
            newText = postCodeInformationMember,
            spannable = spannablePostCode,
            isNameFurigana = false,
            isNameLastName = false
        )

        //implement spinner
        val lisGender = arrayOf("Option", "Male", "Female", "Do not select")
        handleTvColorSpinner(
            lisGender,
            mViewBinding.spnGenderInformationMember,
            spannableGender,
            mViewBinding.tvGenderInformationMember, getString(R.string.gender), gender, false
        )
        handleTvColorSpinner(
            jobList.toTypedArray(),
            mViewBinding.spnProfessionInformationMember,
            spannableProfession,
            mViewBinding.tvProfessionInformationMember,
            getString(R.string.profession),
            profession,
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
            spannableHorse,
            mViewBinding.tvHorseInformationMember,
            getString(R.string.horse_racing_start_year_information_member),
            horseInformationMember,
            false
        )
        userInfo = args.userInfo
        userInfo?.let {
            it.sex?.let { sex ->
                try {
                    mViewBinding.spnGenderInformationMember.setSelection(sex.toInt())
                } catch (_: Exception) {
                    mViewBinding.spnGenderInformationMember.setSelection(0)
                }
            }
            it.job?.let { job ->
                try {
                    mViewBinding.spnProfessionInformationMember.setSelection(job.toInt())
                } catch (_: Exception) {
                    mViewBinding.spnProfessionInformationMember.setSelection(0)
                }
            }
            it.birthday?.let { dob ->
                if (dob.length == 8) {
                    try {
                        mViewBinding.spnYear.setSelection(yearArray.indexOf(dob.substring(0, 4) + "Year"))
                    } catch (_: Exception) {
                        mViewBinding.spnYear.setSelection(0)
                    }

                    try {
                        mViewBinding.spnMonth.setSelection(
                            monthArray.indexOf(
                                dob.substring(4, 6).removePrefix("0") + " Month"
                            )
                        )
                    } catch (_: Exception) {
                        mViewBinding.spnMonth.setSelection(0)
                    }

                    try {
                        mViewBinding.spnDay.setSelection(
                            dateArray.indexOf(
                                dob.substring(6).removePrefix("0") + " Day"
                            )
                        )
                    } catch (_: Exception) {
                        mViewBinding.spnDay.setSelection(0)
                    }
                }
            }
            it.postCode?.let { zip -> mViewBinding.edPostCodeInformationMember.setText(zip) }
            it.racingStartYear?.let { year ->
                try {
                    mViewBinding.spnHorseInformationMember.setSelection(listHorseInformation.indexOf(year))
                } catch (_: Exception) {
                    mViewBinding.spnHorseInformationMember.setSelection(0)
                }
            }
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
                    setButtonEnable()
                    textView.text = spannable
                } else if (isNameLastName && !isNameFurigana) {
                    setButtonEnable()
                } else if (!isNameLastName && isNameFurigana) {
                    setButtonEnable()
                } else {
                    setButtonEnable()
                    textView.text = defaultText
                }
                setButtonEnable()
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
            setButtonEnable()
            textView.text = spannable
        } else {
            spannable.setSpan(
                resources.getColor(R.color.colorPrimary, null),
                0, defaultText.length,
                Spannable.SPAN_EXCLUSIVE_EXCLUSIVE
            )
            setButtonEnable()
            textView.text = defaultText
        }
    }

    @SuppressLint("ClickableViewAccessibility")
    private fun handleTvColorSpinner(
        listString: Array<String>,
        spinner: Spinner,
        spannable: SpannableString,
        textView: TextView,
        defaultText: String,
        newText: String,
        isDayOrBirth: Boolean
    ) {
        val adapterSpinner = object : ArrayAdapter<String>(mContext, R.layout.item_spinner_custom, listString) {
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
        adapterSpinner.setDropDownViewResource(R.layout.item_spinner_dropdown_custom)
        spinner.adapter = adapterSpinner
        if (isDayOrBirth && userInfo != null && count <= 2) {
            userInfo?.birthday?.let {
                if (it.length == 8)
                    mViewBinding.spnDay.setSelection(
                        listString.indexOf(
                            it.substring(6).removePrefix("0") + " Day"
                        )
                    )
            }
        }
        spinner.onItemSelectedListener =
            object : AdapterView.OnItemSelectedListener {
                override fun onItemSelected(
                    parent: AdapterView<*>?,
                    view: View?,
                    position: Int,
                    id: Long
                ) {
                    if (isDayOrBirth) {
                        if (position != 0 && mViewBinding.spnYear.selectedItemPosition != 0 &&
                            mViewBinding.spnMonth.selectedItemPosition != 0 &&
                            mViewBinding.spnDay.selectedItemPosition != 0
                        ) {
                            setButtonEnable()
                            textView.text = defaultText
                        } else {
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
                            setButtonEnable()
                            textView.text = spannable
                        }
                    } else {
                        if (position == 0) {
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
                            setButtonEnable()
                            textView.text = spannable
                        } else {
                            setButtonEnable()
                            textView.text = defaultText
                        }
                    }
                    setButtonEnable()
                }

                override fun onNothingSelected(parent: AdapterView<*>?) {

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
                    setButtonEnable()
                    textView.text = spannable
                }
            }
        spinner.setOnTouchListener { _, _ ->
            val imm = context?.getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
            imm.hideSoftInputFromWindow(view?.windowToken, 0)
            setButtonEnable()
            false
        }
    }

    @SuppressLint("ClickableViewAccessibility")
    private fun handleMonthSpinner(
        listString: Array<String>,
        spinner: Spinner,
        spannable: SpannableString,
        textView: TextView,
        defaultText: String,
        newText: String
    ) {
        val adapterSpinner = object : ArrayAdapter<String>(mContext, android.R.layout.simple_spinner_item, listString) {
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
        adapterSpinner.setDropDownViewResource(R.layout.spinner_item_align_left)
        spinner.adapter = adapterSpinner
        spinner.onItemSelectedListener =
            object : AdapterView.OnItemSelectedListener {
                override fun onItemSelected(
                    parent: AdapterView<*>?,
                    view: View?,
                    position: Int,
                    id: Long
                ) {
                    var lstDays = arrayOf("** Day")
                    val dayOrBirth = getString(R.string.day_or_birth) + " *"
                    val spannableDayOrBirth = SpannableString(dayOrBirth)
                    if (position == 2) {
                        if (mViewBinding.spnYear.selectedItemPosition == 0
                            || mViewBinding.spnYear.selectedItemPosition == 1
                            || mViewBinding.spnYear.selectedItem.toString().dropLast(4).toInt().rem(4) == 0
                        ) {
                            for (i in 1 until 30) {
                                lstDays += i.toString() + " Day"
                            }
                        } else {
                            for (i in 1 until 29) {
                                lstDays += i.toString() + " Day"
                            }
                        }
                    } else if (position == 4
                        || position == 6
                        || position == 9
                        || position == 11
                    ) {
                        for (i in 1 until 31) {
                            lstDays += i.toString() + " Day"
                        }
                    } else {
                        for (i in 1 until 32) {
                            lstDays += i.toString() + " Day"
                        }

                    }
                    count++
                    handleTvColorSpinner(
                        lstDays,
                        mViewBinding.spnDay,
                        spannableDayOrBirth,
                        mViewBinding.tvDayOrBirth,
                        getString(R.string.day_or_birth),
                        dayOrBirth,
                        true
                    )
                }

                override fun onNothingSelected(parent: AdapterView<*>?) {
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
                }
            }
        spinner.setOnTouchListener { _, _ ->
            val imm = context?.getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
            imm.hideSoftInputFromWindow(view?.windowToken, 0)
            false
        }
    }


    @SuppressLint("ClickableViewAccessibility")
    private fun handleYearSpinner(
        listString: Array<String>,
        spinner: Spinner,
        spannable: SpannableString,
        textView: TextView,
        defaultText: String,
        newText: String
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
        adapterSpinner.setDropDownViewResource(R.layout.spinner_item_align_left)
        spinner.adapter = adapterSpinner
        spinner.onItemSelectedListener =
            object : AdapterView.OnItemSelectedListener {
                override fun onItemSelected(
                    parent: AdapterView<*>?,
                    view: View?,
                    position: Int,
                    id: Long
                ) {
                    var lstDays = arrayOf("** Day")
                    val dayOrBirth = getString(R.string.day_or_birth) + " *"
                    val spannableDayOrBirth = SpannableString(dayOrBirth)
                    val month = mViewBinding.spnMonth.selectedItemPosition
                    if (month == 2) {
                        if (position.rem(4) == 0) {
                            for (i in 1 until 30) {
                                lstDays += i.toString() + " Day"
                            }
                        } else {
                            for (i in 1 until 29) {
                                lstDays += i.toString() + " Day"
                            }
                        }
                    } else if (month == 4
                        || month == 6
                        || month == 9
                        || month == 11
                    ) {
                        for (i in 1 until 31) {
                            lstDays += i.toString() + " Day"
                        }
                    } else {
                        for (i in 1 until 32) {
                            lstDays += i.toString() + " Day"
                        }

                    }
                    count++
                    handleTvColorSpinner(
                        lstDays,
                        mViewBinding.spnDay,
                        spannableDayOrBirth,
                        mViewBinding.tvDayOrBirth,
                        getString(R.string.day_or_birth),
                        dayOrBirth,
                        true
                    )
                }

                override fun onNothingSelected(parent: AdapterView<*>?) {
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
                }
            }
        spinner.setOnTouchListener { _, _ ->
            val imm = context?.getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
            imm.hideSoftInputFromWindow(view?.windowToken, 0)
            false
        }
    }

    private fun setUpDateOfBirthDropdown() {
        val dayOrBirth = getString(R.string.day_or_birth) + " *"
        val spannableDayOrBirth = SpannableString(dayOrBirth)

        val currentYear = LocalDate.now().year
        yearArray = arrayListOf("****Year")
        for (i in 1900..currentYear) {
            yearArray += i.toString() + "Year"
        }
        monthArray = arrayListOf(
            "** Month", "1 Month", "2 Month", "3 Month", "4 Month", "5 Month",
            "6 Month", "7 Month", "8 Month", "9 Month", "10 Month", "11 Month", "12 Month"
        )
        dateArray = arrayListOf("** Day")
        for (i in 1..31) {
            dateArray += i.toString() + " Day"
        }
        populateSpinner(yearArray, mViewBinding.spnYear, spannableDayOrBirth)
        populateSpinner(monthArray, mViewBinding.spnMonth, spannableDayOrBirth)
        populateSpinner(dateArray, mViewBinding.spnDay, spannableDayOrBirth)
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
//                        textView.setTextColor(Color.BLACK)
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
        arrayAdapter.setDropDownViewResource(R.layout.item_spinner_dropdown_custom)
        spinner.adapter = arrayAdapter
        spinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                try {
                    // not ** Month & not ****Year && not ~1953Year
                    if (mViewBinding.spnMonth.selectedItemPosition != 0
                        && mViewBinding.spnYear.selectedItemPosition != 0
                    ) {
                        val selectedYear = mViewBinding.spnYear.selectedItem.toString().dropLast(4).toInt()
                        val selectedMonth = mViewBinding.spnMonth.selectedItem.toString().dropLast(6).toInt()
                        val daysInMonth = YearMonth.of(selectedYear, selectedMonth).lengthOfMonth()
                        val newDateArray = arrayListOf("** Day")
                        for (i in 1..daysInMonth) {
                            newDateArray += i.toString() + " Day"
                        }
                        dateArray.clear()
                        dateArray.addAll(newDateArray)
                    }

                    // Red dot for on missing input field
                    val defaultText = getString(R.string.day_or_birth)
                    val newText = getString(R.string.day_or_birth) + " *"
                    if (position != 0 && mViewBinding.spnYear.selectedItemPosition != 0 &&
                        mViewBinding.spnMonth.selectedItemPosition != 0 &&
                        mViewBinding.spnDay.selectedItemPosition != 0
                    ) {
                        setButtonEnable()
                        mViewBinding.tvDayOrBirth.text = defaultText
                    } else {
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
                        setButtonEnable()
                        mViewBinding.tvDayOrBirth.text = spannable
                    }
                } catch (ex: Exception) {
                    mViewBinding.spnDay.setSelection(dateArray.size - 1)
                    // Red dot for on missing input field
                    val defaultText = getString(R.string.day_or_birth)
                    val newText = getString(R.string.day_or_birth) + " *"
                    if (position != 0 && mViewBinding.spnYear.selectedItemPosition != 0 &&
                        mViewBinding.spnMonth.selectedItemPosition != 0 &&
                        mViewBinding.spnDay.selectedItemPosition != 0
                    ) {
                        setButtonEnable()
                        mViewBinding.tvDayOrBirth.text = defaultText
                    } else {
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
                        setButtonEnable()
                        mViewBinding.tvDayOrBirth.text = spannable
                    }
                }
            }

            override fun onNothingSelected(parent: AdapterView<*>?) {
            }
        }
    }


    private fun setButtonEnable() {
        if (mViewBinding.spnYear.selectedItemPosition == 0
            || mViewBinding.spnMonth.selectedItemPosition == 0
            || mViewBinding.spnDay.selectedItemPosition == 0
            || mViewBinding.spnGenderInformationMember.selectedItemPosition == 0
            || mViewBinding.edPostCodeInformationMember.text?.isEmpty() == true
            || mViewBinding.spnProfessionInformationMember.selectedItemPosition == 0
            || mViewBinding.spnHorseInformationMember.selectedItemPosition == 0
            || userInfo?.birthday == "${
                mViewBinding.spnYear.selectedItem.toString().dropLast(4)
            }${
                mViewBinding.spnMonth.selectedItem.toString().dropLast(6).padStart(2, '0')
            }${
                mViewBinding.spnDay.selectedItem.toString().dropLast(4).padStart(2, '0')
            }"
            && userInfo?.sex == genderList.indexOf(mViewBinding.spnGenderInformationMember.selectedItem.toString())
                .toString()
            && userInfo?.job == jobList.indexOf(mViewBinding.spnProfessionInformationMember.selectedItem.toString())
                .toString().padStart(2, '0')
            && userInfo?.postCode == mViewBinding.edPostCodeInformationMember.text.toString()
            && userInfo?.racingStartYear == mViewBinding.spnHorseInformationMember.selectedItem.toString()
        ) {
            mViewBinding.btnNextInformationMember.isEnabled = false
            mViewBinding.btnNextInformationMember.backgroundTintList =
                ColorStateList.valueOf(getColor(resources, R.color.button_disable, null))
        } else {
            mViewBinding.btnNextInformationMember.isEnabled = true
            mViewBinding.btnNextInformationMember.backgroundTintList =
                ColorStateList.valueOf(getColor(resources, R.color.button_enable, null))
        }
    }

    private fun updateInfo(miliSec: Int) {
        var countContinue = miliSec
        Log.i(TAG, "start at : $miliSec")

        val job = lifecycleScope.launch {
            delay(100L)
            countContinue += 100
        }
        val newUserInfo = userInfo?.copy(
            birthday = mViewBinding.spnYear.selectedItem.toString().dropLast(4)
                    + mViewBinding.spnMonth.selectedItem.toString().dropLast(6).padStart(2, '0')
                    + mViewBinding.spnDay.selectedItem.toString().dropLast(4).padStart(2, '0'),
            sex = genderList.indexOf(mViewBinding.spnGenderInformationMember.selectedItem.toString())
                .toString(),
            job = jobList.indexOf(mViewBinding.spnProfessionInformationMember.selectedItem.toString())
                .toString().padStart(2, '0'),
            racingStartYear = mViewBinding.spnHorseInformationMember.selectedItem.toString(),
            postCode = mViewBinding.edPostCodeInformationMember.text.toString()
        )
        if (newUserInfo != null) {
            mViewModel.updateUserInfo(newUserInfo).observe(viewLifecycleOwner) { resource ->
                when (resource.status) {
                    Status.LOADING -> {
                        mViewBinding.progressIndicatorUpdateUserInfo.isVisible = true
                    }

                    Status.SUCCESS -> {
                        job.cancel()
                        resource.data?.let { response ->
                            when (response.success) {
                                false -> {
                                    isLoading = false
                                    mViewBinding.progressIndicatorUpdateUserInfo.isVisible = false
                                    mViewBinding.root.setAllEnabled(true)
                                    requireActivity().blockUi(false)
                                    response.message?.let {
                                        Toast.makeText(
                                            requireContext(),
                                            response.message,
                                            Toast.LENGTH_SHORT
                                        ).show()
                                    }
                                }

                                true -> {
                                    lifecycleScope.launch {
                                        SharedPrefUtils.saveData(
                                            requireContext(),
                                            SharedPrefUtils.USER_INFO_LOGGED_IN,
                                            Gson().toJson(newUserInfo)
                                        )
                                        val remaining = 8000 - 1000 - countContinue
                                        Log.i(TAG, "remaining: $remaining")
                                        if (remaining > 0) delay(remaining.toLong())
                                        isSuccess = true
                                        mViewBinding.progressIndicatorUpdateUserInfo.isVisible = false
                                        isLoading = false
                                        findNavController().popBackStack(
                                            R.id.profileFragment,
                                            false
                                        )
                                    }
                                }

                            }
                        }
                    }

                    Status.ERROR -> {
                        isLoading = false
                        job.cancel()
                        mViewBinding.root.setAllEnabled(true)
                        mViewBinding.progressIndicatorUpdateUserInfo.isVisible = false
                        requireActivity().blockUi(false)
                        Toast.makeText(requireContext(), resource.message, Toast.LENGTH_SHORT)
                            .show()
                    }
                }
            }

        }
    }

    override fun onResume() {
        super.onResume()
        if (isSuccess) {
            viewLifecycleOwner.lifecycleScope.launch {
                mViewBinding.progressIndicatorUpdateUserInfo.isVisible = true
                delay(Constants.DELAY_RESUME)
                requireActivity().blockUi(false)
                findNavController().popBackStack(
                    R.id.profileFragment,
                    false
                )
            }
        }
    }
}