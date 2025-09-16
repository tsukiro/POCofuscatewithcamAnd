package com.example.pocfisgoneo.ml

import android.content.Context
import androidx.annotation.OptIn
import androidx.camera.core.ExperimentalGetImage
import androidx.camera.core.ImageProxy
import com.huawei.hms.mlsdk.common.MLApplication
import com.huawei.hms.mlsdk.common.MLFrame
import com.huawei.hms.mlsdk.face.MLFaceAnalyzer
import com.huawei.hms.mlsdk.face.MLFaceAnalyzerSetting
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import androidx.core.util.size

class HmsFaceCounter(context: Context) : FaceCounter {
    private val analyzer: MLFaceAnalyzer

    init {
        val setting = MLFaceAnalyzerSetting.Factory()
            .setFeatureType(MLFaceAnalyzerSetting.TYPE_FEATURES)
            .setPerformanceType(MLFaceAnalyzerSetting.TYPE_SPEED)
            .create()
        analyzer = MLFaceAnalyzer.create(MLApplication.getInstance(), setting)
    }

    @OptIn(ExperimentalGetImage::class)
    override suspend fun countFaces(image: ImageProxy): Int = withContext(Dispatchers.Default) {
        val mediaImage = image.image ?: return@withContext 0
        val mlFrame = MLFrame.fromMediaImage(mediaImage, image.imageInfo.rotationDegrees)
        val faces = analyzer.analyseFrame(mlFrame)
        image.close()
        faces?.size ?: 0 // Cambiar .size() por .size
    }
}
