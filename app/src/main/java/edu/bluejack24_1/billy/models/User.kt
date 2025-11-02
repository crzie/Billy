package edu.bluejack24_1.billy.models

import com.google.firebase.database.IgnoreExtraProperties

@IgnoreExtraProperties
data class User(
    var email: String? = null,
    var username: String? = null,
    var imageUrl: String? = null,
    var enableBio: Boolean? = null,
)

@IgnoreExtraProperties
data class UserWithKey(
    val key: String? = null,
    var user: User? = null,
    val status: String = "not"
)
