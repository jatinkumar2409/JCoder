package com.example.jcoder.bottomNav

import android.app.Activity
import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmarks
import androidx.compose.material.icons.filled.ChatBubble
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Subscriptions
import androidx.compose.material.icons.outlined.Bookmarks
import androidx.compose.material.icons.outlined.ChatBubble
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Subscriptions
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarDefaults
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import com.example.account_ui.screens.profile.ProfileScreen
import com.example.account_ui.screens.profile.ProfileScreenViewModel
import com.example.account_ui.screens.profile.UserFeedViewModel
import com.example.chat_ui.screens.chat.ChatScreen
import com.example.composables.AppBar.AppBar
import com.example.composables.utils.getSystemTheme
import com.example.feed_ui.screens.feed.FeedScreen
import com.example.feed_ui.screens.feed.FeedScreenViewModel
import com.example.feed_ui.screens.feed.LikeAndCommentViewModel
import com.example.follow_feed_ui.screens.follow_feed.FollowFeedScreen
import com.example.jcoder.utils.BottomNavScreen
import com.example.saved_ui.screens.save.SavedPostsScreen
import com.example.saved_ui.screens.save.SavedPostsViewModel
import com.example.saved_ui.screens.save.SavedScreenViewModel
import com.example.search_ui.screens.search.CommentViewModel
import com.example.search_ui.screens.search.SearchScreen
import com.example.search_ui.screens.search.SearchScreenViewModel
import org.koin.androidx.compose.koinViewModel

@Composable
fun BottomNavScreen(viewmodel : BottomNavViewModel , onPost : (Int) -> Unit = {} , backStack : NavBackStack<NavKey>) {
    val bottomScreenState by viewmodel.bottomNavState
    val bottomNavBackStack = rememberNavBackStack(bottomScreenState)
  var colorMode by remember {
      mutableStateOf(Color.Unspecified)
  }
    val context = LocalContext.current
    getSystemTheme {
        Log.d("tag1" ,"i am triggering")
        colorMode = it
    }
  val screens = listOf(
      BottomNavScreen(screen = BottomNavScreens.FeedScreen , unselectedIcon = Icons.Outlined.Home , selectedIcon = Icons.Filled.Home ) ,
      BottomNavScreen(screen = BottomNavScreens.SearchScreen , unselectedIcon = Icons.Outlined.Search , selectedIcon = Icons.Filled.Search) ,
      BottomNavScreen(screen = BottomNavScreens.SavePostsScreen , unselectedIcon = Icons.Outlined.Bookmarks , selectedIcon = Icons.Filled.Bookmarks),
      BottomNavScreen(screen = BottomNavScreens.ProfileScreen("user") , unselectedIcon = Icons.Outlined.Person , selectedIcon = Icons.Filled.Person)
  )

    Scaffold(modifier = Modifier.fillMaxSize() , topBar = {
        AppBar(isAdd = true , onAdd = {
            onPost(it)
        })
    } , bottomBar = {
        NavigationBar(windowInsets = NavigationBarDefaults.windowInsets) {
         screens.forEachIndexed { i ,it ->
             NavigationBarItem(
                 selected = bottomScreenState == it.screen ,
  onClick = {
      bottomNavBackStack.add(it.screen)
       viewmodel.changeBottomNavState(it.screen)
      Log.d("tag" , bottomNavBackStack.joinToString(" ,"))
  } ,
                 icon = {
                     Icon(imageVector = if(bottomScreenState == it.screen) it.selectedIcon else it.unselectedIcon ,
                         contentDescription = "screens")
                 }
             )
         }
        }
    }) { ip ->
        NavDisplay(
            modifier = Modifier.fillMaxSize().background(colorMode).padding(ip).clip(shape = RoundedCornerShape(16.dp)),
            backStack = bottomNavBackStack ,
            entryProvider = entryProvider {
                entry<BottomNavScreens.FeedScreen> { key ->
                    val viewmodel = koinViewModel<FeedScreenViewModel>()
                    val feedViewModel = koinViewModel<LikeAndCommentViewModel>()
                    FeedScreen(viewModel = viewmodel , likeViewModel = feedViewModel , onBack = {
                        (context as? Activity)?.finish()
                    }){
                        backStack.add(BottomNavScreens.ProfileScreen(it))
                    }
                }
                entry<BottomNavScreens.SearchScreen> {
                    val viewmodel = koinViewModel<SearchScreenViewModel>()
                    val commentViewModel = koinViewModel<CommentViewModel>()
                    SearchScreen(viewModel = viewmodel , commentViewModel = commentViewModel , onUserClick = {
                    }){}
                }
                entry<BottomNavScreens.SavePostsScreen> {
                    val viewModel = koinViewModel<SavedPostsViewModel>()
                    val savedViewModel = koinViewModel<SavedScreenViewModel>()
                    SavedPostsScreen(viewModel = viewModel , savedViewModel = savedViewModel)
                }
                entry<BottomNavScreens.ProfileScreen> { key ->
                    val viewModel = koinViewModel<ProfileScreenViewModel>()
                    val feedViewModel = koinViewModel<UserFeedViewModel>()
                    ProfileScreen(
                        viewModel = viewModel , feedViewModel = feedViewModel , userId = key.userId
                    )
                }
            } , entryDecorators = listOf(
                rememberViewModelStoreNavEntryDecorator() ,
                rememberSaveableStateHolderNavEntryDecorator()
            )
        )
    }
}