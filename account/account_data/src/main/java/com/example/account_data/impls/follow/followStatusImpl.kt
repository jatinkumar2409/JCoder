package com.example.account_data.impls.follow

import android.util.Log
import com.example.account_domain.repo.follow.changeFollowStatus
import com.example.utils.dataModels.Result
import com.example.utils.generic.httpClient
import io.ktor.client.request.get
import io.ktor.http.isSuccess

class followStatusImpl() : changeFollowStatus {
    val client = httpClient(
        socketTimeout = 15_000 , connectTimeout = 12_000 , requestTimeout = 15_000
    )
    override suspend fun changeFollowStatus(
        status: Boolean,
        token: String,
        followeeId: String
    ): Result<Boolean> {
        Log.d("tag1234" , "status is $status and followee id is $followeeId")
        return try {
            val response = client.get("/changeFollowStatus?token=$token&followeeId=$followeeId&status=$status")
            if (response.status.isSuccess()) Result.Success(true)
            else Result.Failure("Something went wrong")
        }catch (e : Exception){
            Log.d("tag1234" , "exception at change follow is ${e.message}")
            Result.Failure(e.message.toString())
        }
    }
}