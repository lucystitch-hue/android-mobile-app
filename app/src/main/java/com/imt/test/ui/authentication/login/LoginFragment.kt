package com.imt.test.ui.authentication.login

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.text.InputFilter
import android.text.Spanned
import android.text.method.PasswordTransformationMethod
import android.text.method.SingleLineTransformationMethod
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.View.GONE
import android.view.WindowManager
import android.view.inputmethod.InputMethodManager
import android.widget.Toast
import androidx.annotation.RequiresApi
import androidx.appcompat.app.AppCompatActivity
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricManager.Authenticators.BIOMETRIC_WEAK
import androidx.biometric.BiometricPrompt
import androidx.constraintlayout.motion.widget.MotionLayout
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.core.content.res.ResourcesCompat
import androidx.core.view.isVisible
import androidx.fragment.app.activityViewModels
import androidx.hilt.navigation.fragment.hiltNavGraphViewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.google.gson.Gson
import com.imt.test.BuildConfig
import com.imt.test.R
import com.imt.test.common.Constants
import com.imt.test.common.ui.BaseFragment
import com.imt.test.common.ui.BiometricPromptUtils
import com.imt.test.common.util.EncryptedSharedPrefUtil
import com.imt.test.common.util.SharedPrefUtils
import com.imt.test.common.util.Utils
import com.imt.test.common.util.firstLogin
import com.imt.test.common.util.navigateSafely
import com.imt.test.common.util.setAllEnabled
import com.imt.test.data.network.common.Status
import com.imt.test.databinding.FragmentLoginBinding
import com.imt.test.ui.MainActivity
import com.imt.test.ui.authentication.AuthActivity
import com.imt.test.ui.authentication.AuthActivityViewModel
import com.imt.test.ui.models.LoginInfo
import com.imt.test.ui.version_upgrade.ComparableVersion
import com.imt.test.ui.version_upgrade.VersionUpgradeDialogFragment
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.ZoneId


@AndroidEntryPoint
class LoginFragment : BaseFragment<LoginViewModel, FragmentLoginBinding>() {
    private val TAG = "LoginFragment"
    override val mViewModel: LoginViewModel by hiltNavGraphViewModels(R.id.loginFragment)
    private lateinit var sharedPreferences: SharedPreferences
    private lateinit var biometricPrompt: BiometricPrompt
    private var refuseLogin = false
    private val authViewNodel: AuthActivityViewModel by activityViewModels()

    //    private var cryptographyManager = CryptographyManager()
    private var animationDone = false
//    private val ciphertextWrapper
//        get() = cryptographyManager.getCiphertextWrapperFromSharedPrefs(
//            requireContext(), SHARED_PREFS_FILENAME, Context.MODE_PRIVATE, CIPHERTEXT_WRAPPER
//        )

    override fun createViewBinding(inflater: LayoutInflater): FragmentLoginBinding {
        return FragmentLoginBinding.inflate(layoutInflater)
    }

    @RequiresApi(Build.VERSION_CODES.TIRAMISU)
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        checkKeepLogin()
//        checkPermissionNotification()

        mViewBinding.tvLoginVersion.text = getString(R.string.current_version_is) + " " + BuildConfig.VERSION_NAME
        mViewBinding.mlLogin.progress = mViewModel.progress
        mViewBinding.clLogin.alpha = mViewModel.progress
        mViewBinding.tvLoginVersion.alpha = mViewModel.progress

        mViewBinding.ivPasswordVisibility.setOnClickListener {
            if (mViewBinding.etPassword.transformationMethod is PasswordTransformationMethod) {
                mViewBinding.ivPasswordVisibility.setImageDrawable(
                    ResourcesCompat.getDrawable(resources, R.drawable.ic_password_invisible, null)
                )
                mViewBinding.etPassword.transformationMethod = SingleLineTransformationMethod()
            } else {
                mViewBinding.etPassword.transformationMethod = PasswordTransformationMethod()
                mViewBinding.ivPasswordVisibility.setImageDrawable(
                    ResourcesCompat.getDrawable(resources, R.drawable.ic_password_visible, null)
                )
            }
            mViewBinding.etPassword.setSelection(mViewBinding.etPassword.text?.length ?: 0)
        }

