package com.imt.test.ui.profile.settings

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.widget.CompoundButton
import android.widget.Toast
import androidx.core.view.isVisible
import androidx.hilt.navigation.fragment.hiltNavGraphViewModels
import androidx.lifecycle.Observer
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.google.firebase.messaging.FirebaseMessaging
import com.imt.test.R
import com.imt.test.common.Constants
import com.imt.test.common.ui.BaseFragment
import com.imt.test.common.util.*
import com.imt.test.data.network.common.Resource
import com.imt.test.data.network.common.Status
import com.imt.test.databinding.FragmentSettingsBinding
import com.imt.test.ui.models.FavouriteItemUiModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class SettingsFragment : BaseFragment<SettingsViewModel, FragmentSettingsBinding>() {
    override val mViewModel: SettingsViewModel by hiltNavGraphViewModels(R.id.settingsFragment)
    private val oldMap = mutableMapOf<String, String>()
    private val settingsMap = mutableMapOf<String, String>()
    private var isDelaySyncProcessFinished: Boolean = false
    private val TAG = "SettingsFragment"

    override fun createViewBinding(inflater: LayoutInflater): FragmentSettingsBinding {
        return FragmentSettingsBinding.inflate(layoutInflater)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        isDelaySyncProcessFinished = false
        val reversibleMap = mutableMapOf<String, Boolean>()
        Settings.values().forEach {
            reversibleMap[it.optionName] = true
        }
        setSwitchState()
        setOnChangedListener(reversibleMap)

        Utils.getUserId(requireContext()).apply {
            mViewModel.getNotificationSettings(this).observe(viewLifecycleOwner) { resource ->
                when (resource.status) {
                    Status.LOADING -> {
                        mViewBinding.progressBarSettings.isVisible = true
                        mViewBinding.root.setAllEnabled(false)
                    }

                    Status.ERROR -> {
                        mViewBinding.progressBarSettings.isVisible = false
                        mViewBinding.root.setAllEnabled(true)
                        Toast.makeText(requireContext(), resource.message, Toast.LENGTH_SHORT).show()
                    }

                    Status.SUCCESS -> {
                        mViewBinding.progressBarSettings.isVisible = false
                        mViewBinding.root.setAllEnabled(true)
                        resource.data?.let { response ->
                            when (response.success) {
                                false -> response.message?.let {
                                    Toast.makeText(requireContext(), response.message, Toast.LENGTH_SHORT).show()
                                }

                                true -> {
                                    response.data?.run {
//                                        reversibleMap.replaceAll { _, _ -> false }
                                        settingsMap[Settings.TORIKESHI.optionName] = this.torikeshi ?: "0"
                                        settingsMap[Settings.JOGAI.optionName] = this.jogai ?: "0"
                                        settingsMap[Settings.KISYU.optionName] = this.kisyu ?: "0"
                                        settingsMap[Settings.JIKOKU.optionName] = this.jikoku ?: "0"
                                        settingsMap[Settings.BABA.optionName] = this.baba ?: "0"
                                        settingsMap[Settings.WEATHER.optionName] = this.weather ?: "0"
                                        settingsMap[Settings.UMAWEIGHT.optionName] = this.umaWeight ?: "0"
                                        settingsMap[Settings.HARAI.optionName] = this.harai ?: "0"
                                        settingsMap[Settings.UTOKUBETSU.optionName] = this.utokubetsu ?: "0"
                                        settingsMap[Settings.MOKUDEN.optionName] = this.mokuden ?: "0"
                                        settingsMap[Settings.YOKUDEN.optionName] = this.yokuden ?: "0"
                                        settingsMap[Settings.THISWEEK.optionName] = this.thisWeek ?: "0"
                                        settingsMap[Settings.NEWS.optionName] = this.news ?: "0"
                                        settingsMap[Settings.FAVTOKUBETSU.optionName] = this.favTokubetsu ?: "0"
                                        settingsMap[Settings.FAVYOKUDEN.optionName] = this.favYokuden ?: "0"
                                        settingsMap[Settings.FAVHARAI.optionName] = this.favHarai ?: "0"
                                        settingsMap[Settings.FAVJOC.optionName] = this.favJoc ?: "0"
                                        settingsMap.forEach { (key, value) -> oldMap[key] = value }
                                        setSwitchState()
//                                        setOnChangedListener(settingsMap, reversibleMap)
//                                        reversibleMap.replaceAll { _, _ -> true }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        mViewBinding.btSaveSettings.setOnClickListener {
            requireActivity().blockUi(true)
            mViewBinding.root.setAllEnabled(false)
            isLoading = true
            sendSettings(Utils.getUserId(mContext))

//            sendSettings(userInfo?.userId ?: "")

//            mViewModel.updateNotificationSettings(userId, settingsMap).observe(viewLifecycleOwner) {
//                when (it.status) {
//                    Status.LOADING -> {
//                        mViewBinding.root.setAllEnabled(false)
//                        mViewBinding.progressBarSettings.isVisible = true
//                    }
//
//                    Status.ERROR -> {
//                        mViewBinding.progressBarSettings.isVisible = false
//                        mViewBinding.root.setAllEnabled(true)
//                        oldMap.forEach { (key, value) -> settingsMap[key] = value }
//                        setSwitchState(settingsMap)
//                        Toast.makeText(requireContext(), it.message, Toast.LENGTH_SHORT).show()
//                    }
//
//                    Status.SUCCESS -> {
//
//                        it.data?.let { response ->
//                            when (response.success) {
//                                true -> {
//                                    settingsMap.forEach { (key, value) ->
//                                        oldMap[key] = value
//                                    }
//                                    lifecycleScope.launch {
//                                        delay(8000L)
//                                        mViewBinding.progressBarSettings.isVisible = false
//                                        mViewBinding.root.setAllEnabled(true)
//                                        findNavController().popBackStack()
//                                    }
//                                }
//
//                                false -> {
//                                    oldMap.forEach { (key, value) -> settingsMap[key] = value }
//                                    setSwitchState(settingsMap)
//                                    response.message?.let {
//                                        Toast.makeText(
//                                            requireContext(),
//                                            response.message,
//                                            Toast.LENGTH_SHORT
//                                        ).show()
//                                    }
//                                }
//                            }
//                        }
//                    }
//                }
//
//            }
        }
    }

//    private fun subscribeToTopics() {
//        mViewBinding.progressBarSettings.isVisible = true
//        val taskLists = mutableListOf<Task<Void>>()
//        val userKbn = try {
//            Gson().fromJson(
//                SharedPrefUtils.getStringData(mContext, SharedPrefUtils.USER_INFO_LOGGED_IN),
//                UserInfoDataUiModel::class.java
//            ).userKbn
//        } catch (_: Exception) {
//            ""
//        }
//        settingsMap.forEach { (key, value) ->
//            if (value != oldMap[key]) {
//                Log.d(TAG, "kv changed key : ${topicMap[key]}")
//                if (value == "0") {
//                    val task = FirebaseMessaging.getInstance().unsubscribeFromTopic(
//                        if (userKbn == UserType.TEST.type) {
//                            topicMap[key] + "TEST"
//                        } else {
//                            topicMap[key]
//                        } ?: ""
//                    )
//                        .addOnCompleteListener {
//                            if (!it.isSuccessful) {
//                                Log.d(
//                                    TAG, "${
//                                        if (userKbn == UserType.TEST.type) {
//                                            topicMap[key] + "TEST"
//                                        } else {
//                                            topicMap[key]
//                                        }
//                                    }: Unsubscribe failed"
//                                )
//                                settingsMap[key] = oldMap[key]!!
//                                setSwitchState()
//                                return@addOnCompleteListener
//                            }
//                            Log.d(
//                                TAG, "${
//                                    if (userKbn == UserType.TEST.type) {
//                                        topicMap[key] + "TEST"
//                                    } else {
//                                        topicMap[key]
//                                    }
//                                }: Unsubscribe Success"
//                            )
//                        }
//                    taskLists.add(task)
////                        sendSettings(userId)
//
//                } else if (value == "1") {
//                    val task = FirebaseMessaging.getInstance().subscribeToTopic(
//                        if (userKbn == UserType.TEST.type) {
//                            topicMap[key] + "TEST"
//                        } else {
//                            topicMap[key]
//                        } ?: ""
//                    )
//                        .addOnCompleteListener {
//                            if (!it.isSuccessful) {
//                                Log.d(
//                                    TAG, "${
//                                        if (userKbn ==UserType.TEST.type) {
//                                            topicMap[key] + "TEST"
//                                        } else {
//                                            topicMap[key]
//                                        }
//                                    }: Subscribe Failed"
//                                )
//                                settingsMap[key] = oldMap[key]!!
//                                setSwitchState()
//                                return@addOnCompleteListener
//                            }
//                            Log.d(
//                                TAG, "${
//                                    if (userKbn == UserType.TEST.type) {
//                                        topicMap[key] + "TEST"
//                                    } else {
//                                        topicMap[key]
//                                    }
//                                }: Subscribe Success"
//                            )
////                        sendSettings(userId)
//                        }
//                    taskLists.add(task)
//                }
//            }
//        }
//        whenAll(taskLists).addOnCompleteListener {
////            task ->
////            if (!task.isSuccessful) {
////                return@addOnCompleteListener
////            }
//            mViewBinding.progressBarSettings.isVisible = false
//            sendSettings(Utils.getUserId(mContext))
//        }
//        sendSettings(Utils.getUserId(mContext))
//    }

    private fun sendSettings(userId: String) {
        mViewModel.updateNotificationSettings(userId, settingsMap).observe(viewLifecycleOwner) { value ->
            when (value.status) {
                Status.LOADING -> mViewBinding.progressBarSettings.isVisible = true
                Status.ERROR -> {
                    mViewBinding.progressBarSettings.isVisible = false
                    mViewBinding.root.setAllEnabled(true)
                    oldMap.forEach { (key, value) -> settingsMap[key] = value }
                    setSwitchState()
                    Toast.makeText(requireContext(), value.message, Toast.LENGTH_SHORT).show()
                    requireActivity().blockUi(false)
                    isLoading = false
                }

                Status.SUCCESS -> {
                    value.data?.let { response ->
                        when (response.success) {
                            true -> {
                                settingsMap.forEach { (key, value) -> oldMap[key] = value }
                                requireActivity().lifecycleScope.launch {
                                    subscribeToTopics(settingsMap)
                                }
                                mViewModel.getJockeyList(userId).apply {
                                    observeForever(object : Observer<Resource<List<FavouriteItemUiModel>>> {
                                        override fun onChanged(value: Resource<List<FavouriteItemUiModel>>) {
                                            when (value.status) {
                                                Status.LOADING -> {}
                                                Status.ERROR -> {
                                                    Log.e(TAG, value.message.toString())
                                                    removeObserver(this)
                                                }

                                                Status.SUCCESS -> {
                                                    value.data?.let { list ->
                                                        list.forEach { item ->
                                                            item.joccode?.let { jockeyId ->
                                                                "64${jockeyId.padStart(10, '0')}".apply {
                                                                    if (settingsMap[Settings.FAVJOC.optionName] == "1") Utils.subScribeToTopic(
                                                                        this,
                                                                        TAG
                                                                    )
                                                                    else Utils.unSubscribeFromTopic(
                                                                        this, TAG
                                                                    )
                                                                }
                                                            }
                                                        }
                                                        removeObserver(this)
                                                    } ?: run {
                                                        removeObserver(this)
                                                    }
                                                }
                                            }
                                        }
                                    })
                                }

                                mViewModel.getHorseList(userId).apply {
                                    observeForever(object : Observer<Resource<List<FavouriteItemUiModel>>> {
                                        override fun onChanged(value: Resource<List<FavouriteItemUiModel>>) {
                                            when (value.status) {
                                                Status.LOADING -> {}
                                                Status.ERROR -> {
                                                    Log.e(TAG, value.message.toString())
                                                    removeObserver(this)
                                                }

                                                Status.SUCCESS -> {
                                                    value.data?.let { list ->
                                                        list.forEach { item ->
                                                            item.blr?.let { horseId ->
                                                                "61$horseId".apply {
                                                                    if (settingsMap[Settings.FAVTOKUBETSU.optionName] == "1") Utils.subScribeToTopic(
                                                                        this,
                                                                        TAG
                                                                    )
                                                                    else Utils.unSubscribeFromTopic(
                                                                        this, TAG
                                                                    )
                                                                }

                                                                "62$horseId".apply {
                                                                    if (settingsMap[Settings.FAVYOKUDEN.optionName] == "1") Utils.subScribeToTopic(
                                                                        this,
                                                                        TAG
                                                                    )
                                                                    else Utils.unSubscribeFromTopic(
                                                                        this, TAG
                                                                    )
                                                                }

                                                                "63$horseId".apply {
                                                                    if (settingsMap[Settings.FAVHARAI.optionName] == "1") Utils.subScribeToTopic(
                                                                        this,
                                                                        TAG
                                                                    )
                                                                    else Utils.unSubscribeFromTopic(
                                                                        this, TAG
                                                                    )
                                                                }
                                                            }
                                                        }
                                                        removeObserver(this)
                                                    } ?: run { removeObserver(this) }
                                                }
                                            }
                                        }
                                    })
                                }

                                viewLifecycleOwner.lifecycleScope.launch {
                                    delay(Constants.DELAY_SYNC)
                                    mViewBinding.progressBarSettings.isVisible = false
                                    mViewBinding.root.setAllEnabled(true)
                                    isLoading = false
                                    requireActivity().blockUi(false)
                                    isDelaySyncProcessFinished = true
                                    if (isAdded) findNavController().popBackStack()
                                }
                            }

                            false -> {
                                oldMap.forEach { (key, value) -> settingsMap[key] = value }
                                setSwitchState()
                                response.message?.let {
                                    Toast.makeText(
                                        requireContext(), response.message, Toast.LENGTH_SHORT
                                    ).show()
                                }
                                mViewBinding.progressBarSettings.isVisible = false
                                mViewBinding.root.setAllEnabled(true)
                                isLoading = false
                                requireActivity().blockUi(false)
                            }
                        }
                    }
                }
            }
        }
    }

    private fun subscribeToTopics(settingsMap: MutableMap<String, String>) {
        Utils.getUserInfoLoggedIn(mContext)?.userKbn?.let {
            if (it == UserType.TEST.type) {
                settingsMap.forEach { (key, value) ->
                    if (value == "0") {
                        FirebaseMessaging.getInstance().unsubscribeFromTopic(topicMap[key] + "TEST")
                            .addOnCompleteListener { task ->
                                if (task.isSuccessful) {
                                    Log.d(TAG, "${topicMap[key]}TEST unsub failed")
                                    return@addOnCompleteListener
                                }
                                Log.d(TAG, "${topicMap[key]}TEST unsub success")
                            }
                    } else if (value == "1") {
                        FirebaseMessaging.getInstance().subscribeToTopic(topicMap[key] + "TEST")
                            .addOnCompleteListener { task ->
                                if (!task.isSuccessful) {
                                    Log.d(TAG, "${topicMap[key]}TEST sub failed")
                                    return@addOnCompleteListener
                                }
                                Log.d(TAG, "${topicMap[key]}TEST sub success")
                            }
                    }
                }
            } else if (it == UserType.REGULAR.type) {
                settingsMap.forEach { (key, value) ->
                    if (value == "0") {
                        FirebaseMessaging.getInstance().unsubscribeFromTopic(topicMap[key] ?: "")
                            .addOnCompleteListener { task ->
                                if (!task.isSuccessful) {
                                    Log.d(TAG, "${topicMap[key]} unsub failed")
                                    return@addOnCompleteListener
                                }
                                Log.d(TAG, "${topicMap[key]} unsub success")
                            }
                    } else if (value == "1") {
                        FirebaseMessaging.getInstance().subscribeToTopic(topicMap[key] ?: "")
                            .addOnCompleteListener { task ->
                                if (!task.isSuccessful) {
                                    Log.d(TAG, "${topicMap[key]} sub failed")
                                    return@addOnCompleteListener
                                }
                                Log.d(TAG, "${topicMap[key]} sub success")
                            }
                    }
                }
            }
        }
    }


    private fun setOnChangedListener(
        reversibleMap: MutableMap<String, Boolean>
    ) {
        mViewBinding.switchRaceCancellation.setOnCheckedChangeListener { compoundButton, isChecked ->
            processInput(settingsMap, reversibleMap, Settings.TORIKESHI.optionName, isChecked, compoundButton)
        }
        mViewBinding.switchRaceExclusion.setOnCheckedChangeListener { compoundButton, isChecked ->
            processInput(settingsMap, reversibleMap, Settings.JOGAI.optionName, isChecked, compoundButton)
        }
        mViewBinding.switchRaceChangeJockey.setOnCheckedChangeListener { compoundButton, isChecked ->
            processInput(settingsMap, reversibleMap, Settings.KISYU.optionName, isChecked, compoundButton)
        }
        mViewBinding.switchRaceTimeChange.setOnCheckedChangeListener { compoundButton, isChecked ->
            processInput(settingsMap, reversibleMap, Settings.JIKOKU.optionName, isChecked, compoundButton)
        }
        mViewBinding.switchRaceStatusChange.setOnCheckedChangeListener { compoundButton, isChecked ->
            processInput(settingsMap, reversibleMap, Settings.BABA.optionName, isChecked, compoundButton)
        }
        mViewBinding.switchRaceWeatherChange.setOnCheckedChangeListener { compoundButton, isChecked ->
            processInput(settingsMap, reversibleMap, Settings.WEATHER.optionName, isChecked, compoundButton)
        }
        mViewBinding.switchRaceHorseWeight.setOnCheckedChangeListener { compoundButton, isChecked ->
            processInput(settingsMap, reversibleMap, Settings.UMAWEIGHT.optionName, isChecked, compoundButton)
        }
        mViewBinding.switchRaceRefund.setOnCheckedChangeListener { compoundButton, isChecked ->
            processInput(settingsMap, reversibleMap, Settings.HARAI.optionName, isChecked, compoundButton)
        }
        mViewBinding.switchRegistrationSpecialConfirm.setOnCheckedChangeListener { compoundButton, isChecked ->
            processInput(settingsMap, reversibleMap, Settings.UTOKUBETSU.optionName, isChecked, compoundButton)
        }
        mViewBinding.switchRegistrationRaceConfirm.setOnCheckedChangeListener { compoundButton, isChecked ->
            processInput(settingsMap, reversibleMap, Settings.MOKUDEN.optionName, isChecked, compoundButton)
        }
        mViewBinding.switchRegistrationFrameOrder.setOnCheckedChangeListener { compoundButton, isChecked ->
            processInput(settingsMap, reversibleMap, Settings.YOKUDEN.optionName, isChecked, compoundButton)
        }
        mViewBinding.switchInformationHighlights.setOnCheckedChangeListener { compoundButton, isChecked ->
            processInput(settingsMap, reversibleMap, Settings.THISWEEK.optionName, isChecked, compoundButton)
        }
        mViewBinding.switchDeals.setOnCheckedChangeListener { compoundButton, isChecked ->
            processInput(settingsMap, reversibleMap, Settings.NEWS.optionName, isChecked, compoundButton)
        }
        mViewBinding.switchSpecialRaceRegistrationInfo.setOnCheckedChangeListener { compoundButton, isChecked ->
            processInput(settingsMap, reversibleMap, Settings.FAVTOKUBETSU.optionName, isChecked, compoundButton)
        }
        mViewBinding.switchConfirmedRaceInfo.setOnCheckedChangeListener { compoundButton, isChecked ->
            processInput(settingsMap, reversibleMap, Settings.FAVYOKUDEN.optionName, isChecked, compoundButton)
        }
        mViewBinding.switchRaceResultInfo.setOnCheckedChangeListener { compoundButton, isChecked ->
            processInput(settingsMap, reversibleMap, Settings.FAVHARAI.optionName, isChecked, compoundButton)
        }
        mViewBinding.switchFavouriteJockeyInfo.setOnCheckedChangeListener { compoundButton, isChecked ->
            processInput(settingsMap, reversibleMap, Settings.FAVJOC.optionName, isChecked, compoundButton)
        }
    }

    private fun setSwitchState() {
        mViewBinding.switchRaceCancellation.isChecked =
            !(settingsMap[Settings.TORIKESHI.optionName] == "0" || settingsMap[Settings.TORIKESHI.optionName] == null)
        mViewBinding.switchRaceExclusion.isChecked =
            !(settingsMap[Settings.JOGAI.optionName] == "0" || settingsMap[Settings.JOGAI.optionName] == null)
        mViewBinding.switchRaceChangeJockey.isChecked =
            !(settingsMap[Settings.KISYU.optionName] == "0" || settingsMap[Settings.KISYU.optionName] == null)
        mViewBinding.switchRaceTimeChange.isChecked =
            !(settingsMap[Settings.JIKOKU.optionName] == "0" || settingsMap[Settings.JIKOKU.optionName] == null)
        mViewBinding.switchRaceStatusChange.isChecked =
            !(settingsMap[Settings.BABA.optionName] == "0" || settingsMap[Settings.BABA.optionName] == null)
        mViewBinding.switchRaceWeatherChange.isChecked =
            !(settingsMap[Settings.WEATHER.optionName] == "0" || settingsMap[Settings.WEATHER.optionName] == null)
        mViewBinding.switchRaceHorseWeight.isChecked =
            !(settingsMap[Settings.UMAWEIGHT.optionName] == "0" || settingsMap[Settings.UMAWEIGHT.optionName] == null)
        mViewBinding.switchRaceRefund.isChecked =
            !(settingsMap[Settings.HARAI.optionName] == "0" || settingsMap[Settings.HARAI.optionName] == null)
        mViewBinding.switchRegistrationSpecialConfirm.isChecked =
            !(settingsMap[Settings.UTOKUBETSU.optionName] == "0" || settingsMap[Settings.UTOKUBETSU.optionName] == null)
        mViewBinding.switchRegistrationRaceConfirm.isChecked =
            !(settingsMap[Settings.MOKUDEN.optionName] == "0" || settingsMap[Settings.MOKUDEN.optionName] == null)
        mViewBinding.switchRegistrationFrameOrder.isChecked =
            !(settingsMap[Settings.YOKUDEN.optionName] == "0" || settingsMap[Settings.YOKUDEN.optionName] == null)
        mViewBinding.switchInformationHighlights.isChecked =
            !(settingsMap[Settings.THISWEEK.optionName] == "0" || settingsMap[Settings.THISWEEK.optionName] == null)
        mViewBinding.switchDeals.isChecked =
            !(settingsMap[Settings.NEWS.optionName] == "0" || settingsMap[Settings.NEWS.optionName] == null)
        mViewBinding.switchSpecialRaceRegistrationInfo.isChecked =
            !(settingsMap[Settings.FAVTOKUBETSU.optionName] == "0" || settingsMap[Settings.FAVTOKUBETSU.optionName] == null)
        mViewBinding.switchConfirmedRaceInfo.isChecked =
            !(settingsMap[Settings.FAVYOKUDEN.optionName] == "0" || settingsMap[Settings.FAVYOKUDEN.optionName] == null)
        mViewBinding.switchRaceResultInfo.isChecked =
            !(settingsMap[Settings.FAVHARAI.optionName] == "0" || settingsMap[Settings.FAVHARAI.optionName] == null)
        mViewBinding.switchFavouriteJockeyInfo.isChecked =
            !(settingsMap[Settings.FAVJOC.optionName] == "0" || settingsMap[Settings.FAVJOC.optionName] == null)
    }

    private fun processInput(
        map: MutableMap<String, String>,
        reverseMap: MutableMap<String, Boolean>,
        key: String,
        state: Boolean,
        compoundButton: CompoundButton
    ) {
        map[key] = if (state) "1" else "0"

//        if (reverseMap[key] == true) {
//            userInfo?.let {
//                val subMap = mapOf(key to if (state) "1" else "0")
//                mViewModel.updateNotificationSettings(it.userId, subMap)
//                    .observe(viewLifecycleOwner) { resource ->
//                        when (resource.status) {
//                            Status.LOADING -> {
//                                mViewBinding.root.setAllEnabled(false)
//                                mViewBinding.progressBarSettings.isVisible = true
//                            }
//
//                            Status.SUCCESS -> {
//                                resource.data?.let { response ->
//                                    when (response.success) {
//                                        true -> {
//                                            map[key] = if (state) "1" else "0"
//                                            mViewBinding.progressBarSettings.isVisible = false
//                                            mViewBinding.root.setAllEnabled(true)
//                                        }
//
//                                        false -> {
//                                            mViewBinding.progressBarSettings.isVisible = false
//                                            Toast.makeText(requireContext(), response.message, Toast.LENGTH_SHORT)
//                                                .show()
//                                            compoundButton.isEnabled = false
//                                            lifecycleScope.launch {
//                                                val job = async {
//                                                    delay(500L)
//                                                    compoundButton.toggle()
//                                                }
//                                                job.await()
//                                                compoundButton.isEnabled = true
//                                            }
//                                            mViewBinding.root.setAllEnabled(true)
//                                        }
//                                    }
//                                }
//                            }
//
//                            Status.ERROR -> {
//                                mViewBinding.progressBarSettings.isVisible = false
//                                mViewBinding.root.setAllEnabled(true)
//                                reverseMap[key] = false
//                                Toast.makeText(requireContext(), resource.message, Toast.LENGTH_SHORT)
//                                    .show()
//                                compoundButton.isEnabled = false
//                                lifecycleScope.launch {
//                                    val job = async {
//                                        delay(500L)
//                                        compoundButton.toggle()
//                                    }
//                                    job.await()
//                                    reverseMap[key] = true
//                                    compoundButton.isEnabled = true
//                                }
//                            }
//                        }
//                    }
//            }
//        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        requireActivity().blockUi(false)
    }

    override fun onResume() {
        super.onResume()
        if (isDelaySyncProcessFinished && isAdded) {
            findNavController().popBackStack()
        }
    }
}