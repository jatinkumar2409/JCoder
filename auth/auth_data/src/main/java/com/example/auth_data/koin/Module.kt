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
    single<verifyUser> {
        verifyUserImpl()
    }
   single<signInWithGoogle> {
       signInImpl()
   }

}