        mViewBinding.btLogin.setOnClickListener {
            disableButton(true)
            requireActivity().currentFocus?.let {
                val inputManager =
                    requireActivity().getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
                inputManager.hideSoftInputFromWindow(view.windowToken, InputMethodManager.HIDE_NOT_ALWAYS)
            }
            if (validate(
                    email = mViewBinding.etEmail.text.toString(), password = mViewBinding.etPassword.text.toString()
                )
            ) checkVersion(false, "", "")
            else disableButton(false)
        }
        mViewBinding.btRegister.setOnClickListener {
            findNavController().navigateSafely(LoginFragmentDirections.actionLoginFragmentToRegisterFragment())
        }
        mViewBinding.tvForgotPassword.setOnClickListener {
            findNavController().navigateSafely(LoginFragmentDirections.actionLoginFragmentToForgotPasswordFragment())
        }

        sharedPreferences = mContext.getSharedPreferences(
            getString(R.string.sharepref_user_info), AppCompatActivity.MODE_PRIVATE
        )

        if (!(BiometricManager.from(requireContext())
                .canAuthenticate(BIOMETRIC_WEAK) == BiometricManager.BIOMETRIC_SUCCESS && SharedPrefUtils.getBooleanData(
                requireContext(),
                SharedPrefUtils.BIOMETRIC_ACTIVATED
            ))
        ) {
            mViewBinding.clBiometricLogin.visibility = GONE
        }

        mViewBinding.clBiometricLogin.setOnClickListener {
            requireActivity().currentFocus?.let {
                val inputManager =
                    requireActivity().getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
                inputManager.hideSoftInputFromWindow(view.windowToken, InputMethodManager.HIDE_NOT_ALWAYS)
            }
            if (SharedPrefUtils.getBooleanData(
                    requireContext(), SharedPrefUtils.BIOMETRIC_ACTIVATED
                ) && BiometricManager.from(requireContext())
                    .canAuthenticate(BIOMETRIC_WEAK) == BiometricManager.BIOMETRIC_SUCCESS
            ) showBiometricPromptForDecryption()
            else Toast.makeText(
                requireContext(), getString(R.string.biometric_unavailable), Toast.LENGTH_SHORT
            ).show()
        }

        mViewBinding.etEmail.filters += object : InputFilter.AllCaps() {
            override fun filter(
                source: CharSequence?, start: Int, end: Int, dest: Spanned?, dstart: Int, dend: Int
            ): CharSequence {
                return source.toString()
            }
        }

        mViewBinding.tvPhoneChange.setOnClickListener {
            startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(Constants.PHONE_CHANGE_URL)))
        }
        mViewBinding.tvLoginInquiries.setOnClickListener {
            Utils.goToInquiryExternal(mContext, 2)
        }
    }

