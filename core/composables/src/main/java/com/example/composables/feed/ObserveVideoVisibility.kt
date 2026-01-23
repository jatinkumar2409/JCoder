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
    onVideoVisible : (postId : String) -> Unit,
    onNoVideoVisible : () -> Unit
) {
    LaunchedEffect(listState , posts){
        snapshotFlow {
            listState.layoutInfo
        }.map { layoutInfo ->
            val viewportStart = layoutInfo.viewportStartOffset
            val viewportEnd = layoutInfo.viewportEndOffset

            layoutInfo.visibleItemsInfo
                .mapNotNull { info ->
                    val postId = info.key as? String ?: return@mapNotNull null
                    val post = posts.firstOrNull { it.postId == postId }
                        ?: return@mapNotNull null

                    if (post.contentType != "video") return@mapNotNull null

                    val fraction = info.visibleFractionIn(viewportStart, viewportEnd)
                    if (fraction >= 0.7f) postId else null
                }
                .firstOrNull()

        }.distinctUntilChangedBy{ it }
            .collect { postId ->
                if (postId != null) {
                    onVideoVisible(postId)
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