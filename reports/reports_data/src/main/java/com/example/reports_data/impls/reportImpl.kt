package com.example.reports_data.impls


import com.example.reports_domain.repo.reportRepo
import com.example.utils.dataModels.Result
import com.example.utils.dtos.ReportDTO
import com.example.utils.generic.httpClient
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.contentType
import io.ktor.http.isSuccess


class reportImpl() : reportRepo {
    private val client = httpClient(socketTimeout = 15_000 , connectTimeout = 12_000 , requestTimeout = 15_000)
    override suspend fun submitReport(
        token: String,
        report: ReportDTO
    ): Result<Boolean> {
       try {
           val response = client.post("/submitReport?token=$token"){
               contentType(ContentType.Application.Json)
               setBody(report)
           }
           return Result.Success(response.status.isSuccess())
       }catch (e : Exception){
          return Result.Failure(e.message.toString())
       }
    }
}