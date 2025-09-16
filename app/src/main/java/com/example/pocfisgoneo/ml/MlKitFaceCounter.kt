package com.example.pocfisgoneo.ml

import androidx.annotation.OptIn
import androidx.camera.core.ExperimentalGetImage
import androidx.camera.core.ImageProxy
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.face.FaceDetection
import com.google.android.gms.tasks.Tasks

class MlKitFaceCounter : FaceCounter {
    private val detector = FaceDetection.getClient()

    @OptIn(ExperimentalGetImage::class)
    override suspend fun countFaces(image: ImageProxy): Int {
        val mediaImage = image.image ?: return 0
        val inputImage = InputImage.fromMediaImage(mediaImage, image.imageInfo.rotationDegrees)
        val faces = Tasks.await(detector.process(inputImage))
        image.close()
        return faces.size
    }
}
