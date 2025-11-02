package edu.bluejack24_1.billy.models

import com.google.firebase.database.IgnoreExtraProperties

@IgnoreExtraProperties
data class UserSubscriptionRequestData (
    val userId: String? = null,
    val requestId: String? = null,
    val paymentAmount: Double? = null,
    val owner: Boolean? = null,
    val accepted: Boolean? = null,
)

data class UserSubscriptionRequest (
    val id: String,
    val data: UserSubscriptionRequestData,
    val subscription: Subscription,
)