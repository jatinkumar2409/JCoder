package com.example.singlepost_domain.repo

import com.example.utils.dtos.PostDTO

interface singlePostRepo {
    suspend fun loadPost(postId : String ,userId : String) : PostDTO
}