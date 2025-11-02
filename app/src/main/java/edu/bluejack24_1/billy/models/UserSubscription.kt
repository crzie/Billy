package edu.bluejack24_1.billy.models

import android.os.Parcel
import android.os.Parcelable
import com.google.firebase.database.IgnoreExtraProperties

@IgnoreExtraProperties
data class UserSubscription (
    val userId: String? = null,
    val subscriptionId: String? = null,
    val paymentAmount: Double? = null,
    val paymentStatus: Boolean? = null,
    val owner: Boolean? = null,
    val nextDueDate: String? = null
): Parcelable {
    constructor(parcel: Parcel) : this(
        parcel.readString(),
        parcel.readString(),
        parcel.readValue(Double::class.java.classLoader) as? Double,
        parcel.readValue(Boolean::class.java.classLoader) as? Boolean,
        parcel.readValue(Boolean::class.java.classLoader) as? Boolean,
        parcel.readString()
    )
    override fun writeToParcel(parcel: Parcel, flags: Int) {
        parcel.writeString(userId)
        parcel.writeString(subscriptionId)
        parcel.writeValue(paymentAmount)
        parcel.writeValue(paymentStatus)
        parcel.writeValue(owner)
        parcel.writeString(nextDueDate)
    }
    override fun describeContents(): Int {
        return 0
    }
    companion object CREATOR : Parcelable.Creator<UserSubscription> {
        override fun createFromParcel(parcel: Parcel): UserSubscription {
            return UserSubscription(parcel)
        }

        override fun newArray(size: Int): Array<UserSubscription?> {
            return arrayOfNulls(size)
        }
    }
}

data class UserSubscriptionData (
    val userSubscription: UserSubscription? = null,
    val subscriptionData: SubscriptionData? = null
): Parcelable {

    constructor(parcel: Parcel) : this(
        parcel.readValue(UserSubscription::class.java.classLoader) as? UserSubscription,
        parcel.readValue(SubscriptionData::class.java.classLoader) as? SubscriptionData
    )

    override fun writeToParcel(parcel: Parcel, flags: Int) {
        parcel.writeParcelable(userSubscription, flags)
        parcel.writeParcelable(subscriptionData, flags)
    }

    override fun describeContents(): Int {
        return 0
    }

    companion object CREATOR : Parcelable.Creator<UserSubscriptionData> {
        override fun createFromParcel(parcel: Parcel): UserSubscriptionData {
            return UserSubscriptionData(parcel)
        }

        override fun newArray(size: Int): Array<UserSubscriptionData?> {
            return arrayOfNulls(size)
        }
    }
}

data class UserSubscriptionDataAndUserDetail(
    val userSubscriptionData:UserSubscriptionData? = null,
    val user:User? = null
)

