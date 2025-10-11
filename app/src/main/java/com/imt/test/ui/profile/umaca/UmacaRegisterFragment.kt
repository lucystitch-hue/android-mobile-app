package com.imt.test.ui.profile.umaca

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.text.method.PasswordTransformationMethod
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.WindowManager
import android.widget.Toast
import androidx.hilt.navigation.fragment.hiltNavGraphViewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import com.imt.test.R
import com.imt.test.common.Constants
import com.imt.test.common.ui.BaseFragment
import com.imt.test.common.util.UmacaAction
import com.imt.test.common.util.Utils
import com.imt.test.common.util.removeStyling
import com.imt.test.common.util.setAllEnabled
import com.imt.test.data.network.common.Status
import com.imt.test.databinding.FragmentUmacaRegisterBinding
import com.imt.test.ui.models.UmacaUiModel
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.Year
import java.time.format.DateTimeFormatter
import java.time.format.ResolverStyle


@AndroidEntryPoint
class UmacaRegisterFragment : BaseFragment<UmacaRegisterViewModel, FragmentUmacaRegisterBinding>() {
    private val TAG = "UmacaRegisterFragment"
    private val args by navArgs<UmacaRegisterFragmentArgs>()
    private var registerSuccess = false
    private var updateSuccess = false
    private var deleteSucess = false
    override val mViewModel: UmacaRegisterViewModel by hiltNavGraphViewModels(R.id.umacaRegisterFragment)

