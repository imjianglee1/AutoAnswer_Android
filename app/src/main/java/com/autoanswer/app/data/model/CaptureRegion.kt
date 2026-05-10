package com.autoanswer.app.data.model

import android.os.Parcel
import android.os.Parcelable

data class CaptureRegion(
    val left: Int = 0,
    val top: Int = 0,
    val width: Int = 800,
    val height: Int = 600
) : Parcelable {
    constructor(parcel: Parcel) : this(
        parcel.readInt(),
        parcel.readInt(),
        parcel.readInt(),
        parcel.readInt()
    )

    fun toRect(): android.graphics.Rect {
        return android.graphics.Rect(left, top, left + width, top + height)
    }

    override fun writeToParcel(parcel: Parcel, flags: Int) {
        parcel.writeInt(left)
        parcel.writeInt(top)
        parcel.writeInt(width)
        parcel.writeInt(height)
    }

    override fun describeContents(): Int = 0

    companion object CREATOR : Parcelable.Creator<CaptureRegion> {
        override fun createFromParcel(parcel: Parcel): CaptureRegion {
            return CaptureRegion(parcel)
        }

        override fun newArray(size: Int): Array<CaptureRegion?> {
            return arrayOfNulls(size)
        }

        fun fromRect(rect: android.graphics.Rect): CaptureRegion {
            return CaptureRegion(
                left = rect.left,
                top = rect.top,
                width = rect.width(),
                height = rect.height()
            )
        }
    }
}
