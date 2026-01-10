package com.example.feed_domain.repo

import com.example.utils.dataModels.FeedCursor
import com.example.utils.dataModels.Post
import com.example.utils.dataModels.Result
import com.example.utils.dtos.FeedDTO

interface loadFeedData {
    suspend fun getFeedData(token : String , cursor : FeedCursor?) : FeedDTO
}