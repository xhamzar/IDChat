package com.example.media

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.media.MediaPlayer
import android.media.MediaRecorder
import android.net.Uri
import android.os.Build
import android.util.Base64
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream

object MediaUtils {

    fun compressImageUriToDataUri(context: Context, uri: Uri, maxDim: Int = 520): String? {
        return try {
            val stream = context.contentResolver.openInputStream(uri) ?: return null
            val original = BitmapFactory.decodeStream(stream)
            stream.close()
            if (original == null) return null
            compressBitmapToDataUri(original, maxDim)
        } catch (_: Exception) {
            null
        }
    }

    fun compressBitmapToDataUri(bitmap: Bitmap, maxDim: Int = 520): String? {
        return try {
            val width = bitmap.width
            val height = bitmap.height
            val scale = if (width > height) {
                maxDim.toFloat() / width.toFloat()
            } else {
                maxDim.toFloat() / height.toFloat()
            }.coerceAtMost(1f)

            val targetW = (width * scale).toInt().coerceAtLeast(1)
            val targetH = (height * scale).toInt().coerceAtLeast(1)
            val resized = if (scale < 1f) {
                Bitmap.createScaledBitmap(bitmap, targetW, targetH, true)
            } else {
                bitmap
            }

            val baos = ByteArrayOutputStream()
            resized.compress(Bitmap.CompressFormat.JPEG, 62, baos)
            val bytes = baos.toByteArray()
            val encoded = Base64.encodeToString(bytes, Base64.NO_WRAP)
            "data:image/jpeg;base64,$encoded"
        } catch (_: Exception) {
            null
        }
    }

    fun decodeDataUriToBitmap(dataUri: String?): Bitmap? {
        if (dataUri.isNullOrBlank() || !dataUri.startsWith("data:image")) return null
        return try {
            val base64Part = dataUri.substringAfter("base64,", "")
            if (base64Part.isBlank()) return null
            val bytes = Base64.decode(base64Part, Base64.DEFAULT)
            BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
        } catch (_: Exception) {
            null
        }
    }
}

class VoiceAudioController(private val context: Context) {

    private var recorder: MediaRecorder? = null
    private var outputFile: File? = null
    private var startTimeMs: Long = 0L
    private var mediaPlayer: MediaPlayer? = null

    fun startRecording(): Boolean {
        return try {
            stopRecording()
            val file = File(context.cacheDir, "idchat_vn_${System.currentTimeMillis()}.m4a")
            val mr = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                MediaRecorder(context)
            } else {
                @Suppress("DEPRECATION")
                MediaRecorder()
            }
            mr.setAudioSource(MediaRecorder.AudioSource.MIC)
            mr.setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
            mr.setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
            mr.setAudioEncodingBitRate(24000)
            mr.setAudioSamplingRate(16000)
            mr.setOutputFile(file.absolutePath)
            mr.prepare()
            mr.start()
            recorder = mr
            outputFile = file
            startTimeMs = System.currentTimeMillis()
            true
        } catch (_: Exception) {
            recorder = null
            outputFile = null
            false
        }
    }

    fun stopAndEncodeRecording(): Pair<String?, Int> {
        val elapsedSec = (((System.currentTimeMillis() - startTimeMs) / 1000L).toInt()).coerceIn(1, 120)
        return try {
            recorder?.stop()
            recorder?.release()
            recorder = null
            val file = outputFile
            outputFile = null
            if (file != null && file.exists()) {
                val bytes = file.readBytes()
                file.delete()
                if (bytes.isNotEmpty() && bytes.size <= 180_000) {
                    val encoded = Base64.encodeToString(bytes, Base64.NO_WRAP)
                    Pair("data:audio/mp4;base64,$encoded", elapsedSec)
                } else {
                    Pair(null, elapsedSec)
                }
            } else {
                Pair(null, elapsedSec)
            }
        } catch (_: Exception) {
            stopRecording()
            Pair(null, elapsedSec)
        }
    }

    fun stopRecording() {
        try {
            recorder?.stop()
        } catch (_: Exception) {
        }
        try {
            recorder?.release()
        } catch (_: Exception) {
        }
        recorder = null
        outputFile?.delete()
        outputFile = null
    }

    fun playAudioDataUri(dataUri: String?, onComplete: () -> Unit = {}) {
        stopPlayback()
        if (dataUri.isNullOrBlank() || !dataUri.startsWith("data:audio")) return
        try {
            val base64Part = dataUri.substringAfter("base64,", "")
            if (base64Part.isBlank()) return
            val bytes = Base64.decode(base64Part, Base64.DEFAULT)
            val tempFile = File(context.cacheDir, "play_vn_${System.currentTimeMillis()}.m4a")
            FileOutputStream(tempFile).use { it.write(bytes) }
            mediaPlayer = MediaPlayer().apply {
                setDataSource(tempFile.absolutePath)
                prepare()
                setOnCompletionListener {
                    tempFile.delete()
                    onComplete()
                }
                start()
            }
        } catch (_: Exception) {
            stopPlayback()
        }
    }

    fun stopPlayback() {
        try {
            mediaPlayer?.stop()
        } catch (_: Exception) {
        }
        try {
            mediaPlayer?.release()
        } catch (_: Exception) {
        }
        mediaPlayer = null
    }
}
