package com.example.composables.feed

import androidx.compose.foundation.lazy.LazyListItemInfo
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import com.example.utils.dataModels.Post
import com.example.utils.dtos.PostDTO
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.distinctUntilChangedBy
import kotlinx.coroutines.flow.map

@Composable
fun ObserveVideoVisibility(
    listState : LazyListState,
    posts : List<PostDTO>,
    onVideoVisible : (index : Int , videoPost : PostDTO) -> Unit,
    onNoVideoVisible : () -> Unit
) {
    LaunchedEffect(listState , posts){
        snapshotFlow {
            listState.layoutInfo
        }.map { layoutInfo ->
             layoutInfo.visibleItemsInfo.mapNotNull { info ->
                 val post = posts.getOrNull(info.index)
                 if (post?.contentType == "video") {
                     info
                 } else {
                     null
                 }
             }
                 .maxByOrNull { info ->
                 info.visibleFractionIn(
                     listState.layoutInfo.viewportStartOffset,
                     listState.layoutInfo.viewportEndOffset
                 )
                 }

        }.distinctUntilChangedBy { it?.index }
            .collect { itemInfo ->
                if (itemInfo == null){
                    onNoVideoVisible()
                    return@collect
                }
                itemInfo.let {
                    val index = it.index
                    val post = posts[index]
                    onVideoVisible(index , post)
                }

            }
    }
}

private fun LazyListItemInfo.visibleFractionIn(
    viewportStart : Int , viewportEnd : Int
) : Float{
    val visibleStart = maxOf(offset, viewportStart)
    val visibleEnd = minOf(offset + size, viewportEnd)
    val visibleSize = (visibleEnd - visibleStart).coerceAtLeast(0)
    return visibleSize.toFloat() / size
}