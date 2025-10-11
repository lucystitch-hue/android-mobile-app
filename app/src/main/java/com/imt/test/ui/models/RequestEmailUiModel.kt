package com.imt.test.ui.models

import android.os.Parcel
import android.os.Parcelable

data class RequestEmailUiModel(
    val newEmail: String?,
    val userId: String?,
) : UiModel, Parcelable {
    constructor(parcel: Parcel) : this(
        parcel.readString(),
        parcel.readString()
    ) {
    }

    override fun writeToParcel(parcel: Parcel, flags: Int) {
        parcel.writeString(newEmail)
        parcel.writeString(userId)
    }

    override fun describeContents(): Int {
        return 0
    }

    companion object CREATOR : Parcelable.Creator<RequestEmailUiModel> {
        override fun createFromParcel(parcel: Parcel): RequestEmailUiModel {
            return RequestEmailUiModel(parcel)
        }

        override fun newArray(size: Int): Array<RequestEmailUiModel?> {
            return arrayOfNulls(size)
        }
    }
}