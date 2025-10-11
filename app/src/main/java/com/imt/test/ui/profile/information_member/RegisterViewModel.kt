package com.imt.test.ui.profile.information_member

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.map
import com.imt.test.common.ui.BaseViewModel
import com.imt.test.common.util.genderList
import com.imt.test.common.util.jobList
import com.imt.test.data.network.common.Resource
import com.imt.test.domain.*
import com.imt.test.domain.models.SignUpParamsDomainModel
import com.imt.test.ui.models.*
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class RegisterViewModel @Inject constructor(
//    private val updateUserInfoUseCase: UpdateInfoUseCase,
    private val signUpUseCase: SignUpUseCase,
    private val userInfoUseCase: UserInfoUseCase,
    private val dropTokenUseCase: DropTokenUseCase,
    private val pushTokenUseCase: PushTokenUseCase,
    private val loginUseCase: LoginUseCase,
    private val checkPostalCodeUseCase: CheckPostalCodeUseCase
) : BaseViewModel() {
    private val _jobList = MutableLiveData<List<String>>()
    private var firstName = ""
    private var lastName = ""
    private var firstNameKana = ""
    private var lastNameKana = ""
    private var birthYear = ""
    private var birthMonth = ""
    private var birthDay = ""
    private var sex = 0
    private var job = 0
    private var password = ""
    private var postCode = ""
    private var racingStartYear = ""
    private var serviceType = CharArray(5) { '0' }
    private var regisReason = CharArray(10) { '0' }
    private var dayOff = CharArray(13) { '0' }
    private var email = ""
    private var userId = ""
    var tempYear = "Year"
    var tempMonth = "Month"
    var tempDate = "Day"

    private var regisReasonList = mutableListOf(
        TriggerForRegistrationModel("Invited by family", false),
        TriggerForRegistrationModel("Invited by friends/acquaintances", false),
        TriggerForRegistrationModel("Horse racing games", false),
        TriggerForRegistrationModel("Horse racing TV broadcasts", false),
        TriggerForRegistrationModel("Horse racing commercials/advertisements", false),
        TriggerForRegistrationModel("Influence of celebrities", false),
        TriggerForRegistrationModel("Became interested in racehorses", false),
        TriggerForRegistrationModel("Became interested in jockeys", false),
        TriggerForRegistrationModel("Enjoyed horse racing in the past\nand wanted to restart", false),
        TriggerForRegistrationModel("Other", false),
    )

    private var serviceList = mutableListOf(
        ServiceInUseModel("Racecourse/WINS etc. cash purchase", false),
        ServiceInUseModel("Racecourse/WINS etc.\nUMACA (cashless) purchase", false),
        ServiceInUseModel("Phone/Internet betting purchase", false),
        ServiceInUseModel("Asked friends/acquaintances to purchase", false),
        ServiceInUseModel("Never purchased", false),
    )

    init {
        _jobList.value = jobList
    }

    fun getGender() = genderList[this.sex]
    fun getGenderList() = genderList
    fun getPostCode() = this.postCode
    fun getJob() = jobList[this.job]
    fun getJobList() = jobList
    fun getRacingYear() = this.racingStartYear

    fun getDoB() = "${this.birthYear}/${this.birthMonth.removePrefix("0")}/${this.birthDay.removePrefix("0")}"

    fun getEmail() = this.email
    fun setEmail(email: String) {
        this.email = email
    }

    fun getPassword() = this.password
    fun getUserId() = this.userId

    fun setUserId(userId: String) {
        this.userId = userId
    }

//    fun getListJobData(): MutableLiveData<List<String>> {
//        return _jobList
//    }

    fun getRegisReasonList() = this.regisReasonList
    fun getServiceList() = this.serviceList

    fun getUserInfo(id: String): LiveData<Resource<List<UserInfoModel>>> {
        return userInfoUseCase.invoke(id).map {
            Resource(
                it.status, it.data?.map { user ->
                    UserInfoModel(
                        siteUserId = user.siteUserId,
                        parsNo = user.parsNo,
                        pinCode = user.pinCode,
                        cjnCode = user.cjnCode
                    )
                }, it.message
            )
        }
    }

//    fun pushToken(userId: String, tknNumb: String, uToken: String): LiveData<Resource<FcmResponseModel>> {
//        return pushTokenUseCase.invoke(listOf(userId, tknNumb, uToken)).map {
//            Resource(
//                it.status, it.data?.let { i ->
//                    FcmResponseModel(
//                        success = i.success, message = i.message
//                    )
//                }, it.message
//            )
//        }
//    }
//
//    fun dropToken(oldToken: String): LiveData<Resource<FcmResponseModel>> {
//        return dropTokenUseCase.invoke(oldToken).map {
//            Resource(
//                it.status, it.data?.let { i ->
//                    FcmResponseModel(
//                        success = i.success, message = i.message
//                    )
//                }, it.message
//            )
//        }
//    }

    fun getMemberInfo(
//        firstName: String,
//        lastName: String,
//        firstNameKana: String,
//        lastNameKana: String,
        birthYear: String,
        birthMonth: String,
        birthDay: String,
        sex: Int,
        job: Int,
        password: String,
        racingStartYear: String,
        postCode: String
    ) {
//        this.firstName = firstName
//        this.lastName = lastName
//        this.firstNameKana = firstNameKana
//        this.lastNameKana = lastNameKana
        this.birthYear = birthYear
        this.birthMonth = birthMonth
        this.birthDay = birthDay
        this.sex = sex
        this.job = job
        this.password = password
        this.racingStartYear = racingStartYear
        this.postCode = postCode
    }

    fun setService(position: Int, boolean: Boolean) {
        this.serviceType[position] = if (boolean) '1' else '0'
        serviceList[position] = ServiceInUseModel(serviceList[position].name, boolean)
    }

    fun setRegisReason(position: Int, boolean: Boolean) {
        this.regisReason[position] = if (boolean) '1' else '0'
        regisReasonList[position] = TriggerForRegistrationModel(regisReasonList[position].name, boolean)
    }

    fun signUp(): LiveData<Resource<BaseResponseUiModel<UserInfoDataUiModel>>> {
        val params = SignUpParamsDomainModel(
            password = this.password,
            birthday = "${this.birthYear}${this.birthMonth}${this.birthDay}",
            sex = this.sex.toString(),
            job = this.job.toString().padStart(2, '0'),
            postCode = this.postCode,
            racingStartYear = this.racingStartYear,
            serviceType = String(this.serviceType),
            regisReason = String(this.regisReason),
            dayOff = String(this.dayOff),
            email = this.email
        )
        return signUpUseCase.invoke(params).map {
            Resource(status = it.status, message = it.message, data = it.data?.let { response ->
                BaseResponseUiModel(
                    success = response.success,
                    message = response.message,
                    data = response.data?.let { model ->
                        UserInfoDataUiModel(
                            userId = model.userId,
                            birthday = model.birthday,
                            sex = model.sex,
                            job = model.job,
                            postCode = model.postCode,
                            racingStartYear = model.racingStartYear,
                            serviceType = model.serviceType,
                            regisReason = model.regisReason,
                            dayOff = model.dayOff
                        )
                    })
            })
        }
    }

    fun login(userId: String, password: String): LiveData<Resource<BaseResponseUiModel<UserInfoDataUiModel>>> {
        return loginUseCase.invoke(listOf(userId, password)).map {
            Resource(
                status = it.status,
                message = it.message,
                data = it.data?.let { response ->
                    BaseResponseUiModel(
                        success = response.success,
                        message = response.message,
                        data = response.data?.let { model ->
                            UserInfoDataUiModel(
                                userId = model.userId,
                                birthday = model.birthday,
                                sex = model.sex,
                                job = model.job,
                                postCode = model.postCode,
                                racingStartYear = model.racingStartYear,
                                serviceType = model.serviceType,
                                regisReason = model.regisReason,
                                dayOff = model.dayOff,
                                email = model.email,
                                iPatId1 = model.iPatId1,
                                iPatPars1 = model.iPatPars1,
                                iPatPass1 = model.iPatPass1,
                                ysnFlg1 = model.ysnFlg1,
                                iPatId2 = model.iPatId2,
                                iPatPars2 = model.iPatPars2,
                                iPatPass2 = model.iPatPass2,
                                ysnFlg2 = model.ysnFlg2,
                                userKbn = model.userKbn
                            )
                        }
                    )
                }
            )
        }
    }

    fun checkPostalCode(postalCode: String): LiveData<Resource<CheckPostalCodeResponseUiModel>> {
        return checkPostalCodeUseCase.invoke(postalCode).map {
            Resource(
                status = it.status,
                message = it.message,
                data = it.data?.let { response ->
                    CheckPostalCodeResponseUiModel(
                        status = response.status,
                        message = response.message,
                        results = response.results
                    )

                }
            )
        }
    }

    fun resetData() {
        tempYear = "Year"
        tempMonth = "Month"
        tempDate = "Day"
        regisReasonList = regisReasonList.map { elem -> elem.copy(checkBox = false) }.toMutableList()
        serviceList = serviceList.map { elem -> elem.copy(checkBox = false) }.toMutableList()
        serviceType = CharArray(5) { '0' }
        regisReason = CharArray(10) { '0' }
        dayOff = CharArray(13) { '0' }
    }
}