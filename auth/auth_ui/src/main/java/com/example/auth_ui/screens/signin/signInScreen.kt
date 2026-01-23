package com.example.auth_ui.screens.signin

import android.app.Activity
import android.credentials.CredentialManager
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.composables.AppBar.AppBar
import com.example.composables.AppBar.GenericAppBar
import com.example.composables.utils.getSystemTheme
import com.google.android.gms.common.SignInButton
import kotlinx.coroutines.launch

@Composable
fun SignInScreen(viewModel: SignInViewModel , onSucess : () -> Unit){
    val networkStatus by viewModel.networkStatus
    var colorMode by remember {
        mutableStateOf(Color.Unspecified)
    }
    getSystemTheme {
        colorMode = it
    }
    val signinState by viewModel.signInState
    Scaffold(modifier = Modifier
        .fillMaxSize()
        .background(colorMode) , topBar = {
        GenericAppBar(){}
    }) { ip ->
        if(!signinState){
            LinearProgressIndicator(modifier = Modifier
                .fillMaxWidth()
                .padding(ip))

        }
      Column(modifier = Modifier
          .fillMaxSize()
          .padding(ip) , verticalArrangement = Arrangement.Center , horizontalAlignment = Alignment.CenterHorizontally) {

          val context = LocalContext.current
          val activity = remember(context) {
              context as? Activity
          }
              Text(text = buildAnnotatedString {
                  withStyle(SpanStyle(color = Color.Black , fontWeight = FontWeight.SemiBold , fontSize = 24.sp)){
                      append("Welcome to")
                  }
                  withStyle(SpanStyle(color = Color.DarkGray , fontWeight = FontWeight.Bold , fontSize =  24.sp)){
                      append("JCoder")
                  }
              })
              Spacer(modifier = Modifier.height(6.dp))
              GoogleSignInButton(enabled = signinState) {
                  if (networkStatus){
                      if (activity != null) {
                          viewModel.signIn(context = activity, onSucess = {
                              onSucess()
                              Toast.makeText(context, "User singed in", Toast.LENGTH_SHORT).show()
                          }, onError = {
                              viewModel.changeSignInState(true)
                              Toast.makeText(context, "Error: $it", Toast.LENGTH_SHORT).show()
                          })
                      }
              }
                  else{
                      Toast.makeText(context, "Connect to internet", Toast.LENGTH_SHORT).show()
                  }
              }
          }

    }
}

@Composable
fun GoogleSignInButton(enabled : Boolean , onClick : () -> Unit  ) {
    AndroidView(
        factory = { context ->
            SignInButton(context).apply {
                setSize(SignInButton.SIZE_WIDE)
                setOnClickListener {
                    onClick()
                }
            }

        } ,
        update = {
            it.isEnabled = enabled
        }
    )
}