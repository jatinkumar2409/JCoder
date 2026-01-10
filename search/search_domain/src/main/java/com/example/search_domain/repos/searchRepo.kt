package com.example.search_domain.repos

import com.example.utils.dataModels.FeedCursor
import com.example.utils.dataModels.Result
import com.example.utils.dataModels.User
import com.example.utils.dtos.FeedDTO

interface searchRepo {
    suspend fun searchPosts(query : String , feedCursor: FeedCursor? , token : String) : FeedDTO
    suspend fun searchUsers(query: String) : Result<List<User>>
}
