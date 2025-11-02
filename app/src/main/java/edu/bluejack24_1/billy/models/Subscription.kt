package edu.bluejack24_1.billy.models

import android.os.Parcel
import android.os.Parcelable
import com.google.firebase.database.IgnoreExtraProperties

@IgnoreExtraProperties
data class SubscriptionData (
    val name: String? = null,
    val cycle: String? = null,
    val description: String? = null,
    val date: String? = null,
    val imageUrl: String? = null,
) : Parcelable {
    constructor(parcel: Parcel) : this(
        parcel.readString(),
        parcel.readString(),
        parcel.readString(),
        parcel.readString(),
        parcel.readString()
    )
    override fun writeToParcel(parcel: Parcel, flags: Int) {
        parcel.writeString(name)
        parcel.writeString(cycle)
        parcel.writeString(description)
        parcel.writeString(date)
        parcel.writeString(imageUrl)
    }
    override fun describeContents(): Int {
        return 0
    }
    companion object CREATOR : Parcelable.Creator<SubscriptionData> {
        override fun createFromParcel(parcel: Parcel): SubscriptionData {
            return SubscriptionData(parcel)
        }

        override fun newArray(size: Int): Array<SubscriptionData?> {
            return arrayOfNulls(size)
        }
    }
}

data class Subscription (
    val id: String? = "",
    val data: SubscriptionData? = null
)

data class TopSpendingSubscriptionDisplay (
    val name: String,
    val imageUrl: String?,
    val priceText: String,
    val data: UserSubscriptionData
)