package com.example.utils.dataModels

import kotlinx.serialization.Serializable

@Serializable
data class Post(
    val postId : String = "" ,
    val userId : String = "",
    val caption : String = "",
    val contentType : String = "text",
    val imageUrls : List<ImageUrl> = emptyList(),
    val videoUrl : String = "" ,
    val likes : Int = 0,
    val tags : List<String> = emptyList(),
    val status : String = "public",
    val createdAt : Long = System.currentTimeMillis(),
    val expiredAt : Long? = null
)

@Serializable
data class ImageUrl(
    val thumbnail : String,
    val main : String ,
    val chat : String
)
