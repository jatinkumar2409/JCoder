package com.example.composables.AppBar

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBackIosNew
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.composables.AppTheme.black
import com.example.composables.AppTheme.primaryColor
import com.example.composables.AppTheme.white
import com.example.composables.utils.getSystemTheme


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppBar(
    modifier: Modifier = Modifier,
    isMain : Boolean = true,
    onAdd : (PostType) -> Unit,
    onBack : () -> Unit = {}
) {
   var colorMode by remember {
       mutableStateOf(Color.Unspecified)
   }
    var expanded by remember {
        mutableStateOf(false)
    }
    getSystemTheme {
        colorMode = it
    }
    TopAppBar(
        title = {
            Text(text = "JCoder")
        } ,
        navigationIcon = {
            if(!isMain){
                IconButton(
                    onClick = {
                        onBack()
                    }
                ) {
                    Icon(imageVector = Icons.Default.ArrowBackIosNew , contentDescription = "Back arrow")
                }
            }
        } ,
        actions = {
            IconButton(
                onClick = {
                     expanded = !expanded
                }
            ) {
                Icon(imageVector = Icons.Default.Add , contentDescription = "Add post")
            }
            PostDropDown(expanded = expanded , onDismiss = {
                expanded = false
            }) {
                onAdd(it)
                expanded = false
            }
            IconButton(
                onClick = {

                }
            ) {
                Icon(imageVector = Icons.Default.Search , contentDescription = "Add post")
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = colorMode,
            titleContentColor = if (colorMode == white) black else white ,
            navigationIconContentColor = if (colorMode == white) black else white
        ) ,
        modifier = modifier
    )
}

@Composable
fun PostDropDown(expanded : Boolean , onDismiss : () -> Unit ,onUpload : (PostType) -> Unit) {
    DropdownMenu(
        expanded = expanded,
        onDismissRequest = {
            onDismiss()
        } , modifier = Modifier.padding(horizontal = 6.dp)
    ){
        DropdownMenuItem(text = {
            Text(text = "Image")
        } , onClick = {
            onUpload(PostType.Image)
        })
        DropdownMenuItem(text = {
            Text(text = "ImageSet")
        } , onClick = {
            onUpload(PostType.ImageSet)
        })
        DropdownMenuItem(text = {
            Text(text = "Video")
        } , onClick = {
        onUpload(PostType.Video)
    })
        DropdownMenuItem(text = {
        Text(text = "Code")
    } , onClick = {
        onUpload(PostType.Code)
    })
    }
}
sealed class PostType{
    object Image : PostType()
    object ImageSet : PostType()
    object Video : PostType()
    object Code: PostType()
}