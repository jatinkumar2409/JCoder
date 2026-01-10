package com.example.account_domain.repo.userDetails

import android.content.Context
import android.net.Uri
import com.example.utils.dataModels.Result
import com.example.utils.dataModels.User

interface userDetails {
    suspend fun getUser(uid : String): Result<User>
    suspend fun updateUser(user: User) : Result<Boolean>
    suspend fun updateImage(uri: Uri , token : String , context: Context) : Result<String>

}