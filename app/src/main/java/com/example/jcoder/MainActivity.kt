package com.example.jcoder

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.ui.platform.LocalContext

import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay
import com.example.auth_ui.screens.SignInScreen
import com.example.auth_ui.screens.signin.SignInViewModel
import com.example.jcoder.bottomNav.BottomNavScreens
import com.example.jcoder.bottomNav.BottomNavViewModel
import com.example.jcoder.ui.theme.JCoderTheme
import com.example.post_ui.screens.PlayerScreen
import com.example.post_ui.screens.Post
import com.example.post_ui.screens.PostNavBackStack
import com.example.post_ui.screens.PostScreens
import com.example.post_ui.screens.player.PlayerScreenViewmodel
import com.example.post_ui.screens.post.PostScreen
import com.google.firebase.auth.FirebaseAuth
import org.koin.compose.viewmodel.koinViewModel


class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            JCoderTheme {
                val user = FirebaseAuth.getInstance().currentUser
                val context = LocalContext.current
                val startScreen = if(user == null) SignInScreen else BottomNavScreens.BottomScreen
                val backStack = rememberNavBackStack(startScreen)
                NavDisplay(
                    backStack = backStack ,
                    entryProvider = entryProvider {
                        entry<SignInScreen> {
                            val viewModel : SignInViewModel = koinViewModel()
                            com.example.auth_ui.screens.signin.SignInScreen(viewModel , onSucess = {
                                backStack.add(BottomNavScreens.BottomScreen)
                            })
                        }
                        entry<BottomNavScreens.BottomScreen> {
                            val viewModel : BottomNavViewModel = koinViewModel()
                            com.example.jcoder.bottomNav.BottomNavScreen(viewModel , onPost = {
                                backStack.add(PostScreens(it))
                            })
                        }
                       entry<PostScreens> { key ->
                           PostNavBackStack(key.type)
                       }

                    }
                )
            }

        }
    }
}
