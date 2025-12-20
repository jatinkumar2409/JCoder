package com.example.utils.postUtils

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.core.graphics.BitmapCompat
import com.iceteck.silicompressorr.SiliCompressor
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

object ImageCompresser{
  private  suspend fun compressImage(
        context: Context ,
        imageUri : Uri
    ) : File = withContext(Dispatchers.IO) {
            val sizeOptions = BitmapFactory.Options().apply {
                inJustDecodeBounds = true
            }
            context.contentResolver.openInputStream(imageUri)?.use { stream ->
                BitmapFactory.decodeStream(stream , null , sizeOptions)
            }
            val scaleFactor = maxOf(1 , sizeOptions.outWidth/1080)

            val decodeOptions = BitmapFactory.Options().apply {
                inSampleSize = scaleFactor
                inPreferredConfig = Bitmap.Config.RGB_565
            }

            val bitmap = context.contentResolver.openInputStream(imageUri)?.use { stream ->
                BitmapFactory.decodeStream(stream , null , decodeOptions)
            } ?: throw Exception("Image decode failed")

            val compressedFile = File(context.cacheDir , "compressed_${System.currentTimeMillis()}.jpg")

        compressedFile.outputStream().use { outputStream ->
        bitmap.compress(Bitmap.CompressFormat.JPEG , 80 , outputStream)
        }

           bitmap.recycle()
            compressedFile
        }
    suspend fun compressImages(
        context: Context , uris : List<Uri>
    ) : List<File> = withContext(Dispatchers.IO){
        uris.map { uri ->
            compressImage(context , uri) }
    }
    }
