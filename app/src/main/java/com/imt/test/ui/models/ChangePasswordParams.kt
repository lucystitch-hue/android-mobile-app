package com.imt.test.ui.models

import android.os.Parcel
import android.os.Parcelable

data class ChangePasswordParams(
    val requestId: String,
    val requestState: String,
    val userId: String,
    val email: String,
) : UiModel, Parcelable {
    constructor(parcel: Parcel) : this(
        parcel.readString().toString(),
        parcel.readString().toString(),
        parcel.readString().toString(),
        parcel.readString().toString()
    )

    override fun describeContents(): Int {
        return 0
    }

    override fun writeToParcel(parcel: Parcel, flags: Int) {
        parcel.writeString(userId)
        parcel.writeString(requestId)
        parcel.writeString(requestState)
        parcel.writeString(email)
    }

    companion object CREATOR : Parcelable.Creator<ChangePasswordParams> {
        override fun createFromParcel(parcel: Parcel): ChangePasswordParams {
            return ChangePasswordParams(parcel)
        }

        override fun newArray(size: Int): Array<ChangePasswordParams?> {
            return arrayOfNulls(size)
        }
    }

}

data class ChangeEmailParams(
    val requestId: String,
    val requestState: String,
    val userId: String,
    val newEmail: String,
) : UiModel, Parcelable {
    constructor(parcel: Parcel) : this(
        parcel.readString().toString(),
        parcel.readString().toString(),
        parcel.readString().toString(),
        parcel.readString().toString()
    )

    override fun describeContents(): Int {
        return 0
    }

    override fun writeToParcel(parcel: Parcel, flags: Int) {
        parcel.writeString(userId)
        parcel.writeString(requestId)
        parcel.writeString(requestState)
        parcel.writeString(newEmail)
    }

    companion object CREATOR : Parcelable.Creator<ChangePasswordParams> {
        override fun createFromParcel(parcel: Parcel): ChangePasswordParams {
            return ChangePasswordParams(parcel)
        }

        override fun newArray(size: Int): Array<ChangePasswordParams?> {
            return arrayOfNulls(size)
        }
    }

}
