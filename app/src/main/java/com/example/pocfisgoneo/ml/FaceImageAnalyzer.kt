package com.example.pocfisgoneo.ml

import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageProxy
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

class FaceImageAnalyzer(
    private val faceCounter: FaceCounter,
    private val onBlurChanged: (Boolean) -> Unit
) : ImageAnalysis.Analyzer {

    private val scope = CoroutineScope(Dispatchers.Default + Job())
    private var blurActive = false
    private var consecutiveBlur = 0
    private var consecutiveClear = 0

    override fun analyze(image: ImageProxy) {
        scope.launch {
            val count = faceCounter.countFaces(image)
            if (count >= 2) {
                consecutiveBlur++
                consecutiveClear = 0
            } else {
                consecutiveClear++
                consecutiveBlur = 0
            }

            val shouldBlur = when {
                !blurActive && consecutiveBlur >= 3 -> true
                blurActive && consecutiveClear >= 3 -> false
                else -> blurActive
            }

            if (shouldBlur != blurActive) {
                blurActive = shouldBlur
                onBlurChanged(blurActive)
            }
        }
    }
}
