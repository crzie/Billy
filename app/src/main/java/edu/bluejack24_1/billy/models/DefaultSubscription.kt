package edu.bluejack24_1.billy.models

import android.os.Parcel
import android.os.Parcelable
import com.google.firebase.database.IgnoreExtraProperties

@IgnoreExtraProperties
data class DefaultSubscription (
    val name: String? = null,
    val cycle: String? = null,
    val amount: Int? = null,
    val imageUrl: String? = null,
    val description: String? = null,
    val withFriend: Boolean? = null,
) : Parcelable {
    constructor(parcel: Parcel) : this(
        parcel.readString(),
        parcel.readString(),
        parcel.readValue(Int::class.java.classLoader) as? Int,
        parcel.readString(),
        parcel.readString(),
        parcel.readValue(Boolean::class.java.classLoader) as? Boolean
    ) {
    }

    override fun writeToParcel(parcel: Parcel, flags: Int) {
        parcel.writeString(name)
        parcel.writeString(cycle)
        parcel.writeValue(amount)
        parcel.writeString(imageUrl)
        parcel.writeString(description)
        parcel.writeValue(withFriend)
    }

    override fun describeContents(): Int {
        return 0
    }

    companion object CREATOR : Parcelable.Creator<DefaultSubscription> {
        override fun createFromParcel(parcel: Parcel): DefaultSubscription {
            return DefaultSubscription(parcel)
        }

        override fun newArray(size: Int): Array<DefaultSubscription?> {
            return arrayOfNulls(size)
        }
    }

}