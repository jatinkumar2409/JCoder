package com.example.utils.dtos

import com.example.utils.dataModels.FeedCursor
import kotlinx.serialization.Serializable

@Serializable
data class RequestDTO(
    val feedCursor: FeedCursor?, val token : String
)
