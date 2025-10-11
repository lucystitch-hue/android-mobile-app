package com.imt.test.ui.models

import android.os.Parcel
import android.os.Parcelable


data class SignUpDataUiModel(
    val userId: String,
    val factorId: String?,
    val requestState: String,
    val requestId: String? = null,
    val email: String
) : UiModel, Parcelable {
    constructor(parcel: Parcel) : this(
        parcel.readString().toString(),
        parcel.readString(),
        parcel.readString().toString(),
        parcel.readString(),
        parcel.readString().toString()
    ) {
    }

    override fun writeToParcel(parcel: Parcel, flags: Int) {
        parcel.writeString(userId)
        parcel.writeString(factorId)
        parcel.writeString(requestState)
        parcel.writeString(requestId)
    }

    override fun describeContents(): Int {
        return 0
    }

    companion object CREATOR : Parcelable.Creator<SignUpDataUiModel> {
        override fun createFromParcel(parcel: Parcel): SignUpDataUiModel {
            return SignUpDataUiModel(parcel)
        }

        override fun newArray(size: Int): Array<SignUpDataUiModel?> {
            return arrayOfNulls(size)
        }
    }
}