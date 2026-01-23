package com.example.jcoder.fcm

import com.example.network.saveToken.saveFcmToken
import com.example.utils.dtos.TokenDTO
import com.example.utils.generic.appInfo
import com.example.utils.updatesState.updatesState
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class FirebaseMessaging : FirebaseMessagingService(){
    override fun onNewToken(token: String) {
        super.onNewToken(token)
        CoroutineScope(Dispatchers.IO).launch {
            saveFcmToken().saveFcmToken(tokenDTO = TokenDTO(token = token , deviceId = appInfo.deviceId(application) , appVersion = appInfo.appVersion()))
        }
    }

    override fun onMessageReceived(message: RemoteMessage){
        super.onMessageReceived(message)
        val notification = message.notification ?: return
     val title = notification.title ?: return
        updatesState.changeUnread(true)
    }
}