package com.example.account_data.impls.userDetails

import android.util.Log
import com.example.account_domain.repo.userDetails.userUploads
import com.example.utils.dataModels.Post
import com.example.utils.dataModels.Result
import com.example.utils.generic.httpClient
import io.ktor.client.call.body
import io.ktor.client.request.get


class userUploadsImpl() : userUploads {
    private val client = httpClient(
        socketTimeout = 60000L , connectTimeout = 12000L , requestTimeout = 60000L
    )
    override suspend fun getUserUploads(token: String): Result<List<Post>> {
        Log.d("tag" , "getUserUploads is running")

        try {
            val response = client.get("/getUserUploads?token=$token")
             return Result.Success(response.body<List<Post>>())
        }catch (e:Exception){
            Log.d("tag" , "Exception at get user uploads in ${e.message}")
            return Result.Failure(e.message.toString())
        }
    }
}