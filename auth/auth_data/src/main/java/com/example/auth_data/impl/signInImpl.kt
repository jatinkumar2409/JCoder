package com.example.auth_data.impl


import android.app.Activity
import android.content.Context
import android.util.Log
import androidx.credentials.Credential
import androidx.credentials.CredentialManager
import androidx.credentials.CredentialOption
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import com.example.auth_data.BuildConfig
import com.example.auth_domain.repo.signInWithGoogle
import com.example.auth_domain.repo.verifyUser
import com.google.android.gms.common.api.ResolvableApiException
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch


class signInImpl() : signInWithGoogle {
    private val firebaseAuth = FirebaseAuth.getInstance()


   override suspend fun googleSignIn(context: Context ,onSuccess: (String) -> Unit, onError: (String) -> Unit) {
      val credentialManager = CredentialManager.create(context)
        val googleIdOption: GetGoogleIdOption = GetGoogleIdOption.Builder()
            .setFilterByAuthorizedAccounts(true)
            .setServerClientId(BuildConfig.GOOGLE_CLIENT_ID)
            .setAutoSelectEnabled(false)
            .setFilterByAuthorizedAccounts(false)
            .build()
        val request = GetCredentialRequest.Builder()
            .addCredentialOption(googleIdOption)
            .build()

        try {
            val credential = credentialManager.getCredential(context, request).credential
            if (credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                val idToken = GoogleIdTokenCredential.createFrom(credential.data).idToken
                    val firebaseCredential = GoogleAuthProvider.getCredential(idToken, null)
                    firebaseAuth.signInWithCredential(firebaseCredential).addOnSuccessListener { it ->
                        firebaseAuth.currentUser?.getIdToken(true)?.addOnSuccessListener {
                            val token = it.token!!
                            onSuccess(token)
                        }
                    }.addOnFailureListener { it ->
                        onError(it.message.toString())
                        Log.d("tag" , it.message.toString())
                    }
            }
        } catch (e: Exception) {
          onError(e.message.toString())
            Log.d("tag" , e.message.toString())

        }
    }
}