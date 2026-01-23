package com.example.utils.generic

import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter


fun Long.toLocalTime() : String{
    val formatter = DateTimeFormatter.ofPattern("MMM dd, yyyy")
    val localDate = Instant.ofEpochMilli(this)
        .atZone(ZoneId.systemDefault())
        .format(formatter)
    return localDate
}