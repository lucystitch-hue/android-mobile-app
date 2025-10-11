package com.imt.test.ui.ticketMemorial.scanQRCode

import android.graphics.ImageFormat
import android.graphics.Rect
import android.graphics.RectF
import androidx.camera.core.ExperimentalGetImage
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageProxy
import com.google.mlkit.vision.barcode.BarcodeScannerOptions
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.barcode.common.Barcode
import com.google.mlkit.vision.common.InputImage

@ExperimentalGetImage
class QrCodeAnalyzer(
    private val myViewFinderView: MyViewFinderView,
    private val previewViewWidth: Float,
    private val previewViewHeight: Float,
    private val callback: (String?) -> Unit
) : ImageAnalysis.Analyzer {

    private var scaleX = 1F
    private var scaleY = 1F
    override fun analyze(image: ImageProxy) {
        val img = image.image
        if (img != null && image.format == ImageFormat.YUV_420_888) {
            val inputImage = InputImage.fromMediaImage(img, image.imageInfo.rotationDegrees)
            scaleX = previewViewWidth / img.height.toFloat()
            scaleY = previewViewHeight / img.width.toFloat()

            // Process image searching for barcodes
            val options = BarcodeScannerOptions.Builder().setBarcodeFormats(Barcode.FORMAT_QR_CODE).build()

            val scanner = BarcodeScanning.getClient(options)

            scanner.process(inputImage).addOnSuccessListener { barcodes ->
                if (barcodes.isEmpty()) {
                    image.image?.close()
                    image.close()
                    callback.invoke(null)
                    return@addOnSuccessListener
                } else {
                    for (barcode in barcodes) {
                        barcode.boundingBox?.let {
                            val tempRect = adjustBoundingRect(it)
                            if (tempRect.top >= myViewFinderView.top
                                && tempRect.left >= myViewFinderView.left
                                && tempRect.bottom <= myViewFinderView.bottom
                                && tempRect.right <= myViewFinderView.right
                            ) {
                                callback.invoke(barcode.rawValue)
                                return@addOnSuccessListener
                            }
                        }
                    }
                }
            }.addOnCompleteListener {
                image.close()
            }
        }
    }

    private fun translateX(x: Float) = x * scaleX
    private fun translateY(y: Float) = y * scaleY

    private fun adjustBoundingRect(rect: Rect) = RectF(
        translateX(rect.left.toFloat()),
        translateY(rect.top.toFloat()),
        translateX(rect.right.toFloat()),
        translateY(rect.bottom.toFloat())
    )
}