package com.example.pocfisgoneo.ml

import android.content.Context

interface FaceCounter {
    suspend fun countFaces(image: androidx.camera.core.ImageProxy): Int
}

object FaceCounterFactory {
    fun create(context: Context): FaceCounter {
        return if (isHuaweiHmsAvailable(context)) {
            HmsFaceCounter(context)
        } else {
            MlKitFaceCounter()
        }
    }

    private fun isHuaweiHmsAvailable(context: Context): Boolean {
        return try {
            context.packageManager.getPackageInfo("com.huawei.hwid", 0)
            true
        } catch (e: Exception) {
            false
        }
    }
}
