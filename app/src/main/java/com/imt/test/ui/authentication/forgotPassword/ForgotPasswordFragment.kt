package com.imt.test.ui.authentication.forgotPassword

import android.content.Context
import android.content.res.ColorStateList
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.View.GONE
import android.view.View.VISIBLE
import android.view.ViewGroup
import android.view.inputmethod.InputMethodManager
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.core.content.res.ResourcesCompat
import androidx.core.widget.doOnTextChanged
import androidx.hilt.navigation.fragment.hiltNavGraphViewModels
import androidx.navigation.fragment.findNavController
import com.imt.test.R
import com.imt.test.common.ui.BaseFragment
import com.imt.test.common.util.ActionType
import com.imt.test.common.util.Utils
import com.imt.test.common.util.blockUi
import com.imt.test.common.util.navigateSafely
import com.imt.test.common.util.setAllEnabled
import com.imt.test.data.network.common.Status
import com.imt.test.databinding.FragmentForgotPasswordBinding
import com.imt.test.ui.models.ChangePasswordParams
import com.imt.test.ui.profile.OncePerDayDialog
import dagger.hilt.android.AndroidEntryPoint
import java.time.LocalDate
import java.time.YearMonth

@AndroidEntryPoint
class ForgotPasswordFragment : BaseFragment<ForgotPasswordViewModel, FragmentForgotPasswordBinding>() {
    override val mViewModel: ForgotPasswordViewModel by hiltNavGraphViewModels(R.id.forgotPasswordFragment)
    override fun createViewBinding(inflater: LayoutInflater): FragmentForgotPasswordBinding {
        return FragmentForgotPasswordBinding.inflate(layoutInflater)
    }

    private lateinit var yearArray: ArrayList<String>
    private lateinit var monthArray: ArrayList<String>
    private lateinit var dateArray: ArrayList<String>

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        mViewBinding.btConfirm.setOnClickListener {
            requireActivity().currentFocus?.let {
                val inputManager =
                    requireActivity().getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
                inputManager.hideSoftInputFromWindow(view.windowToken, InputMethodManager.HIDE_NOT_ALWAYS)
            }
            if (mViewBinding.editTextTextEmailAddress.text.toString().isEmpty()) Toast.makeText(
                requireContext(),
                getString(R.string.empty_email),
                Toast.LENGTH_SHORT
            ).show()
            else {
                if (Utils.containsSpace(mViewBinding.editTextTextEmailAddress.text.toString())) Toast.makeText(
                    requireContext(),
                    getString(R.string.space_error),
                    Toast.LENGTH_SHORT
                ).show()
                else if (Utils.containsHalfWidthKatakana(mViewBinding.editTextTextEmailAddress.text.toString()))
                    Toast.makeText(requireContext(), getString(R.string.valid_email), Toast.LENGTH_SHORT)
                        .show()
                else if (!Utils.containsAscii(mViewBinding.editTextTextEmailAddress.text.toString()))
                    Toast.makeText(requireContext(), getString(R.string.double_byte_char_error), Toast.LENGTH_SHORT)
                        .show()
                else if (Utils.isValidEmail(mViewBinding.editTextTextEmailAddress.text.toString()))
                    navigateSendOtp()
                else {
                    Toast.makeText(mContext, getString(R.string.valid_email), Toast.LENGTH_SHORT).show()
                }
            }
        }
        setUpDateOfBirthDropdown()
        mViewBinding.editTextTextEmailAddress.doOnTextChanged { _, _, _, _ -> setBtnState() }
//        mViewBinding.editTextTextEmailAddress.filters += object : InputFilter.AllCaps() {
//            override fun filter(
//                source: CharSequence?,
//                start: Int,
//                end: Int,
//                dest: Spanned?,
//                dstart: Int,
//                dend: Int
//            ): CharSequence {
//                return source.toString().lowercase()
//            }
//        }
        mViewBinding.btContactus.setOnClickListener {
            Utils.goToInquiryExternal(mContext, 2)
        }
    }

    private fun navigateSendOtp() {
//        if (validateEmail() && validateBirthDay()) {
        requireActivity().blockUi(true)
        mViewBinding.root.setAllEnabled(false)
        val email = mViewBinding.editTextTextEmailAddress.text.toString()
        val birthday = "${
            mViewBinding.spinnerYear.selectedItem.toString().dropLast(1)
        }${
            mViewBinding.spinnerMonth.selectedItem.toString().dropLast(1).padStart(2, '0')
        }${mViewBinding.spinnerDate.selectedItem.toString().dropLast(1).padStart(2, '0')}"
        mViewModel.sendOtp(email, birthday).observe(viewLifecycleOwner) {
            when (it.status) {
                Status.LOADING -> {
                    mViewBinding.progressBar.visibility = VISIBLE
                }

                Status.SUCCESS -> {
                    it.data?.let { baseResponseUiModel ->
                        when (baseResponseUiModel.success) {
                            true -> {
//                                    Toast.makeText(requireContext(), it.data.message, Toast.LENGTH_SHORT).show()
                                mViewBinding.progressBar.visibility = GONE
                                mViewBinding.root.setAllEnabled(true)
                                requireActivity().blockUi(false)
                                val params = baseResponseUiModel.data?.let { it1 ->
                                    ChangePasswordParams(
                                        userId = it1.userId.toString(),
                                        requestId = it1.requestId.toString(),
                                        requestState = it1.requestState.toString(),
                                        email = email
                                    )
                                }
                                findNavController().navigateSafely(
                                    ForgotPasswordFragmentDirections.actionForgotPasswordFragmentToConfirmationCodeFragment(
                                        ActionType.RESET_PASSWORD, changePasswordParams = params, birthday = birthday
                                    )
                                )
                            }

                            false -> {
                                mViewBinding.progressBar.visibility = GONE
                                baseResponseUiModel.message?.let { errorMsg ->
                                    if (errorMsg == getString(R.string.once_per_day)) {
                                        OncePerDayDialog().show(
                                            childFragmentManager,
                                            null
                                        )
                                        mViewBinding.root.setAllEnabled(true)
                                    } else {
                                        Toast.makeText(
                                            requireContext(),
                                            errorMsg,
                                            Toast.LENGTH_SHORT
                                        ).show()
                                        mViewBinding.root.setAllEnabled(true)
                                        requireActivity().blockUi(false)
                                    }
                                } ?: run {
                                    mViewBinding.root.setAllEnabled(true)
                                    requireActivity().blockUi(false)
                                }
                            }
                        }
                    }
                }

                Status.ERROR -> {
                    mViewBinding.root.setAllEnabled(true)
                    requireActivity().blockUi(false)
                    mViewBinding.progressBar.visibility = GONE
                    Toast.makeText(requireContext(), it.message, Toast.LENGTH_SHORT).show()
                }
            }
        }
