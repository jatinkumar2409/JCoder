package com.example.auth_data.koin

import com.example.auth_data.impl.signInImpl
import com.example.auth_data.impl.verifyUserImpl
import com.example.auth_domain.repo.signInWithGoogle
import com.example.auth_domain.repo.verifyUser
import io.ktor.client.HttpClient
import io.ktor.client.engine.okhttp.OkHttp
import io.ktor.client.plugins.DefaultRequest
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.http.URLProtocol
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json
import org.koin.dsl.module

val authDataModule = module {
    single<HttpClient> {
        HttpClient(OkHttp) {
            install(ContentNegotiation){
                json(Json {
                    ignoreUnknownKeys = true
                })
            }
//            install(HttpTimeout){
//                requestTimeoutMillis = 10_000
//                connectTimeoutMillis = 5_000
//                socketTimeoutMillis = 10_000
//            }
            install(DefaultRequest){
                url{
                    protocol = URLProtocol.HTTP
                    host =  "192.168.132.241"
                    port = 8080
                }

            }
        }
    }
    single<verifyUser> {
        verifyUserImpl(get())
    }
   single<signInWithGoogle> {
       signInImpl()
   }

}