//    private fun checkBiometricType() {
//        if (requireActivity().packageManager.hasSystemFeature(PackageManager.FEATURE_FINGERPRINT)) {
//            mViewBinding.ivLoginBiometric.setImageResource(
//                R.drawable.ic_touch_id
//            )
//            mViewBinding.tvLoginBiometric.text = getString(R.string.biometric_touch)
//        } else if (requireActivity().packageManager.hasSystemFeature(PackageManager.FEATURE_FACE)) {
//            mViewBinding.ivLoginBiometric.setImageResource(
//                R.drawable.ic_face_id
//            )
//            mViewBinding.tvLoginBiometric.text = getString(R.string.biometric_face)
//
//        }
//    }

    @RequiresApi(Build.VERSION_CODES.TIRAMISU)
    private fun checkPermissionNotification() {
        val permissionState =
            ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.POST_NOTIFICATIONS)
        // If the permission is not granted, request it.
        if (permissionState == PackageManager.PERMISSION_DENIED) {
            ActivityCompat.requestPermissions(
                requireActivity(), arrayOf(Manifest.permission.POST_NOTIFICATIONS), 1
            )
        }
    }

    override fun onDestroyView() {
        requireActivity().window.clearFlags(WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE)
        mViewModel.progress = 1F
        super.onDestroyView()
    }

    private fun validate(email: String, password: String): Boolean {
        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            Toast.makeText(requireContext(), getString(R.string.valid_email_login), Toast.LENGTH_SHORT).show()
            return false
        } else if (password.isEmpty()) {
            Toast.makeText(requireContext(), getString(R.string.valid_password), Toast.LENGTH_SHORT).show()
            return false
        }
        return true
    }

    private fun setUpAnimation() {
        mViewBinding.mlLogin.post {
            mViewBinding.mlLogin.apply {
                setTransitionListener(object : MotionLayout.TransitionListener {
                    override fun onTransitionStarted(
                        motionLayout: MotionLayout?, startId: Int, endId: Int
                    ) {
                        mViewBinding.clLogin.setAllEnabled(false)
                    }

                    override fun onTransitionChange(
                        motionLayout: MotionLayout?, startId: Int, endId: Int, progress: Float
                    ) {
                    }

                    override fun onTransitionCompleted(
                        motionLayout: MotionLayout?, currentId: Int
                    ) {
                        mViewBinding.clLogin.animate().alpha(1F).setDuration(250L)
                        mViewBinding.tvLoginVersion.animate().alpha(1F).setDuration(250L)
                        viewLifecycleOwner.lifecycleScope.launch {
                            delay(250L)
                            mViewBinding.clLogin.setAllEnabled(true)
                        }

                        val loginInfo = try {
                            Gson().fromJson(
                                EncryptedSharedPrefUtil.getInfo(requireContext()), LoginInfo::class.java
                            )
                        } catch (_: Exception) {
                            null
                        }
                        loginInfo?.let {
                            if (!loginInfo.email.isNullOrEmpty() && !loginInfo.password.isNullOrEmpty() && SharedPrefUtils.getBooleanData(
                                    requireContext(), SharedPrefUtils.BIOMETRIC_ACTIVATED
                                )
                            ) {
                                if (!refuseLogin) {
                                    authViewNodel.isShowingDiaLog.observe(viewLifecycleOwner) {
                                        if (!it) {
                                            showBiometricPromptForDecryption()
                                            refuseLogin = true
                                        }
                                    }
                                }
                            }
                        }
                    }

                    override fun onTransitionTrigger(
                        motionLayout: MotionLayout?, triggerId: Int, positive: Boolean, progress: Float
                    ) {
                    }

                })
                transitionToEnd()
            }
        }
    }

    private fun checkKeepLogin() {
        SharedPrefUtils.getBooleanData(requireContext(), SharedPrefUtils.IS_LOGGED_IN).apply {
//            val appLinkIntent: Intent = requireActivity().intent
//            val appLinkAction: String? = appLinkIntent.action
//            val appLinkData: Uri? = appLinkIntent.data
            when (this) {
                // already logged-in
                true -> {

//                    SharedPrefUtils.getStringData(requireContext(), SharedPrefUtils.EXPIRE_AT)
//                        ?.let {
//                            try {
//                                val time = Gson().fromJson(it, LocalDateTime::class.java)
//                                if (LocalDateTime.now().isBefore(time)) {
//                                    if (firstLogin) {
//                                        mViewBinding.root.postDelayed({ goToHome() }, 1000L)
//                                        firstLogin = false
//                                    } else {
//                                        goToHome()
//                                    }
//                                } else setUpAnimation()
//                            } catch (ex: Exception) {
//                                Log.e(TAG, ex.toString())
//                                setUpAnimation()
//                            }
//                        } ?: run {
//                        setUpAnimation()
//                    }
                    if (firstLogin) {
                        mViewBinding.clLogin.setAllEnabled(false)
//                        mViewBinding.root.postDelayed({ goToHome() }, 1000L)
                        mViewBinding.root.postDelayed({
//                            biometricPrompt = BiometricPromptUtils.createBiometricPrompt(requireActivity(), {
//                                goToHome()
//                                firstLogin = false
//                            }, {
//                                setUpAnimation()
//                                mViewBinding.clLogin.setAllEnabled(true)
//                                SharedPrefUtils.saveData(mContext, SharedPrefUtils.IS_LOGGED_IN, false)
//                                authViewNodel.setDialogState(true)
//                            })
//                            val promptInfo = BiometricPromptUtils.createPromptInfo(requireActivity())
//                            biometricPrompt.authenticate(promptInfo)

                            BiometricPromptUtils.checkBiometricAuthentication(
                                activity = requireActivity(),
                                processSuccess = {
                                    goToHome()
                                    firstLogin = false
                                },
                                cancel = {
                                    //Log out when cancel
                                    setUpAnimation()
                                    mViewBinding.clLogin.setAllEnabled(true)
                                    SharedPrefUtils.saveData(mContext, SharedPrefUtils.IS_LOGGED_IN, false)
                                    authViewNodel.setDialogState(true)
                                }
                            )

                        }, 500L)
                    } else {
                        goToHome()
                    }
                }
                // not logged-in
                false -> setUpAnimation()
            }
        }
    }

    private fun login() {
        // Login here
        if (validate(
                email = mViewBinding.etEmail.text.toString(), password = mViewBinding.etPassword.text.toString()
            )
        ) {
            mViewModel.login(
                email = mViewBinding.etEmail.text.toString(), password = mViewBinding.etPassword.text.toString()
            ).observe(viewLifecycleOwner) {
                when (it.status) {
                    Status.LOADING -> {
                        mViewBinding.progressIndicatorLogin.isVisible = true
                        requireActivity().window.setFlags(
                            WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE, WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE
                        )
                    }

                    Status.SUCCESS -> {
                        mViewBinding.progressIndicatorLogin.isVisible = false
                        requireActivity().window.clearFlags(WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE)
                        it.data?.let { baseResponseUiModel ->
                            when (baseResponseUiModel.success) {
                                true -> {
                                    baseResponseUiModel.data?.run {
                                        val userId = Utils.getUserId(mContext)
                                        if (this.userId != userId) {
                                            SharedPrefUtils.saveData(
                                                requireContext(), SharedPrefUtils.BIOMETRIC_ACTIVATED, false
                                            )
                                            SharedPrefUtils.saveData(
                                                requireContext(), SharedPrefUtils.SHOW_BIOMETRIC_FRAGMENT, true
                                            )
                                        }
                                        val loginInfo = LoginInfo(
                                            email = it.data.data?.email,
                                            password = mViewBinding.etPassword.text.toString()
                                        )
                                        EncryptedSharedPrefUtil.saveInfo(
                                            requireContext(), Gson().toJson(loginInfo)
                                        )

                                        SharedPrefUtils.saveData(
                                            requireContext(),
                                            SharedPrefUtils.USER_INFO_LOGGED_IN,
                                            Gson().toJson(baseResponseUiModel.data)
                                        )
                                        SharedPrefUtils.saveData(
                                            requireContext(),
                                            SharedPrefUtils.LOGGED_EMAIL,
                                            it.data.data?.email
                                        )
                                        SharedPrefUtils.saveData(
                                            requireContext(), SharedPrefUtils.IS_LOGGED_IN, true
                                        )
                                        SharedPrefUtils.saveData(
                                            requireContext(), SharedPrefUtils.SKIP_TERMS_OF_USE, true
                                        )
                                        SharedPrefUtils.saveData(
                                            mContext,
                                            SharedPrefUtils.LATEST_LOGIN + Utils.getUserId(mContext),
                                            LocalDate.now(ZoneId.of(Constants.VN_TZ)).toString()
                                        )
                                        // Navigate to biometric fragment in order to ask for permission
                                        if (SharedPrefUtils.getBooleanDataTrueDefault(
                                                requireContext(), SharedPrefUtils.SHOW_BIOMETRIC_FRAGMENT
                                            ) && BiometricManager.from(requireContext()).canAuthenticate(
                                                BIOMETRIC_WEAK
                                            ) == BiometricManager.BIOMETRIC_SUCCESS
                                        ) {
                                            firstLogin = false
                                            findNavController().navigateSafely(
                                                LoginFragmentDirections.actionLoginFragmentToBiometricFragment(
                                                    loginInfo = LoginInfo(
                                                        email = it.data.data?.email,
                                                        password = mViewBinding.etPassword.text.toString()
                                                    ), userId = this.userId ?: ""
                                                ),
                                            )
                                        }
                                        // Already refused or accept
                                        else {
                                            goToHome()
                                        }
                                    }
                                }

                                false -> {
                                    disableButton(false)
                                    baseResponseUiModel.message?.let { msg ->
                                        Toast.makeText(
                                            mContext, msg, Toast.LENGTH_SHORT
                                        ).show()
                                        if (msg.contains(getString(R.string.invalid_password_text))) mViewBinding.etPassword.text.clear()
                                    }
                                }
                            }
                        }
                    }

                    Status.ERROR -> {
                        disableButton(false)
                        Toast.makeText(requireContext(), it.message, Toast.LENGTH_SHORT).show()
                        mViewBinding.progressIndicatorLogin.isVisible = false
                        requireActivity().window.clearFlags(WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE)
                    }
                }
            }
        }
    }

    private fun login(email: String, password: String) {
        mViewModel.login(
            email = email, password = password
        ).observe(viewLifecycleOwner) {
            when (it.status) {
                Status.LOADING -> {
                    mViewBinding.progressIndicatorLogin.isVisible = true
                    requireActivity().window.setFlags(
                        WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE, WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE
                    )
                }

                Status.SUCCESS -> {
                    mViewBinding.progressIndicatorLogin.isVisible = false
                    requireActivity().window.clearFlags(WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE)
                    it.data?.let { baseResponseUiModel ->
                        when (baseResponseUiModel.success) {
                            true -> baseResponseUiModel.data?.run {
                                SharedPrefUtils.saveData(
                                    requireContext(),
                                    SharedPrefUtils.USER_INFO_LOGGED_IN,
                                    Gson().toJson(baseResponseUiModel.data)
                                )
                                SharedPrefUtils.saveData(
                                    requireContext(), SharedPrefUtils.LOGGED_EMAIL, mViewBinding.etEmail.text.toString()
                                )
                                SharedPrefUtils.saveData(
                                    requireContext(), SharedPrefUtils.IS_LOGGED_IN, true
                                )
                                SharedPrefUtils.saveData(
                                    requireContext(), SharedPrefUtils.SKIP_TERMS_OF_USE, true
                                )
                                SharedPrefUtils.saveData(
                                    mContext,
                                    SharedPrefUtils.LATEST_LOGIN + Utils.getUserId(mContext),
                                    LocalDate.now(ZoneId.of(Constants.VN_TZ)).toString()
                                )
                                goToHome()
                            }

                            false -> {
                                if (!animationDone) {
                                    setUpAnimation()
                                    animationDone = true
                                }
                                baseResponseUiModel.message?.let {
                                    Toast.makeText(
                                        requireContext(), baseResponseUiModel.message, Toast.LENGTH_SHORT
                                    ).show()
                                }
                            }
                        }
                    }
                }

                Status.ERROR -> {
                    if (!animationDone) {
                        setUpAnimation()
                        animationDone = true
                    }
                    Toast.makeText(requireContext(), it.message, Toast.LENGTH_SHORT).show()
                    mViewBinding.progressIndicatorLogin.isVisible = false
                    requireActivity().window.clearFlags(WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE)
                }
            }
        }
    }

