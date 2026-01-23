package com.example.utils.notifications

import android.content.Intent

object navigateToScreens {
    fun handleNotification(intent : Intent , onComment : (postId : String) -> Unit , onFollow : (userId : String) -> Unit ,
                           onPostUpload : (postId : String) -> Unit , onPostApproved : (postId : String) -> Unit){
        val type = intent.getStringExtra("type")
        val id = intent.getStringExtra("id")

        when(type){
            null -> {}
            "Comment" -> onComment(id!!)
             "Follow" -> onFollow(id!!)
             "Post Uploaded" -> onPostUpload(id!!)
            "Post Approval" -> if (id != null) onPostApproved(id)
        }
    }
}