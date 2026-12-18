package com.alibd.jobmate

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import java.io.ByteArrayOutputStream
import java.io.File

object ProfileMediaStore {
    data class SavedMedia(val path: String, val bytes: Long, val width: Int, val height: Int)

    fun save(context: Context, uri: Uri, type: String): SavedMedia {
        val photo = type == "photo"
        val targetWidth = if (photo) 300 else 300
        val targetHeight = if (photo) 300 else 80
        val maxBytes = if (photo) 100 * 1024 else 50 * 1024

        val source = context.contentResolver.openInputStream(uri)?.use {
            BitmapFactory.decodeStream(it)
        } ?: throw IllegalArgumentException("ছবিটি পড়া যাচ্ছে না")

        val scaled = Bitmap.createScaledBitmap(source, targetWidth, targetHeight, true)
        if (scaled !== source) source.recycle()

        var quality = 92
        var bytes: ByteArray
        do {
            val output = ByteArrayOutputStream()
            scaled.compress(Bitmap.CompressFormat.JPEG, quality, output)
            bytes = output.toByteArray()
            quality -= 5
        } while (bytes.size > maxBytes && quality >= 5)

        if (bytes.size > maxBytes) {
            scaled.recycle()
            throw IllegalArgumentException("নির্ধারিত ফাইল সাইজের নিচে আনা যায়নি। অন্য ছবি দিন।")
        }

        val file = File(context.filesDir, if (photo) "profile_photo.jpg" else "profile_signature.jpg")
        file.writeBytes(bytes)
        context.getSharedPreferences("profile_media", Context.MODE_PRIVATE).edit()
            .putString("${type}_path", file.absolutePath)
            .putLong("${type}_bytes", bytes.size.toLong())
            .apply()
        scaled.recycle()
        BackupScheduler.enqueueNow(context)
        return SavedMedia(file.absolutePath, bytes.size.toLong(), targetWidth, targetHeight)
    }


    fun saveBitmap(context: Context, bitmap: Bitmap, type: String): SavedMedia {
        val photo = type == "photo"
        val targetWidth = 300
        val targetHeight = if (photo) 300 else 80
        val maxBytes = if (photo) 100 * 1024 else 50 * 1024
        val scaled = Bitmap.createScaledBitmap(bitmap, targetWidth, targetHeight, true)
        var quality = 92
        var bytes: ByteArray
        do {
            val output = ByteArrayOutputStream()
            scaled.compress(Bitmap.CompressFormat.JPEG, quality, output)
            bytes = output.toByteArray()
            quality -= 5
        } while (bytes.size > maxBytes && quality >= 5)
        if (bytes.size > maxBytes) {
            if (scaled !== bitmap) scaled.recycle()
            throw IllegalArgumentException("নির্ধারিত ফাইল সাইজের নিচে আনা যায়নি। অন্য ছবি দিন।")
        }
        val file = File(context.filesDir, if (photo) "profile_photo.jpg" else "profile_signature.jpg")
        file.writeBytes(bytes)
        context.getSharedPreferences("profile_media", Context.MODE_PRIVATE).edit()
            .putString("${type}_path", file.absolutePath)
            .putLong("${type}_bytes", bytes.size.toLong())
            .apply()
        if (scaled !== bitmap) scaled.recycle()
        BackupScheduler.enqueueNow(context)
        return SavedMedia(file.absolutePath, bytes.size.toLong(), targetWidth, targetHeight)
    }

    fun path(context: Context, type: String): String? =
        context.getSharedPreferences("profile_media", Context.MODE_PRIVATE)
            .getString("${type}_path", null)?.takeIf { File(it).exists() }

    fun bytes(context: Context, type: String): Long =
        context.getSharedPreferences("profile_media", Context.MODE_PRIVATE)
            .getLong("${type}_bytes", 0L)

    fun remove(context: Context, type: String) {
        path(context, type)?.let { File(it).delete() }
        context.getSharedPreferences("profile_media", Context.MODE_PRIVATE).edit()
            .remove("${type}_path").remove("${type}_bytes").apply()
        BackupScheduler.enqueueNow(context)
    }
}