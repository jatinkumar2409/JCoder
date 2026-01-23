package com.example.updates_domain.repo

import com.example.utils.dataModels.Result
import com.example.utils.dataModels.Update

interface loadUpdatesRepo {
    suspend fun getUpdates(userId : String) : Result<List<Update>>
}