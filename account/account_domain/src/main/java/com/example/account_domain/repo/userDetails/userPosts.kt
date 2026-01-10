package com.example.account_domain.repo.userDetails

import com.example.utils.dataModels.Post
import com.example.utils.dataModels.Result

interface userPosts {
    suspend fun getPosts(uid : String) : Result<List<Post>>
}