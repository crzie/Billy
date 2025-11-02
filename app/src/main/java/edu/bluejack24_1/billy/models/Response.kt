package edu.bluejack24_1.billy.models

data class Response<T>(
    var message: String? = null,
    var data: T? = null
)