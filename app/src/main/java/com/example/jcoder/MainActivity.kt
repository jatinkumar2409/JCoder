package com.example.jcoder

import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator

import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import com.example.account_ui.screens.UserProfileBackStack
import com.example.account_ui.screens.profile.ProfileScreenViewModel
import com.example.account_ui.screens.profile.UserFeedViewModel
import com.example.auth_ui.screens.SignInScreen
import com.example.auth_ui.screens.signin.SignInViewModel
import com.example.composables.AppBar.GenericAppBar
import com.example.jcoder.bottomNav.BottomNavScreens
import com.example.jcoder.bottomNav.BottomNavViewModel
import com.example.jcoder.ui.theme.JCoderTheme
import com.example.jcoder.utils.ReportScreen
import com.example.jcoder.utils.SettingsScreen
import com.example.jcoder.utils.SinglePostScreen
import com.example.jcoder.utils.UpdatesScreen
import com.example.post_ui.screens.PlayerScreen
import com.example.post_ui.screens.Post
import com.example.post_ui.screens.PostNavBackStack
import com.example.post_ui.screens.PostScreens
import com.example.post_ui.screens.player.PlayerScreenViewmodel
import com.example.post_ui.screens.post.PostScreen
import com.example.reports_ui.screens.reports.ReportScreenViewModel
import com.example.reports_ui.screens.reports.ReportsScreen
import com.example.settings_ui.screens.settings.SettingsScreenViewModel
import com.example.singlepost_ui.screens.singlePost.SinglePostViewModel
import com.example.updates_ui.screens.updates.UpdatesScreenViewModel
import com.example.utils.applyTheme
import com.example.utils.generic.prefDataStore
import com.example.utils.notifications.navigateToScreens
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.koin.compose.viewmodel.koinViewModel


class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        val dataStore = prefDataStore(application)
        runBlocking {
            val theme = dataStore.theme.first()
            applyTheme.applyTheme(theme)
        }
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            JCoderTheme {
                val user = FirebaseAuth.getInstance().currentUser
                val startScreen = if(user == null) SignInScreen else BottomNavScreens.BottomScreen
                val backStack = rememberNavBackStack(startScreen)
                navigateToScreens.handleNotification(intent , onComment = {
                    backStack.add(SinglePostScreen(it))
                } , onFollow = {
                    backStack.add(BottomNavScreens.ProfileScreen(it))
                } , onPostApproved = {
                    backStack.add(SinglePostScreen(it))
                } , onPostUpload = {
                    backStack.add(SinglePostScreen(it))
                })
                LaunchedEffect(backStack) {
                    Log.d("tag" , "main back stack is ${backStack.joinToString(",")}}")
                }
                NavDisplay(
                    backStack = backStack,
                    entryProvider = entryProvider {
                        entry<SignInScreen> {
                            val viewModel : SignInViewModel = koinViewModel()
                            com.example.auth_ui.screens.signin.SignInScreen(viewModel , onSucess = {
                                backStack.clear()
                                backStack.add(BottomNavScreens.BottomScreen)
                            })
                        }
                        entry<BottomNavScreens.BottomScreen> {
                            val viewModel : BottomNavViewModel = koinViewModel()
                            com.example.jcoder.bottomNav.BottomNavScreen(viewModel , onPost = {
                                backStack.add(PostScreens(it))
                            } , backStack = backStack , onSetting = {
                               backStack.add(SettingsScreen)
                            } , navigateToReport = {contentId , contentType , userId ->
                                backStack.add(ReportScreen(contentId = contentId , contentType = contentType , reportedBy = userId))
                            }){
                                backStack.add(UpdatesScreen)
                            }
                        }
                       entry<PostScreens> { key ->
                           PostNavBackStack(key.type , backStack , onClick = {
                               backStack.clear()
                               backStack.add(BottomNavScreens.BottomScreen)
                           }){
                               Log.d("tag2" , "this is running")
                               backStack.removeLastOrNull()
                           }
                       }
                       entry<BottomNavScreens.ProfileScreen> { key ->
                           Scaffold(modifier = Modifier.fillMaxSize() , topBar = {
                               GenericAppBar {
                                   backStack.removeLastOrNull()
                               }
                           }) { ip ->
                               UserProfileBackStack(userId = key.userId ,padding = ip){ contentId , contentType , userId ->
                                   backStack.add(ReportScreen(contentId = contentId , contentType = contentType , reportedBy = userId))
                               }

                           }
                       }
                        entry<SinglePostScreen>{ key ->
                            val viewModel = koinViewModel<SinglePostViewModel>()
                            val postId = key.postId
                            com.example.singlepost_ui.screens.singlePost.SinglePostScreen(postId = postId , viewModel = viewModel , onProfileClick = {it ->
                                backStack.add(BottomNavScreens.ProfileScreen(it))
                            } , navigateToReport = { contentId , contentType , userId ->
                                backStack.add(ReportScreen(contentType = contentType , contentId = contentId , reportedBy = userId))
                            }) {
                                backStack.removeLastOrNull()
                            }
                        }
                        entry<SettingsScreen>{
                            val viewModel = koinViewModel<SettingsScreenViewModel>()
                            com.example.settings_ui.screens.settings.SettingsScreen(viewModel = viewModel , onBack = {
                                backStack.removeLastOrNull()
                            }) {
                               FirebaseAuth.getInstance().signOut()
                                backStack.clear()
                                backStack.add(SignInScreen)
                            }
                        }
                        entry<UpdatesScreen>{
                            val viewModel = koinViewModel<UpdatesScreenViewModel>()
                            com.example.updates_ui.screens.updates.UpdatesScreen(
                                viewModel = viewModel , navigateToPost = {
                                    backStack.add(SinglePostScreen(it))
                                    backStack.remove(UpdatesScreen)
                                } , navigateToUser = {
                                    backStack.add(BottomNavScreens.ProfileScreen(it))
                                    backStack.remove(UpdatesScreen)
                                }
                            ) {
                                backStack.removeLastOrNull()
                            }
                        }
                      entry<ReportScreen>{ key ->
                          val viewModel = koinViewModel<ReportScreenViewModel>()
                          ReportsScreen(contentType = key.contentType , contentId = key.contentId , reportedBy = key.reportedBy , viewModel = viewModel) {
                              backStack.removeLastOrNull()
                          }
                      }
                    }  , entryDecorators = listOf(
                        rememberSaveableStateHolderNavEntryDecorator(),
                        rememberViewModelStoreNavEntryDecorator()
                    )
                )
            }

        }
    }
}