//    private fun showBiometricPromptForEncryption(isLoggedIn: Boolean) {
//        val canAuthenticate = BiometricManager.from(requireContext()).canAuthenticate(BIOMETRIC_WEAK)
//        if (canAuthenticate == BiometricManager.BIOMETRIC_SUCCESS) {
//            val processResult = if (isLoggedIn) ::encryptAndStore else ::decryptAndLogin
//            val cancelCallback = if (isLoggedIn) ::goToLogin else ::cancelOrFail
//            cryptographyManager = CryptographyManager()
//            val cipher = cryptographyManager.getInitializedCipherForEncryption(Constants.SECRET_KEY_NAME)
//            val biometricPrompt =
//                BiometricPromptUtils.createBiometricPrompt(requireActivity(), processResult, cancelCallback)
//            val promptInfo = BiometricPromptUtils.createPromptInfo(requireActivity())
//            biometricPrompt.authenticate(promptInfo, BiometricPrompt.CryptoObject(cipher))
//        }
//    }

    private fun goToHome() {
        activity?.let {
            val appLinkData: Uri? = it.intent.data
            val type = it.intent.getStringExtra(Constants.TYPE) ?: "-1"
            val messageCode = it.intent.getStringExtra(Constants.MESSAGE_CODE)
            val category = it.intent.getStringExtra(Constants.CATEGORY) ?: "-1"
            val url = it.intent.getStringExtra(Constants.URL)
            val intent = Intent(mContext, MainActivity::class.java)
            if (appLinkData == null) {
                intent.apply {
                    putExtra(Constants.TYPE, type)
                    putExtra(Constants.CATEGORY, category)
                    putExtra(Constants.MESSAGE_CODE, messageCode)
                    putExtra(Constants.URL, url)
                }
            } else {
                intent.putExtra(Constants.URI_KEY, appLinkData.toString())
            }
            firstLogin = false
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
            startActivity(intent)
            it.finish()
            it.overridePendingTransition(0, 0)
        }
    }

