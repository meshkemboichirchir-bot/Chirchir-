package com.example.util

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import android.webkit.MimeTypeMap
import androidx.core.content.FileProvider
import com.example.R
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.util.UUID

object MediaStorageHelper {

    fun resolveDrawableRes(uri: String): Int? = when (uri) {
        "drawable://img_hero_studio" -> R.drawable.img_hero_studio
        "drawable://img_portfolio_branding" -> R.drawable.img_portfolio_branding
        "drawable://img_portfolio_poster" -> R.drawable.img_portfolio_poster
        "drawable://img_designer_portrait" -> R.drawable.img_designer_portrait
        "drawable://ic_empire_logo" -> R.drawable.ic_empire_logo
        else -> null
    }

    fun toCoilModel(uri: String): Any {
        val resId = resolveDrawableRes(uri)
        if (resId != null) return resId
        val file = File(uri)
        return if (file.exists()) file else uri
    }

    suspend fun copyUriToInternalStorage(
        context: Context,
        uri: Uri,
        prefix: String = "media"
    ): Result<Pair<String, String>> = withContext(Dispatchers.IO) {
        try {
            val resolver = context.contentResolver
            val originalName = getDisplayName(context, uri) ?: "$prefix-${System.currentTimeMillis()}"
            val mimeType = resolver.getType(uri)
            val extFromMime = mimeType?.let { MimeTypeMap.getSingleton().getExtensionFromMimeType(it) }
            val extFromName = originalName.substringAfterLast('.', "").takeIf { it.length in 2..5 }
            val ext = (extFromMime ?: extFromName ?: "jpg").lowercase()

            val dir = File(context.filesDir, "studio_media").apply { mkdirs() }
            val targetFile = File(dir, "${prefix}_${UUID.randomUUID().toString().take(8)}.$ext")

            resolver.openInputStream(uri)?.use { input ->
                targetFile.outputStream().use { output ->
                    input.copyTo(output)
                }
            } ?: return@withContext Result.failure(IllegalStateException("Unable to read selected file."))

            Result.success(targetFile.absolutePath to originalName)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun createCameraPhotoUri(context: Context): Pair<Uri, File> {
        val dir = File(context.cacheDir, "camera").apply { mkdirs() }
        val file = File(dir, "capture_${System.currentTimeMillis()}.jpg")
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )
        return uri to file
    }

    fun getDisplayName(context: Context, uri: Uri): String? {
        if (uri.scheme == "content") {
            context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
                if (cursor.moveToFirst()) {
                    val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    if (idx >= 0) return cursor.getString(idx)
                }
            }
        }
        return uri.path?.substringAfterLast('/')
    }
}
