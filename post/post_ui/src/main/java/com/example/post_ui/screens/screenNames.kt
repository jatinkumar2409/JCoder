package com.example.post_ui.screens

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

@Serializable
data class Post(val type : Int) : NavKey

@Serializable
data class PlayerScreen(val uri : String , val duration : Long) : NavKey

@Serializable
data class PostImageScreen(val imageUris : List<String>) : NavKey

@Serializable
data class PostVideoScreen(val videoUri : String) : NavKey

@Serializable
 object PostTextScreen : NavKey

@Serializable
data class PostScreens(val type : Int) : NavKey