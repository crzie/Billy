package edu.bluejack24_1.billy.models

import com.google.firebase.database.IgnoreExtraProperties

@IgnoreExtraProperties
data class Friend(
    var requestedId: String? = null,
    var requesterId: String? = null,
    var accepted: Boolean? = null,
)


