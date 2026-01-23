package com.example.updates_ui.screens.updates

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.composables.AppBar.GenericAppBar
import com.example.composables.AppTheme.white
import com.example.composables.utils.LoadingScreen
import com.example.composables.utils.NoInternet
import com.example.composables.utils.getSystemTheme
import com.example.utils.dataModels.Result
import com.example.utils.dataModels.Update
import com.example.utils.generic.toLocalTime

@Composable
fun UpdatesScreen(viewModel: UpdatesScreenViewModel , navigateToPost : (String) -> Unit , navigateToUser : (String) -> Unit  , onBack : () -> Unit) {
    var colorMode by remember {
        mutableStateOf(Color.Unspecified)
    }
    val networkStatus by viewModel.networkStatus.collectAsStateWithLifecycle()
    val updatesState by viewModel.updates.collectAsStateWithLifecycle()
    getSystemTheme {
        colorMode = it
    }
    Scaffold(
        modifier = Modifier.fillMaxSize() , topBar = {
            GenericAppBar {
                onBack()
            }
        }
    ) { ip ->
        if (!networkStatus){
            NoInternet()
        }
        else {
            when (updatesState) {
                is Result.Loading -> LoadingScreen()
                is Result.Failure -> Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = "Something went wrong")
                }

                is Result.Success<List<Update>> -> {
                    val updates = (updatesState as Result.Success<List<Update>>).data
                    PullToRefreshBox(isRefreshing = false, onRefresh = {
                        viewModel.loadUpdates()
                    }) {
                        if(updates.isEmpty()){
                         Box(modifier = Modifier.fillMaxSize() , contentAlignment = Alignment.Center){
                             Text(text = "No Updates")
                         }
                        }
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(ip) , verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            items(items = updates) { item ->
                                UpdateItem(item, background = colorMode) {
                                    if (item.type == "Follow") {
                                        navigateToUser(item.navigationId)
                                    } else {
                                        if (item.navigationId.trim().isNotEmpty()) {
                                            navigateToPost(item.navigationId)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
@Composable
fun UpdateItem(update : Update , background : Color = Color.White , onClick : () -> Unit = {}
) {
    Box(modifier = Modifier.fillMaxWidth().clickable{
        onClick()
    }) {
        Card(modifier = Modifier.fillMaxWidth() , colors = CardDefaults.cardColors(
            containerColor = if (background == white) Color.White else Color.DarkGray
        ) , elevation = CardDefaults.cardElevation(8.dp)) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(text = update.title , modifier = Modifier.padding(horizontal = 8.dp) , fontSize = 18.sp)
                Text(text = update.text , modifier = Modifier.padding( horizontal = 8.dp))
                Row(modifier = Modifier.fillMaxWidth() , horizontalArrangement = Arrangement.End) {
             Text(text = update.createdAt.toLocalTime() , modifier = Modifier.padding(horizontal = 8.dp))
                }
                Spacer(modifier = Modifier.height(4.dp))
            }
        }
    }
}