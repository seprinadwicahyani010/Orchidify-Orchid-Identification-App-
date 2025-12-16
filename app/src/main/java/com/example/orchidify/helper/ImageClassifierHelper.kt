package com.example.orchidify.helper

import android.content.Context
import android.graphics.Bitmap
import android.graphics.ImageDecoder
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import com.example.orchidify.ml.VitBase50
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.tensorflow.lite.DataType
import org.tensorflow.lite.support.tensorbuffer.TensorBuffer
import java.nio.ByteBuffer
import java.nio.ByteOrder

class ImageClassifierHelper(
    private val context: Context,
    private val classifierListener: ClassifierListener?
) {
    private var model: VitBase50? = null
    private val scope = CoroutineScope(Dispatchers.IO + Job())

    init {
        setupModel()
    }

    private fun setupModel() {
        try {
            model = VitBase50.newInstance(context)
        } catch (e: Exception) {
            classifierListener?.onError("Model setup failed: ${e.message}")
        }
    }

    fun classifyStaticImage(imageUri: Uri) {
        scope.launch {
            try {
                val bitmap = withContext(Dispatchers.IO) {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                        ImageDecoder.createSource(context.contentResolver, imageUri)
                            .let { ImageDecoder.decodeBitmap(it) }
                    } else {
                        MediaStore.Images.Media.getBitmap(context.contentResolver, imageUri)
                    }?.copy(Bitmap.Config.ARGB_8888, true)
                }

                bitmap?.let {
                    val scaledBitmap = Bitmap.createScaledBitmap(it, 384, 384, true)
                    val byteBuffer = convertBitmapToByteBuffer(scaledBitmap)

                    val inputFeature0 = TensorBuffer.createFixedSize(intArrayOf(1, 384, 384, 3), DataType.FLOAT32)
                    inputFeature0.loadBuffer(byteBuffer)

                    withContext(Dispatchers.Main) {
                        val startTime = System.currentTimeMillis()
                        val outputs = model!!.process(inputFeature0)
                        val inferenceTime = System.currentTimeMillis() - startTime
                        classifierListener?.onResults(outputs.outputFeature0AsTensorBuffer, inferenceTime)
                    }

                    scaledBitmap.recycle()
                    bitmap.recycle()
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    classifierListener?.onError("Classification failed: ${e.message}")
                }
            }
        }
    }

    private fun convertBitmapToByteBuffer(bitmap: Bitmap): ByteBuffer {
        val byteBuffer = ByteBuffer.allocateDirect(4 * 384 * 384 * 3)
        byteBuffer.order(ByteOrder.nativeOrder())

        val pixels = IntArray(384 * 384)
        bitmap.getPixels(pixels, 0, bitmap.width, 0, 0, bitmap.width, bitmap.height)

        for (pixel in pixels) {
            byteBuffer.putFloat(((pixel shr 16) and 0xFF) / 255.0f)
            byteBuffer.putFloat(((pixel shr 8) and 0xFF) / 255.0f)
            byteBuffer.putFloat((pixel and 0xFF) / 255.0f)
        }
        return byteBuffer
    }

    fun close() {
        model?.close()
        scope.cancel()
    }

    interface ClassifierListener {
        fun onError(error: String)
        fun onResults(results: TensorBuffer, inferenceTime: Long)
    }
}