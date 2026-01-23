package com.example.account_domain.repo.userDetails

import com.example.utils.dataModels.Post
import com.example.utils.dataModels.Result
import com.example.utils.dtos.PostDTO

interface userUploads {
    suspend fun getUserUploads(token : String) : Result<List<Post>>
}