package com.imt.test.ui.ticketMemorial.scanQRCode

import android.content.Context
import android.content.Context.VIBRATOR_SERVICE
import android.graphics.Color
import android.os.*
import android.util.Log
import android.util.Size
import android.view.LayoutInflater
import android.view.View
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.OptIn
import androidx.camera.core.CameraSelector
import androidx.camera.core.ExperimentalGetImage
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.core.content.ContextCompat
import androidx.core.view.isVisible
import androidx.hilt.navigation.fragment.hiltNavGraphViewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.imt.test.R
import com.imt.test.common.ui.BaseFragment
import com.imt.test.common.util.SharedPrefUtils
import com.imt.test.common.util.Utils
import com.imt.test.common.util.navigateSafely
import com.imt.test.data.network.common.Status
import com.imt.test.databinding.FragmentScanQrBinding
import com.imt.test.ui.MainActivity
import com.imt.test.ui.ticketMemorial.resultScanQrCode.ProgressDialog
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors

@AndroidEntryPoint
class ScanQrLeftFragment : BaseFragment<ScanQrViewModel, FragmentScanQrBinding>() {

    override val mViewModel: ScanQrViewModel by hiltNavGraphViewModels(R.id.scanQrLeftFragment)
    private var left = true
    private var leftVal = ""
    private var rightVal = ""
    private var cameraProvider: ProcessCameraProvider? = null
    private lateinit var cameraExecutor: ExecutorService
    private lateinit var imageAnalyzer: ImageAnalysis
    private lateinit var preview: Preview
    private lateinit var vibrator: Vibrator


    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted: Boolean ->
        if (isGranted) {
            // Permission is granted. Continue the action or workflow in your
            // app.
//                zXingScannerView.setResultHandler(this)
//                zXingScannerView.startCamera()
//            startCamera()
        } else {
            // Explain to the user that the feature is unavailable because the
            // feature requires a permission that the user has denied. At the
            // same time, respect the user's decision. Don't link to system
            // settings in an effort to convince the user to change their
            // decision.
            Toast.makeText(
                requireContext(), "Camera permission is required", Toast.LENGTH_SHORT
            ).show()
            findNavController().popBackStack()
        }
    }


    override fun createViewBinding(inflater: LayoutInflater): FragmentScanQrBinding {
        return FragmentScanQrBinding.inflate(inflater)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        mViewModel.setLeft(true)
        cameraExecutor.shutdown()
        mStopCamera()
        (requireActivity() as MainActivity).apply {
            mViewBinding.toolbar.isVisible = true
            mViewBinding.bottomNavigationView.isVisible = true
            window.statusBarColor = resources.getColor(R.color.colorPrimary, null)
        }
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        cameraExecutor = Executors.newSingleThreadExecutor()

        (requireActivity() as MainActivity).apply {
            mViewBinding.toolbar.isVisible = false
            mViewBinding.bottomNavigationView.isVisible = false
            window.statusBarColor = Color.BLACK
        }

        requireActivity().supportFragmentManager.setFragmentResultListener(
            ScanQrCodeGuideDialogFragment.REQUEST_KEY,
            viewLifecycleOwner
        ) { _, bundle ->
            val popupDisappeared = bundle.getBoolean(ScanQrCodeGuideDialogFragment.POPUP_DONE, false)
            if (popupDisappeared) {
                mViewBinding.viewScanQr.visibility = View.VISIBLE
                mViewBinding.tvScanQrCode.visibility = View.VISIBLE
                mViewBinding.toolbar.visibility = View.VISIBLE
                startCamera()
            }
        }

        val isSkipGuide = SharedPrefUtils.getBooleanData(requireContext(), SharedPrefUtils.SKIP_SCAN_QR_GUIDE_DIALOG)
        if (isSkipGuide) {
            mViewBinding.viewScanQr.visibility = View.VISIBLE
            mViewBinding.tvScanQrCode.visibility = View.VISIBLE
            mViewBinding.toolbar.visibility = View.VISIBLE
            startCamera()
        } else {
            mViewBinding.viewScanQr.visibility = View.INVISIBLE
            mViewBinding.tvScanQrCode.visibility = View.INVISIBLE
            ScanQrCodeGuideDialogFragment().show(childFragmentManager, null)
        }

        mViewModel.left.observe(viewLifecycleOwner) {
            if (it) {
                mViewBinding.tvScanQrCode.text = getString(R.string.scan_left_qr_code)
            } else {
                mViewBinding.tvScanQrCode.text = getString(R.string.scan_right_qr_code)
            }
        }

        mViewBinding.toolbar.setNavigationOnClickListener {
            findNavController().popBackStack()
        }

        vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val vibratorManager =
                requireActivity().getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as VibratorManager
            vibratorManager.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            requireActivity().getSystemService(VIBRATOR_SERVICE) as Vibrator
        }
    }

    override fun onResume() {
        super.onResume()
        requestPermissionLauncher.launch(android.Manifest.permission.CAMERA)
    }

    /**
     * This function is responsible for the setup of the camera preview and the image analyzer.
     */
    @OptIn(ExperimentalGetImage::class)
    private fun startCamera() {
        val cameraProviderFuture = ProcessCameraProvider.getInstance(requireContext())

        cameraProviderFuture.addListener({
            cameraProvider = cameraProviderFuture.get()
            // Preview
            preview = Preview.Builder().build().also {
                it.setSurfaceProvider(mViewBinding.previewView.surfaceProvider)
            }

            // Image analyzer
            imageAnalyzer =
                ImageAnalysis.Builder()
                    .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                    .setTargetResolution(Size(1080, 1920))
                    .build().also {
                        it.setAnalyzer(
                            cameraExecutor, QrCodeAnalyzer(
                                mViewBinding.view9,
                                mViewBinding.previewView.width.toFloat(),
                                mViewBinding.previewView.height.toFloat(),
                                ::afterScanCallback
                            )
                        )
                    }

            // Select back camera as a default
//            val cameraSelector = CameraSelector.DEFAULT_BACK_CAMERA

            try {
//                // Unbind use cases before rebinding
//                cameraProvider.unbindAll()
//
//                // Bind use cases to camera
//                cameraProvider.bindToLifecycle(
//                    viewLifecycleOwner, cameraSelector, preview, imageAnalyzer
//                )

                mStopCamera()
                mStartCamera()

            } catch (exc: Exception) {
                exc.printStackTrace()
            }
        }, ContextCompat.getMainExecutor(requireContext()))
    }

    private fun mStartCamera() {
        cameraProvider?.bindToLifecycle(viewLifecycleOwner, CameraSelector.DEFAULT_BACK_CAMERA, preview, imageAnalyzer)
    }

    private fun mStopCamera() {
        cameraProvider?.unbindAll()
    }

    @Suppress("DEPRECATION")
    private fun afterScanCallback(resultString: String?) {
        resultString?.let {
            if (resultString.isNotEmpty()) {
                val isSkipGuide =
                    SharedPrefUtils.getBooleanData(requireContext(), SharedPrefUtils.SKIP_SCAN_QR_GUIDE_DIALOG)
                if (!isSkipGuide) {
                    mViewBinding.tvGuideClick.visibility = View.VISIBLE
                    mViewBinding.imvHand.visibility = View.VISIBLE
                }
                mViewBinding.btnStartScan.isVisible = true
                mViewBinding.btnStartScan.setOnClickListener {
                    lifecycleScope.launch {
                        if (left) {
                            mViewBinding.btnStartScan.visibility = View.INVISIBLE
                            mViewBinding.tvGuideClick.visibility = View.INVISIBLE
                            mViewBinding.imvHand.visibility = View.INVISIBLE
                            leftVal = resultString
                            left = false
                            mStopCamera()
                            vibrator.vibrate(VibrationEffect.createOneShot(500L, VibrationEffect.DEFAULT_AMPLITUDE))
                            delay(500L)
                            mStartCamera()
                            mViewModel.setLeft(false)
                        } else {
                            mViewBinding.btnStartScan.isEnabled = false
                            mStopCamera()
                            mViewBinding.root.removeView(mViewBinding.previewView)
                            vibrator.vibrate(VibrationEffect.createOneShot(500L, VibrationEffect.DEFAULT_AMPLITUDE))
                            delay(500L)
                            rightVal = resultString
                            val userId = Utils.getUserId(mContext)
                            val progressDialog = ProgressDialog()
                            progressDialog.isCancelable = false
                            mViewModel.registBakenImage(userId, leftVal + rightVal)
                                .observe(viewLifecycleOwner) { data ->
                                    when (data.status) {
                                        Status.LOADING -> {
                                            progressDialog.show(childFragmentManager, "null")
                                        }

                                        Status.ERROR -> {
                                            progressDialog.dismiss()
                                            ScanQrCodeErrorDialogFragment().show(childFragmentManager, "null")
                                        }

                                        Status.SUCCESS -> {
                                            progressDialog.dismiss()
                                            if (data.data != null) {
                                                try {
                                                    if (data.data.memorialId.isNullOrEmpty() || data.data.image.isNullOrEmpty()) {
                                                        ScanQrCodeErrorDialogFragment().show(
                                                            childFragmentManager,
                                                            "null"
                                                        )
                                                    } else {
                                                        findNavController().navigateSafely(ScanQrLeftFragmentDirections.actionScanQrLeftFragmentToResultScanQrCodeFragment())
                                                    }
                                                } catch (_: Exception) {
                                                }
                                            } else {
                                                ScanQrCodeErrorDialogFragment().show(childFragmentManager, "null")
                                            }
                                        }
                                    }
                                }
                        }
                    }
                }
            } else {
                mViewBinding.btnStartScan.visibility = View.INVISIBLE
                mViewBinding.tvGuideClick.visibility = View.INVISIBLE
                mViewBinding.imvHand.visibility = View.INVISIBLE
            }
        } ?: run {
            mViewBinding.btnStartScan.visibility = View.INVISIBLE
            mViewBinding.tvGuideClick.visibility = View.INVISIBLE
            mViewBinding.imvHand.visibility = View.INVISIBLE
        }
        Log.d("ScanQrLeftFragment", resultString.toString())
    }
}