//    private fun goToLogin() {
//        if (SharedPrefUtils.getBooleanData(requireContext(), SharedPrefUtils.IS_LOGGED_IN)) {
//            val userId = try {
//                Gson().fromJson(
//                    SharedPrefUtils.getStringData(
//                        requireContext(),
//                        SharedPrefUtils.USER_INFO_LOGGED_IN
//                    ),
//                    UserInfoDataUiModel::class.java
//                ).userId
//            } catch (ex: Exception) {
//                Log.e(TAG, ex.toString())
//                ""
//            }
//            val key = SharedPrefUtils.FCM_TOKEN + userId
//            val savedToken = SharedPrefUtils.getStringData(requireContext(), key)
//            savedToken?.let {
//                try {
//                    mViewModel.dropToken(savedToken).observe(viewLifecycleOwner) {
//                        when (it.status) {
//                            Status.LOADING -> {}
//                            Status.ERROR -> Log.e(TAG, "FCM token not deleted")
//                            Status.SUCCESS -> it.data?.let { response ->
//                                when (response.success) {
//                                    false -> Log.i(TAG, "FCM token not deleted")
//                                    true -> {
//                                        Log.i(TAG, "FCM token deleted")
//                                        SharedPrefUtils.clearData(requireContext(), key)
//                                    }
//                                }
//                            }
//                        }
//                    }
//                } catch (ex: Exception) {
//                    Log.e(TAG, ex.toString())
//                }
//            }
//        }
//        SharedPrefUtils.saveData(requireContext(), SharedPrefUtils.IS_LOGGED_IN, false)
//        SharedPrefUtils.saveData(requireContext(), SharedPrefUtils.SHOW_BIOMETRIC_FRAGMENT, true)
//        setUpAnimation()
//    }

