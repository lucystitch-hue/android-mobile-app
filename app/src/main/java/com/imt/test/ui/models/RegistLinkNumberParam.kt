package com.imt.test.ui.models

import android.os.Parcel
import android.os.Parcelable

data class RegistLinkNumberParam(
    val type: Int,
    val flag: String,
    val indexUser: Int
): Parcelable {
    constructor(parcel: Parcel) : this(
        parcel.readInt(),
        parcel.readString().toString(),
        parcel.readInt()
    ) {
    }

    override fun describeContents(): Int {
        return 0
    }

    override fun writeToParcel(dest: Parcel, flags: Int) {
        dest.writeInt(type)
        dest.writeString(flag)
        dest.writeInt(indexUser)
    }

    companion object CREATOR : Parcelable.Creator<RegistLinkNumberParam> {
        override fun createFromParcel(parcel: Parcel): RegistLinkNumberParam {
            return RegistLinkNumberParam(parcel)
        }

        override fun newArray(size: Int): Array<RegistLinkNumberParam?> {
            return arrayOfNulls(size)
        }
    }
}
