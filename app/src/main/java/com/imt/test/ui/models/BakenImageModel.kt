package com.imt.test.ui.models

import android.os.Parcel
import android.os.Parcelable

data class BakenImageModel(
    val memorialId: String? = "",
    val image: String?,
    val regDate: String?,
): UiModel, Parcelable {
    constructor(parcel: Parcel) : this(
        parcel.readString(),
        parcel.readString(),
        parcel.readString()
    )

    override fun describeContents(): Int {
        return 0
    }

    override fun writeToParcel(dest: Parcel, flags: Int) {
        dest.writeString(memorialId)
        dest.writeString(image)
        dest.writeString(regDate)
    }

    companion object CREATOR : Parcelable.Creator<BakenImageModel> {
        override fun createFromParcel(parcel: Parcel): BakenImageModel {
            return BakenImageModel(parcel)
        }

        override fun newArray(size: Int): Array<BakenImageModel?> {
            return arrayOfNulls(size)
        }
    }
}
