package com.example.utils.dataModels

import kotlinx.serialization.Serializable

@Serializable
data class FeedCursor(
    val score : Double ,
    val createdAt : Long ,
    val postId : String
)
