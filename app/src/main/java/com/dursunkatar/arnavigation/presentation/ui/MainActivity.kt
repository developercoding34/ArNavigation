package com.dursunkatar.arnavigation.presentation.ui

import android.graphics.PixelFormat
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.camera.core.CameraSelector
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.dursunkatar.arnavigation.R
import com.dursunkatar.arnavigation.databinding.ActivityMainBinding
import com.dursunkatar.arnavigation.domain.model.NavigationState
import com.dursunkatar.arnavigation.presentation.renderer.AROverlayRenderer
import com.dursunkatar.arnavigation.presentation.renderer.OverlaySurfaceCallback
import com.dursunkatar.arnavigation.presentation.viewmodel.NavigationViewModel
import com.dursunkatar.arnavigation.util.PermissionHelper
import com.google.ar.core.ArCoreApk
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    private val viewModel: NavigationViewModel by viewModels()

    @Inject
    lateinit var arOverlayRenderer: AROverlayRenderer

    private val permissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val allGranted = permissions.values.all { it }
        viewModel.setPermissionsGranted(allGranted)
        if (allGranted) {
            startCameraPreview()
        } else {
            Toast.makeText(
                this,
                getString(R.string.permission_denied_message),
                Toast.LENGTH_LONG
            ).show()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Apply bottom inset to bottomPanel so button stays above navigation bar on devices
        // with gesture navigation (e.g., Galaxy S24 FE). Base padding = 16dp.
        val basePaddingPx = (16 * resources.displayMetrics.density).toInt()
        ViewCompat.setOnApplyWindowInsetsListener(binding.bottomPanel) { view, insets ->
            val navBarInset = insets.getInsets(WindowInsetsCompat.Type.navigationBars())
            view.setPadding(
                basePaddingPx,
                basePaddingPx,
                basePaddingPx,
                basePaddingPx + navBarInset.bottom
            )
            insets
        }

        setupArOverlaySurface()
        setupClickListeners()
        checkArCoreAvailability()
        checkAndRequestPermissions()
        observeNavigationState()
    }

    private fun setupArOverlaySurface() {
        binding.arOverlaySurface.apply {
            setZOrderOnTop(true)
            holder.setFormat(PixelFormat.TRANSPARENT)
            holder.addCallback(OverlaySurfaceCallback(arOverlayRenderer, this))
        }
    }

    private fun setupClickListeners() {
        binding.btnSetTarget.setOnClickListener {
            PlaceSearchDialogFragment.newInstance { lat, lon, name ->
                viewModel.setTargetLocation(lat, lon)
                binding.tvDistance.text = name
            }.show(supportFragmentManager, PlaceSearchDialogFragment.TAG)
        }
    }

    private fun checkArCoreAvailability() {
        val availability = ArCoreApk.getInstance().checkAvailability(this)
        if (availability.isTransient) {
            // Re-check in a moment — ARCore install may be in progress
        }
        if (!availability.isSupported) {
            Toast.makeText(
                this,
                getString(R.string.arcore_not_supported),
                Toast.LENGTH_LONG
            ).show()
        }
    }

    private fun checkAndRequestPermissions() {
        if (PermissionHelper.hasAllPermissions(this)) {
            viewModel.setPermissionsGranted(true)
            startCameraPreview()
        } else {
            permissionLauncher.launch(PermissionHelper.REQUIRED_PERMISSIONS)
        }
    }

    private fun startCameraPreview() {
        val cameraProviderFuture = ProcessCameraProvider.getInstance(this)
        cameraProviderFuture.addListener({
            val cameraProvider = cameraProviderFuture.get()
            val preview = Preview.Builder().build().also {
                it.setSurfaceProvider(binding.previewView.surfaceProvider)
            }
            val cameraSelector = CameraSelector.DEFAULT_BACK_CAMERA
            try {
                cameraProvider.unbindAll()
                cameraProvider.bindToLifecycle(this, cameraSelector, preview)
            } catch (e: Exception) {
                Toast.makeText(
                    this,
                    getString(R.string.camera_error),
                    Toast.LENGTH_SHORT
                ).show()
            }
        }, ContextCompat.getMainExecutor(this))
    }

    private fun observeNavigationState() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.uiState.collect { state ->
                    arOverlayRenderer.updateState(
                        state.navigationState,
                        viewModel.getFormattedDistance()
                    )

                    binding.tvDistance.text = when (state.navigationState) {
                        is NavigationState.Navigating -> viewModel.getFormattedDistance()
                        is NavigationState.Arrived -> getString(R.string.arrived_message)
                        else -> ""
                    }

                    binding.tvCalibration.visibility = if (
                        state.sensorCalibrationLevel < 2 &&
                        state.navigationState is NavigationState.Navigating
                    ) View.VISIBLE else View.GONE

                    state.errorMessage?.let { message ->
                        Toast.makeText(this@MainActivity, message, Toast.LENGTH_SHORT).show()
                        viewModel.clearError()
                    }
                }
            }
        }
    }
}
