package com.example.saved_domain.repos

import com.example.utils.dataModels.Result
import com.example.utils.dtos.PostDTO

interface loadSaved {
    suspend fun loadSavedPosts(page : Int , token : String) : List<PostDTO>
}