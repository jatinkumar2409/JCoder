package com.example.utils.dataModels

import kotlinx.serialization.Serializable

@Serializable
data class Like(
    val postId : String,
    val userId : String
)
