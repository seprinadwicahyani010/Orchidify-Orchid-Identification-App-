package com.example.orchidify.ui

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.FileProvider
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.example.orchidify.R
import com.example.orchidify.databinding.FragmentHomeBinding
import com.example.orchidify.helper.ImageClassifierHelper
import com.yalantis.ucrop.UCrop
import com.yalantis.ucrop.UCropActivity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.tensorflow.lite.support.tensorbuffer.TensorBuffer
import java.io.File

class HomeFragment : Fragment() {
    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!
    private var currentImageUri: Uri? = null
    private var croppedImageUri: Uri? = null

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupButtons()
        setupAnimation()
        initializeUI()
    }

    private fun initializeUI() {
        binding.analyzeButton.apply {
            isEnabled = false
            alpha = 0.6f
        }
    }

    private fun setupAnimation() {
        binding.previewImageView.apply {
            setAnimation(R.raw.imageanim)
            playAnimation()
        }
    }

    private fun setupButtons() {
        binding.apply {
            analyzeButton.setOnClickListener {
                croppedImageUri?.let { uri ->
                    startAnalysis()
                    val helper = ImageClassifierHelper(
                        context = requireContext(),
                        classifierListener = object : ImageClassifierHelper.ClassifierListener {
                            override fun onError(error: String) {
                                activity?.runOnUiThread {
                                    resetUI()
                                    showToast(error)
                                }
                            }

                            override fun onResults(results: TensorBuffer, inferenceTime: Long) {
                                activity?.runOnUiThread {
                                    val intent = Intent(requireContext(), ResultActivity::class.java).apply {
                                        putExtra(ResultActivity.EXTRA_IMAGE_URI, croppedImageUri.toString())
                                        putExtra(ResultActivity.EXTRA_RESULTS, results.floatArray)
                                        putExtra(ResultActivity.EXTRA_INFERENCE_TIME, inferenceTime)
                                    }
                                    startActivity(intent)
                                    resetUI()
                                }
                            }
                        }
                    )
                    viewLifecycleOwner.lifecycleScope.launch(Dispatchers.IO) {
                        helper.classifyStaticImage(uri)
                    }
                } ?: showToast(getString(R.string.empty_image_warning))
            }
            galleryButton.setOnClickListener { startGallery() }
        }
    }

    private fun startAnalysis() {
        binding.apply {
            progressBar.visibility = View.VISIBLE
            analyzeButton.isEnabled = false
            galleryButton.isEnabled = false
        }
    }

    private fun resetUI() {
        binding.apply {
            progressBar.visibility = View.GONE
            analyzeButton.isEnabled = true
            galleryButton.isEnabled = true

            if (croppedImageUri == null) {
                previewImageView.apply {
                    visibility = View.VISIBLE
                    playAnimation()
                }
                selectedImageView.visibility = View.GONE
                infoViewFlipper.displayedChild = 0
                analyzeButton.apply {
                    isEnabled = false
                    alpha = 0.6f
                }
            }
        }
    }

    private fun startGallery() {
        val intent = Intent(requireContext(), CameraActivity::class.java)
        launcherGallery.launch(intent)
    }

    private val launcherGallery = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            result.data?.data?.let { uri ->
                viewLifecycleOwner.lifecycleScope.launch(Dispatchers.IO) {
                    try {
                        val tempFile = File(
                            requireContext().cacheDir,
                            "temp_${System.currentTimeMillis()}.jpg"
                        )
                        requireContext().contentResolver.openInputStream(uri)?.use { input ->
                            tempFile.outputStream().use { output ->
                                input.copyTo(output)
                            }
                        }
                        val tempUri = FileProvider.getUriForFile(
                            requireContext(),
                            "${requireContext().packageName}.provider",
                            tempFile
                        )

                        withContext(Dispatchers.Main) {
                            startUCrop(tempUri)
                        }
                    } catch (e: Exception) {
                        withContext(Dispatchers.Main) {
                            Log.e(TAG, "Error processing gallery image", e)
                            showToast("Error: ${e.message}")
                        }
                    }
                }
            } ?: showToast("Gagal mendapatkan gambar")
        }
    }

    private fun startUCrop(sourceUri: Uri) {
        try {
            // Create unique filename for each crop
            val timestamp = System.currentTimeMillis()
            val destinationUri = Uri.fromFile(File(requireContext().cacheDir, "cropped_${timestamp}.jpg"))

            val uCrop = UCrop.of(sourceUri, destinationUri)
                .withAspectRatio(1f, 1f)
                .withMaxResultSize(384, 384)

            val options = UCrop.Options().apply {
                setCompressionQuality(80)
                setHideBottomControls(false)
                setFreeStyleCropEnabled(false)
                setToolbarColor(resources.getColor(R.color.primary_color, null))
                setStatusBarColor(resources.getColor(R.color.primary_color, null))
                setToolbarWidgetColor(resources.getColor(android.R.color.white, null))
                setActiveControlsWidgetColor(resources.getColor(R.color.primary_color, null))
                // Additional options for better handling
                setShowCropGrid(true)
                setShowCropFrame(true)
                setAllowedGestures(UCropActivity.SCALE, UCropActivity.ROTATE, UCropActivity.ALL)
            }

            uCrop.withOptions(options)
            uCrop.start(requireContext(), this)

        } catch (e: Exception) {
            Log.e(TAG, "Error starting UCrop", e)
            showToast("Error starting image cropper: ${e.message}")
        }
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == UCrop.REQUEST_CROP && resultCode == Activity.RESULT_OK) {
            data?.let {
                croppedImageUri = UCrop.getOutput(it)
                showCroppedImage()
            }
        } else if (resultCode == UCrop.RESULT_ERROR) {
            data?.let {
                val error = UCrop.getError(it)
                Log.e(TAG, "Crop error: ${error?.message}")
                showToast("Error cropping image: ${error?.message}")
            }
        }
    }

    private fun showCroppedImage() {
        croppedImageUri?.let { uri ->
            binding.apply {
                previewImageView.apply {
                    cancelAnimation()
                    visibility = View.GONE
                }
                selectedImageView.apply {
                    setImageURI(null) // Clear the ImageView first
                    setImageURI(uri)  // Set new URI
                    visibility = View.VISIBLE
                }

                infoViewFlipper.displayedChild = 1

                analyzeButton.apply {
                    isEnabled = true
                    alpha = 1f
                }
            }
        }
    }

    private fun showToast(message: String) {
        Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show()
    }

    // Cleanup temporary files
    private fun cleanupTempFiles() {
        viewLifecycleOwner.lifecycleScope.launch(Dispatchers.IO) {
            try {
                requireContext().cacheDir.listFiles()?.forEach { file ->
                    if (file.name.startsWith("temp_") || file.name.startsWith("cropped_")) {
                        file.delete()
                    }
                }
            } catch (e: Exception) {
                Log.e(TAG, "Error cleaning up temp files", e)
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        cleanupTempFiles()
        binding.previewImageView.cancelAnimation()
        _binding = null
    }

    companion object {
        private const val TAG = "HomeFragment"
    }
}