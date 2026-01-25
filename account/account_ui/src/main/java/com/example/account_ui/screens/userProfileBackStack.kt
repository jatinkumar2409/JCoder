package com.example.account_ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay

import com.example.account_ui.screens.profile.ProfileScreenViewModel
import com.example.account_ui.screens.profile.UserFeedViewModel
import com.example.account_ui.screens.profile.UserProfileScreen
import com.example.account_ui.screens.uploads.UserUploadsScreen
import com.example.account_ui.screens.uploads.UserUploadsViewModel
import org.koin.androidx.compose.koinViewModel


@Composable
fun UserProfileBackStack(userId : String , padding : PaddingValues = PaddingValues() , isComingFromHome : Boolean = false ,  onBack : () -> Unit = {} , navigateToReport : (String , String , String) -> Unit){
    BackHandler(isComingFromHome){
        onBack()
    }
    val userProfileBackStack = rememberNavBackStack(UserProfileScreen)
    NavDisplay(modifier = Modifier.fillMaxSize().padding(padding), backStack = userProfileBackStack , entryProvider = entryProvider {
        entry<UserProfileScreen> {
            val viewModel = koinViewModel<ProfileScreenViewModel>()
            val feedViewModel = koinViewModel<UserFeedViewModel>()
            UserProfileScreen(viewModel = viewModel , feedViewModel = feedViewModel , userId = userId , navigateToReport = navigateToReport){
                userProfileBackStack.add(UserUploadsScreen)
            }
    }
        entry<UserUploadsScreen> {
            val viewModel = koinViewModel<UserUploadsViewModel>()
            UserUploadsScreen(viewModel = viewModel)
        }

} ,  entryDecorators = listOf(
        rememberViewModelStoreNavEntryDecorator() ,
        rememberSaveableStateHolderNavEntryDecorator()
    ))
}