package com.example.utils.generic

import android.content.Context
import android.media.MediaMetadataRetriever
import android.net.Uri

fun getVideoDuration(context : Context, uri : Uri) : Long{
    val retriver = MediaMetadataRetriever()
    return try {
        retriver.setDataSource(context , uri)
      val durationStr = retriver.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)
        durationStr?.toLong() ?: 0
    }
    catch (e : Exception){
        throw e
    }
    finally {
        retriver.release()
    }
}