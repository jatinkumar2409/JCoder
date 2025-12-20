package com.example.utils.postUtils

import android.content.Context
import android.net.Uri
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.util.UnstableApi
import androidx.media3.effect.Presentation
import androidx.media3.effect.ScaleAndRotateTransformation
import androidx.media3.transformer.AudioEncoderSettings
import androidx.media3.transformer.Composition
import androidx.media3.transformer.DefaultEncoderFactory
import androidx.media3.transformer.EditedMediaItem
import androidx.media3.transformer.Effects
import androidx.media3.transformer.ExportException
import androidx.media3.transformer.ExportResult
import androidx.media3.transformer.Transformer
import androidx.media3.transformer.VideoEncoderSettings
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import java.io.File
import kotlin.coroutines.resumeWithException

@androidx.annotation.OptIn(UnstableApi::class)
object VideoCompressor {
   suspend fun compressVideo(
        videoUri : Uri ,
        context : Context
    ) : File = suspendCancellableCoroutine { cont ->
        val encoderFactory = DefaultEncoderFactory.Builder(context)
            .setRequestedVideoEncoderSettings(
                VideoEncoderSettings.Builder()
                    .setBitrate(90_000)
                    .build()
            )
            .setRequestedAudioEncoderSettings(
                AudioEncoderSettings.Builder()
                    .setBitrate(64_000)
                    .build()
            )
            .build()

        val presentation = Presentation.createForHeight(480)
        val effects = Effects(
             emptyList() , listOf(
                 presentation
             )
        )
       val editedMediaItem = EditedMediaItem.Builder(
           MediaItem.fromUri(videoUri)
       ).setEffects(effects).build()

        val outputFile = File(context.cacheDir, "compressed_${System.currentTimeMillis()}.mp4")


           val transformer = Transformer.Builder(context)
               .setEncoderFactory(encoderFactory).addListener(object : Transformer.Listener {
                   override fun onCompleted(composition: Composition, exportResult: ExportResult) {
                       super.onCompleted(composition, exportResult)
                       cont.resume(outputFile) { _, _, _ -> }
                   }

                   override fun onError(
                       composition: Composition,
                       exportResult: ExportResult,
                       exportException: ExportException
                   ) {
                       super.onError(composition, exportResult, exportException)
                       cont.resumeWithException(exportException)
                   }
               }).build()

           transformer.start(
               editedMediaItem, outputFile.absolutePath
           )
           cont.invokeOnCancellation {
               transformer.cancel()
           }

    }
}