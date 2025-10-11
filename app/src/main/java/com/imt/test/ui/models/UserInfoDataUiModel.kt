package com.imt.test.ui.models

import android.os.Parcel
import android.os.Parcelable
import com.google.gson.annotations.SerializedName

data class UserInfoDataUiModel(
    @SerializedName(value = "birthday", alternate = ["m"])
    val birthday: String?,

    @SerializedName(value = "serviceType", alternate = ["n"])
    val serviceType: String?,

    @SerializedName(value = "dayOff", alternate = ["o"])
    val dayOff: String?,

    @SerializedName(value = "iPatId1", alternate = ["p"])
    val iPatId1: String? = null,

    @SerializedName(value = "iPatId2", alternate = ["q"])
    val iPatId2: String? = null,

    @SerializedName(value = "sex", alternate = ["r"])
    val sex: String?,

    @SerializedName(value = "userId", alternate = ["s"])
    val userId: String?,

    @SerializedName(value = "regisReason", alternate = ["t"])
    val regisReason: String?,

    @SerializedName(value = "racingStartYear", alternate = ["u"])
    val racingStartYear: String?,

    @SerializedName(value = "iPatPass2", alternate = ["v"])
    val iPatPass2: String? = null,

    @SerializedName(value = "iPatPass1", alternate = ["w"])
    val iPatPass1: String? = null,

    @SerializedName(value = "iPatPars2", alternate = ["x"])
    val iPatPars2: String? = null,

    @SerializedName(value = "iPatPars1", alternate = ["y"])
    val iPatPars1: String? = null,

    @SerializedName(value = "postCode", alternate = ["z"])
    val postCode: String?,

    @SerializedName(value = "ysnFlg1", alternate = ["A"])
    val ysnFlg1: String? = null,

    @SerializedName(value = "ysnFlg2", alternate = ["B"])
    val ysnFlg2: String? = null,

    @SerializedName(value = "job", alternate = ["C"])
    val job: String?,

    @SerializedName(value = "email", alternate = ["D"])
    val email: String? = null,

    @SerializedName(value = "userKbn", alternate = ["E"])
    val userKbn: String? = null
) : UiModel, Parcelable {
    constructor(parcel: Parcel) : this(
        parcel.readString(),
        parcel.readString(),
        parcel.readString(),
        parcel.readString(),
        parcel.readString(),
        parcel.readString(),
        parcel.readString(),
        parcel.readString(),
        parcel.readString(),
        parcel.readString(),
        parcel.readString(),
        parcel.readString(),
        parcel.readString(),
        parcel.readString(),
        parcel.readString(),
        parcel.readString(),
        parcel.readString(),
        parcel.readString(),
        parcel.readString()
    ) {
    }

    override fun writeToParcel(parcel: Parcel, flags: Int) {
        parcel.writeString(birthday)
        parcel.writeString(serviceType)
        parcel.writeString(dayOff)
        parcel.writeString(iPatId1)
        parcel.writeString(iPatId2)
        parcel.writeString(sex)
        parcel.writeString(userId)
        parcel.writeString(regisReason)
        parcel.writeString(racingStartYear)
        parcel.writeString(iPatPass2)
        parcel.writeString(iPatPass1)
        parcel.writeString(iPatPars2)
        parcel.writeString(iPatPars1)
        parcel.writeString(postCode)
        parcel.writeString(ysnFlg1)
        parcel.writeString(ysnFlg2)
        parcel.writeString(job)
        parcel.writeString(email)
        parcel.writeString(userKbn)
    }

    override fun describeContents(): Int {
        return 0
    }

    companion object CREATOR : Parcelable.Creator<UserInfoDataUiModel> {
        override fun createFromParcel(parcel: Parcel): UserInfoDataUiModel {
            return UserInfoDataUiModel(parcel)
        }

        override fun newArray(size: Int): Array<UserInfoDataUiModel?> {
            return arrayOfNulls(size)
        }
    }
}