//    private fun encryptAndStore(authResult: BiometricPrompt.AuthenticationResult) {
//        authResult.cryptoObject?.cipher?.apply {
//            val authMap = mapOf(
//                "email" to mViewBinding.etEmail.text.toString(), "password" to mViewBinding.etPassword.text.toString()
//            )
//            val encryptedData = cryptographyManager.encryptData(authMap.toString(), this)
//            cryptographyManager.persistCiphertextWrapperToSharedPrefs(
//                encryptedData, requireContext(), SHARED_PREFS_FILENAME, Context.MODE_PRIVATE, CIPHERTEXT_WRAPPER
//            )
//            SharedPrefUtils.saveData(requireContext(), SharedPrefUtils.BIOMETRIC_ACTIVATED, true)
//            startActivity(Intent(activity, MainActivity::class.java))
//            requireActivity().finish()
//            requireActivity().overridePendingTransition(0, 0)
//        }
//    }

    private fun cancelOrFail() {
        startActivity(Intent(activity, MainActivity::class.java))
        requireActivity().finish()
        requireActivity().overridePendingTransition(0, 0)
    }

    private fun showBiometricPromptForDecryption() {
//        ciphertextWrapper?.let { textWrapper ->
//            val secretKeyName = Constants.SECRET_KEY_NAME
//            val cipher = cryptographyManager.getInitializedCipherForDecryption(
//                secretKeyName, textWrapper.initializationVector
//            )
//            biometricPrompt = BiometricPromptUtils.createBiometricPrompt(
//                requireActivity(), ::decryptAndLogin, ::setUpAnimation
//            )
//            val promptInfo = BiometricPromptUtils.createPromptInfo(requireActivity())
//            biometricPrompt.authenticate(promptInfo, BiometricPrompt.CryptoObject(cipher))
//        }

        biometricPrompt = BiometricPromptUtils.createBiometricPrompt(
            requireActivity(), ::decryptAndLogin, ::setUpAnimation
        )
        val promptInfo = BiometricPromptUtils.createPromptInfo(requireActivity())
        biometricPrompt.authenticate(promptInfo)
    }

