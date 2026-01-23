package com.example.account_domain.repo.follow

import com.example.utils.dataModels.Result

interface changeFollowStatus {
    suspend fun changeFollowStatus(status : Boolean , token : String , followeeId : String) : Result<Boolean>
}