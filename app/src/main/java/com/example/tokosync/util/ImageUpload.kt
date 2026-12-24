package com.example.tokosync.util

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody

/** Mengubah Uri gambar dari perangkat menjadi multipart dengan MIME type yang valid. */
fun Uri.toImagePart(context: Context, fieldName: String = "foto"): MultipartBody.Part? {
    // Mengambil ContentResolver untuk mengakses metadata dan stream file dari Uri
    val resolver = context.contentResolver

    // Mendeteksi MIME type file dalam huruf kecil; kembalikan null jika tidak diketahui
    val mimeType = resolver.getType(this)?.lowercase() ?: return null

    // Daftar tipe gambar yang diperbolehkan untuk diunggah
    val allowedMimeTypes = setOf("image/jpeg", "image/jpg", "image/png", "image/webp")

    // Tolak (kembalikan null) jika MIME type tidak termasuk dalam daftar yang diizinkan
    if (mimeType !in allowedMimeTypes) return null

    // Mengambil nama asli file dari kolom DISPLAY_NAME; fallback ke "product-image.jpg" jika tidak tersedia
    val fileName = resolver.query(this, null, null, null, null)?.use { cursor ->
        val nameIndex = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
        if (cursor.moveToFirst() && nameIndex >= 0) cursor.getString(nameIndex) else null
    } ?: "product-image.jpg"

    // Membaca seluruh isi file menjadi array Byte; stream otomatis ditutup lewat blok `.use`
    val bytes = resolver.openInputStream(this)?.use { it.readBytes() } ?: return null

    // Validasi ukuran file: tolak jika kosong (0 byte) atau melebihi batas maksimal 2 MB (2 * 1024 * 1024 byte)
    if (bytes.isEmpty() || bytes.size > 2 * 1024 * 1024) return null

    // Membungkus byte gambar menjadi RequestBody dengan media type sesuai MIME type file
    val requestBody = bytes.toRequestBody(mimeType.toMediaType())

    // Membuat bagian MultipartBody.Part untuk dikirimkan pada request multipart (default field "foto")
    return MultipartBody.Part.createFormData(fieldName, fileName, requestBody)
}