//    private fun decryptAndLogin(authResult: BiometricPrompt.AuthenticationResult) {
//        authResult.cryptoObject?.cipher?.apply {
//            val data = cryptographyManager.getCiphertextWrapperFromSharedPrefs(
//                requireContext(), SHARED_PREFS_FILENAME, Context.MODE_PRIVATE, CIPHERTEXT_WRAPPER
//            )?.let {
//                try {
//                    cryptographyManager.decryptData(it.ciphertext, this)
//                } catch (ex: Exception) {
//                    Log.e(TAG, ex.toString())
//                    Toast.makeText(
//                        requireContext(),
//                        "Biometric authentication change detected. Please login using email and password.",
//                        Toast.LENGTH_SHORT
//                    ).show()
//                    SharedPrefUtils.saveData(
//                        requireContext(), SharedPrefUtils.BIOMETRIC_ACTIVATED, false
//                    )
//                    SharedPrefUtils.saveData(
//                        requireContext(), SharedPrefUtils.SHOW_BIOMETRIC_FRAGMENT, true
//                    )
//                    goToLogin()
//                    return@let null
//                }
//            }
//            data?.let {
//                val authInfo = try {
//                    Gson().fromJson(data, LoginInfo::class.java)
//                } catch (ex: Exception) {
//                    LoginInfo("", "")
//                }
//                login(authInfo.email ?: "", authInfo.password ?: "")
//            }
//        }
//    }

    private fun decryptAndLogin() {
        val data = try {
            Gson().fromJson(
                EncryptedSharedPrefUtil.getInfo(requireContext()), LoginInfo::class.java
            )
        } catch (ex: Exception) {
            Log.e(TAG, ex.toString())
            null
        }
        data?.let {
            checkVersion(true, data.email ?: "", data.password ?: "")
//            login(email = data.email ?: "", password = data.password ?: "")
        }
    }

    private fun checkVersion(isBiometricLogin: Boolean, email: String, password: String) {
        mViewModel.getUrgentNotice().observe(viewLifecycleOwner) { value ->
            when (value.status) {
                Status.LOADING -> mViewBinding.progressIndicatorLogin.isVisible = true
                Status.ERROR -> {
                    mViewBinding.progressIndicatorLogin.isVisible = false
                    Toast.makeText(mContext, value.message, Toast.LENGTH_SHORT).show()
                    disableButton(false)
                }

                Status.SUCCESS -> {
                    value.data?.let { model ->
                        val forcedVer = model.aysy01?.firstOrNull { elem -> elem?.sys01keycode == "0015" }?.sys01value
                        val latestVer = model.aysy01?.firstOrNull { elem -> elem?.sys01keycode == "0017" }?.sys01value
                        val currentVer = BuildConfig.VERSION_NAME

                        Log.i(TAG, "forcedVer $forcedVer latestVer $latestVer currentVer $currentVer")

                        forcedVer?.let {
                            when (ComparableVersion(forcedVer).compareTo(ComparableVersion(currentVer))) {
                                in 1..Int.MAX_VALUE -> {
                                    Log.i(TAG, "forced upgrade available")
                                    AuthActivity.checkingVersion = true
                                    VersionUpgradeDialogFragment.newInstance(forcedUpgrade = true) { }
                                        .show(parentFragmentManager, null)
                                }

                                else -> {
                                    latestVer?.let {
                                        when (ComparableVersion(latestVer).compareTo(
                                            ComparableVersion(
                                                currentVer
                                            )
                                        )) {
                                            in 1..Int.MAX_VALUE -> {
                                                AuthActivity.checkingVersion = true
                                                Log.i(TAG, "normal upgrade available")
                                                VersionUpgradeDialogFragment.newInstance(
                                                    forcedUpgrade = false
                                                ) {
                                                    AuthActivity.checkingVersion = false
                                                    if (!isBiometricLogin) {
                                                        login()
                                                    } else login(email, password)
                                                }.show(parentFragmentManager, null)
                                            }

                                            else -> {
                                                Log.i(TAG, "no need to upgrade")
                                                if (!isBiometricLogin) {
                                                    login()
                                                } else login(email, password)
                                            }
                                        }
                                    } ?: run {
                                        if (!isBiometricLogin) login()
                                        else login(email, password)
                                    }
                                }
                            }
                        } ?: run {
                            latestVer?.let {
                                when (ComparableVersion(latestVer).compareTo(ComparableVersion(currentVer))) {
                                    in 1..Int.MAX_VALUE -> {
                                        AuthActivity.checkingVersion = true
                                        Log.i(TAG, "normal upgrade available")
                                        VersionUpgradeDialogFragment.newInstance(
                                            forcedUpgrade = false
                                        ) {
                                            AuthActivity.checkingVersion = false
                                            if (!isBiometricLogin) login()
                                            else login(email, password)
                                        }.show(parentFragmentManager, null)
                                    }

                                    else -> {
                                        Log.i(TAG, "no need to upgrade")
                                        if (!isBiometricLogin) {
                                            login()
                                        } else login(email, password)
                                    }
                                }
                            } ?: run {
                                if (!isBiometricLogin) login()
                                else login(email, password)
                            }
                        }
                    }
                }
            }
        }
    }

    private fun disableButton(shouldDisable: Boolean) {
        mViewBinding.btLogin.isEnabled = !shouldDisable
        mViewBinding.tvForgotPassword.isEnabled = !shouldDisable
        mViewBinding.btRegister.isEnabled = !shouldDisable
    }
}