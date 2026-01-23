package com.example.utils.dtos

import kotlinx.serialization.Serializable


@Serializable
data class TokenDTO(
    val token : String,
    val appVersion : String,
    val deviceId : String ,
    val userId : String = ""
)