    override fun createViewBinding(inflater: LayoutInflater): FragmentUmacaRegisterBinding {
        return FragmentUmacaRegisterBinding.inflate(inflater)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        mViewBinding.etPinUmaca.setTransformationMethod(PasswordTransformationMethod.getInstance())
        mViewBinding.etAccountUmaca.removeStyling()
        mViewBinding.etPinUmaca.removeStyling()
        mViewBinding.etBirthdayUmaca.removeStyling()

        when (args.umacaAction) {
            UmacaAction.REGISTER -> {
                mViewBinding.tvTitleUmaca.text = getString(R.string.title_umaca_register)
                mViewBinding.btDeleteUmaca.visibility = View.INVISIBLE
                mViewBinding.btRegisterUmaca.text = getString(R.string.register)
                mViewBinding.textView76.visibility = View.VISIBLE
                mViewBinding.textView81.visibility = View.VISIBLE
                mViewBinding.textView76.setOnClickListener {
                    startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(Constants.UMACA_URL)))
                }
                mViewBinding.textView81.setOnClickListener {
                    startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(Constants.UMACA_URL)))
                }
            }

            UmacaAction.UPDATE -> {
                mViewBinding.tvTitleUmaca.text = getString(R.string.title_umaca_update)
                mViewBinding.btRegisterUmaca.text = getString(R.string.change)
                mViewBinding.btDeleteUmaca.visibility = View.VISIBLE
                mViewBinding.textView76.visibility = View.INVISIBLE
                mViewBinding.textView81.visibility = View.INVISIBLE
                args.umacaModel?.let {
                    mViewBinding.etAccountUmaca.setText(it.accountNo)
                    mViewBinding.etBirthdayUmaca.setText(it.birthday)
                    mViewBinding.etPinUmaca.setText(it.pin)
                    mViewBinding.btDeleteUmaca.setOnClickListener {
                        deleteUmaca()
                    }
                }
            }
        }

        mViewBinding.btRegisterUmaca.setOnClickListener {
            proceed()
        }

    }

    private fun proceed() {
        // validate input fields here
        mViewBinding.tvErrorUmaca.visibility = View.GONE

        if (mViewBinding.etAccountUmaca.text.toString().isEmpty() || mViewBinding.etBirthdayUmaca.text.toString()
                .isEmpty() || mViewBinding.etPinUmaca.text.toString().isEmpty()
        ) {
            mViewBinding.tvErrorUmaca.text = getString(R.string.text_error_blank_input)
            mViewBinding.tvErrorUmaca.visibility = View.VISIBLE
        } else if ((mViewBinding.etAccountUmaca.text.toString().length != 12 || mViewBinding.etBirthdayUmaca.text.toString().length != 8 || mViewBinding.etPinUmaca.text.toString().length != 4) || !validateDoB()) {
            mViewBinding.tvErrorUmaca.text = getString(R.string.text_error_invalid_input)
            mViewBinding.tvErrorUmaca.visibility = View.VISIBLE
        } else {

            when (args.umacaAction) {
                UmacaAction.UPDATE -> {
                    viewLifecycleOwner.lifecycleScope.launch {
                        mViewBinding.progressIndicatorRegisterUmaca.visibility = View.VISIBLE
                        mViewBinding.root.setAllEnabled(false)
                        isLoading = true
                        requireActivity().window.setFlags(
                            WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE,
                            WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE
                        )
                        delay(8000L)
                        updateSuccess = true
                        mViewBinding.progressIndicatorRegisterUmaca.visibility = View.GONE
                        mViewBinding.root.setAllEnabled(true)
                        isLoading = false
                        requireActivity().window.clearFlags(WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE)
                        saveUmacaInfo()
//                        findNavController().navigate(R.id.action_umacaRegisterFragment_to_umacaInfoFragment)
                        findNavController().popBackStack()
                    }
                }

                UmacaAction.REGISTER -> {
                    mViewModel.updateUmacaFlag(1).observe(viewLifecycleOwner) {
                        when (it.status) {
                            Status.LOADING -> {
                                mViewBinding.progressIndicatorRegisterUmaca.visibility = View.VISIBLE
                                mViewBinding.root.setAllEnabled(false)
                                isLoading = true
                                requireActivity().window.setFlags(
                                    WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE,
                                    WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE
                                )
                            }

                            Status.ERROR -> {
                                mViewBinding.progressIndicatorRegisterUmaca.visibility = View.GONE
                                mViewBinding.root.setAllEnabled(true)
                                isLoading = false
                                requireActivity().window.clearFlags(WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE)
                                Toast.makeText(mContext, it.message, Toast.LENGTH_SHORT).show()
                            }

                            Status.SUCCESS -> {
                                it.data?.let { response ->
                                    when (response.success) {
                                        false -> {
                                            mViewBinding.progressIndicatorRegisterUmaca.visibility = View.GONE
                                            mViewBinding.root.setAllEnabled(true)
                                            isLoading = false
                                            requireActivity().window.clearFlags(WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE)
                                            response.message?.let { msg ->
                                                Toast.makeText(mContext, msg, Toast.LENGTH_SHORT).show()
                                            }
                                        }

                                        true -> {
                                            saveUmacaInfo()
                                            viewLifecycleOwner.lifecycleScope.launch {
                                                delay(8000L)
                                                registerSuccess = true
                                                mViewBinding.progressIndicatorRegisterUmaca.visibility = View.GONE
                                                mViewBinding.root.setAllEnabled(true)
                                                isLoading = false
                                                requireActivity().window.clearFlags(WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE)
                                                findNavController().navigate(R.id.action_umacaRegisterFragment_to_umacaInfoFragment)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

        }
    }

    // For now, assume ONE account can only have ONE UMACA, might change later when more info arrives
    private fun saveUmacaInfo() {
//        val userId = Utils.getUserId(requireContext())
        when (args.umacaAction) {
            UmacaAction.REGISTER -> {
                mViewModel.saveUmaca(
                    Utils.getUserId(mContext),
                    UmacaUiModel(
                        accountNo = mViewBinding.etAccountUmaca.text.toString(),
                        birthday = mViewBinding.etBirthdayUmaca.text.toString(),
                        pin = mViewBinding.etPinUmaca.text.toString(),
                        isSelected = true
                    )
                )
            }

            UmacaAction.UPDATE -> {
                args.umacaModel?.let {
                    mViewModel.saveUmaca(
                        Utils.getUserId(mContext),
                        UmacaUiModel(
                            accountNo = mViewBinding.etAccountUmaca.text.toString(),
                            birthday = mViewBinding.etBirthdayUmaca.text.toString(),
                            pin = mViewBinding.etPinUmaca.text.toString(),
                            isSelected = it.isSelected
                        )
                    )
                }
            }
        }
    }

    // For now, assume ONE account can only have ONE UMACA, might change later when more info arrives
    private fun deleteUmaca() {
        mViewModel.updateUmacaFlag(0).observe(viewLifecycleOwner) {
            when (it.status) {
                Status.LOADING -> {
                    mViewBinding.progressIndicatorRegisterUmaca.visibility = View.VISIBLE
                    mViewBinding.root.setAllEnabled(false)
                    isLoading = true
                    requireActivity().window.setFlags(
                        WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE,
                        WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE
                    )
                }

                Status.ERROR -> {
                    mViewBinding.progressIndicatorRegisterUmaca.visibility = View.GONE
                    mViewBinding.root.setAllEnabled(true)
                    requireActivity().window.clearFlags(WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE)
                    Toast.makeText(mContext, it.message, Toast.LENGTH_SHORT).show()
                }

                Status.SUCCESS -> {
                    it.data?.let { response ->
                        when (response.success) {
                            false -> {
                                mViewBinding.progressIndicatorRegisterUmaca.visibility = View.GONE
                                mViewBinding.root.setAllEnabled(true)
                                isLoading = false
                                requireActivity().window.clearFlags(WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE)
                                response.message?.let { msg ->
                                    Toast.makeText(mContext, msg, Toast.LENGTH_SHORT).show()
                                }
                            }

                            true -> {
                                mViewModel.deleteUmaca(Utils.getUserId(mContext))
                                viewLifecycleOwner.lifecycleScope.launch {
                                    delay(8000L)
                                    deleteSucess = true
                                    mViewBinding.progressIndicatorRegisterUmaca.visibility = View.GONE
                                    mViewBinding.root.setAllEnabled(true)
                                    isLoading = false
                                    requireActivity().window.clearFlags(WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE)
                                    try {
                                        findNavController().apply {
                                            getBackStackEntry(R.id.profileFragment)
                                            popBackStack(R.id.profileFragment, false)
                                        }
                                    } catch (ex: Exception) {
                                        Log.i(TAG, ex.stackTraceToString())
                                        findNavController().popBackStack(R.id.homeFragment, false)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    private fun validateDoB(): Boolean {
        return try {
            val tempDate = LocalDate.parse(
                mViewBinding.etBirthdayUmaca.text.toString(),
                DateTimeFormatter.ofPattern("uuuuMMdd").withResolverStyle(ResolverStyle.STRICT)
            )
            tempDate.year in 1900..Year.now().value
        } catch (ex: Exception) {
            Log.d(TAG, ex.stackTraceToString())
            false
        }
    }

    override fun onResume() {
        super.onResume()
        when (args.umacaAction) {
            UmacaAction.REGISTER -> {
                if (registerSuccess) {
                    viewLifecycleOwner.lifecycleScope.launch {
                        mViewBinding.progressIndicatorRegisterUmaca.visibility = View.VISIBLE
                        mViewBinding.root.setAllEnabled(false)
                        delay(500L)
                        findNavController().navigate(UmacaRegisterFragmentDirections.actionUmacaRegisterFragmentToUmacaInfoFragment())
                    }
                }
            }

            UmacaAction.UPDATE -> {
                if (updateSuccess) {
                    viewLifecycleOwner.lifecycleScope.launch {
                        mViewBinding.progressIndicatorRegisterUmaca.visibility = View.VISIBLE
                        mViewBinding.root.setAllEnabled(false)
                        delay(500L)
                        findNavController().popBackStack()
                    }
                } else if (deleteSucess) {
                    viewLifecycleOwner.lifecycleScope.launch {
                        mViewBinding.progressIndicatorRegisterUmaca.visibility = View.VISIBLE
                        mViewBinding.root.setAllEnabled(false)
                        delay(500L)
                        try {
                            findNavController().apply {
                                getBackStackEntry(R.id.profileFragment)
                                popBackStack(R.id.profileFragment, false)
                            }
                        } catch (ex: Exception) {
                            Log.i(TAG, ex.stackTraceToString())
                            findNavController().popBackStack(R.id.homeFragment, false)
                        }
                    }
                }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        requireActivity().window.clearFlags(WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE)
    }
}