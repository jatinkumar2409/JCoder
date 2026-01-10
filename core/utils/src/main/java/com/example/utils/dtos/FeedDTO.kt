package com.example.utils.dtos

import com.example.utils.dataModels.FeedCursor
import kotlinx.serialization.Serializable

@Serializable
data class FeedDTO(
    val posts : List<PostDTO> ,
    val cursor : FeedCursor?
)
