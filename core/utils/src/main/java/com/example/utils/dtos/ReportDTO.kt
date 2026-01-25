package com.example.utils.dtos

import kotlinx.serialization.Serializable

@Serializable
data class ReportDTO(
    val reportId : String,
    val contentType : String = "",
    val contentId : String = "",
    val reportBody : String = "",
    val reportedBy : String = "",
    val reportedAt : Long
)
