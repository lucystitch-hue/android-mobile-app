package com.imt.test.ui.models

import android.os.Parcel
import android.os.Parcelable

data class UmacaUiModel(
    val accountNo: String,
    val birthday: String,
    val pin: String,
    val isSelected: Boolean
) : UiModel, Parcelable {
    constructor(parcel: Parcel) : this(
        parcel.readString().toString(),
        parcel.readString().toString(),
        parcel.readString().toString(),
        parcel.readByte() != 0.toByte()
    ) {
    }

    override fun writeToParcel(parcel: Parcel, flags: Int) {
        parcel.writeString(accountNo)
        parcel.writeString(birthday)
        parcel.writeString(pin)
        parcel.writeByte(if (isSelected) 1 else 0)
    }

    override fun describeContents(): Int {
        return 0
    }

    companion object CREATOR : Parcelable.Creator<UmacaUiModel> {
        override fun createFromParcel(parcel: Parcel): UmacaUiModel {
            return UmacaUiModel(parcel)
        }

        override fun newArray(size: Int): Array<UmacaUiModel?> {
            return arrayOfNulls(size)
        }
    }
}