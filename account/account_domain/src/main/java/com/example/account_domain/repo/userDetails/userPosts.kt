package com.example.account_domain.repo.userDetails

import com.example.utils.dataModels.Post
import com.example.utils.dataModels.Result
import com.example.utils.dtos.PostDTO

interface userPosts {
    suspend fun getPosts(uid : String , page : Int ) : List<PostDTO>
}