//        } else if (validateEmail() && !validateBirthDay()) {
//            Toast.makeText(requireContext(), getString(R.string.invalid_email_address), Toast.LENGTH_SHORT).show()
//        } else if (!validateEmail() && validateBirthDay()) {
//            Toast.makeText(requireContext(), getString(R.string.invalid_birthday), Toast.LENGTH_SHORT).show()
//        } else {
//            Toast.makeText(requireContext(), getString(R.string.please_input_email), Toast.LENGTH_SHORT).show()
//        }
    }

    private fun validateEmail(): Boolean {
        val email = mViewBinding.editTextTextEmailAddress.text
        return !(email.isNullOrEmpty() || !Utils.isValidEmail(email.toString()))
    }

    private fun validateBirthDay(): Boolean {
        val year = mViewBinding.spinnerYear.selectedItemPosition
        val month = mViewBinding.spinnerMonth.selectedItemPosition
        val date = mViewBinding.spinnerDate.selectedItemPosition
        return year > 0 && month > 0 && date > 0
    }

    private fun setUpDateOfBirthDropdown() {
        val currentYear = LocalDate.now().year
        yearArray = arrayListOf("**** year")
        for (i in 1900..currentYear) {
            yearArray += i.toString() + " year"
        }
        monthArray = arrayListOf(
            "** month", "Jan", "Feb", "Mar", "Apr", "May",
            "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"
        )
        dateArray = arrayListOf("** day")
        for (i in 1..31) {
            dateArray += i.toString() + " day"
        }
        populateSpinner(yearArray, mViewBinding.spinnerYear)
        populateSpinner(monthArray, mViewBinding.spinnerMonth)
        populateSpinner(dateArray, mViewBinding.spinnerDate)
    }

    private fun populateSpinner(valueList: ArrayList<String>, spinner: Spinner) {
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
                        textView.setTextColor(resources.getColor(R.color.text_primary_color, null))
                    }
                    view.setPadding(
                        resources.getDimension(R.dimen.padding_spinner).toInt(),
                        view.paddingTop,
                        view.paddingRight,
                        view.paddingBottom
                    )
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
                    // not **month & not ****year && not ~1953year
                    if (mViewBinding.spinnerMonth.selectedItemPosition != 0
                        && mViewBinding.spinnerYear.selectedItemPosition != 0
                    ) {
                        val selectedYear = mViewBinding.spinnerYear.selectedItem.toString().dropLast(1).toInt()
                        val selectedMonth = mViewBinding.spinnerMonth.selectedItem.toString().dropLast(1).toInt()
                        val daysInMonth = YearMonth.of(selectedYear, selectedMonth).lengthOfMonth()
                        val newDateArray = arrayListOf("** day")
                        for (i in 1..daysInMonth) {
                            newDateArray += i.toString() + " day"
                        }
                        dateArray.clear()
                        dateArray.addAll(newDateArray)
                        mViewBinding.spinnerDate.selectedItem.toString()
                    }
                } catch (ex: Exception) {
                    mViewBinding.spinnerDate.setSelection(dateArray.size - 1)
                }
                setBtnState()
            }

            override fun onNothingSelected(parent: AdapterView<*>?) {
            }
        }
    }

    private fun setBtnState() {
        if (mViewBinding.spinnerYear.selectedItemPosition != 0
            && mViewBinding.spinnerMonth.selectedItemPosition != 0 && mViewBinding.spinnerDate.selectedItemPosition != 0
        ) {
            mViewBinding.btConfirm.apply {
                isEnabled = true
                backgroundTintList =
                    ColorStateList.valueOf(ResourcesCompat.getColor(resources, R.color.button_enable, null))
            }

        } else {
            mViewBinding.btConfirm.apply {
                isEnabled = false
                backgroundTintList =
                    ColorStateList.valueOf(ResourcesCompat.getColor(resources, R.color.button_disable, null))
            }
        }
    }

    override fun onDestroyView() {
        requireActivity().blockUi(false)
        super.onDestroyView()
    }
}