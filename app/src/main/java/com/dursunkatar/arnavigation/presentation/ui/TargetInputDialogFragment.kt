package com.dursunkatar.arnavigation.presentation.ui

import android.app.Dialog
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.DialogFragment
import com.dursunkatar.arnavigation.R
import com.dursunkatar.arnavigation.databinding.DialogTargetInputBinding

class TargetInputDialogFragment : DialogFragment() {

    private var _binding: DialogTargetInputBinding? = null
    private val binding get() = _binding!!

    private var onTargetSet: ((Double, Double) -> Unit)? = null

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        _binding = DialogTargetInputBinding.inflate(layoutInflater)

        return AlertDialog.Builder(requireContext())
            .setTitle(getString(R.string.enter_target_coordinates))
            .setView(binding.root)
            .setPositiveButton(getString(R.string.navigate)) { _, _ ->
                handleSubmit()
            }
            .setNegativeButton(getString(R.string.cancel), null)
            .create()
    }

    private fun handleSubmit() {
        val latText = binding.etLatitude.text?.toString()?.trim() ?: ""
        val lonText = binding.etLongitude.text?.toString()?.trim() ?: ""

        val lat = latText.toDoubleOrNull()
        val lon = lonText.toDoubleOrNull()

        when {
            lat == null -> {
                Toast.makeText(
                    context,
                    getString(R.string.invalid_latitude),
                    Toast.LENGTH_SHORT
                ).show()
            }
            lon == null -> {
                Toast.makeText(
                    context,
                    getString(R.string.invalid_longitude),
                    Toast.LENGTH_SHORT
                ).show()
            }
            lat !in -90.0..90.0 -> {
                Toast.makeText(
                    context,
                    getString(R.string.latitude_range_error),
                    Toast.LENGTH_SHORT
                ).show()
            }
            lon !in -180.0..180.0 -> {
                Toast.makeText(
                    context,
                    getString(R.string.longitude_range_error),
                    Toast.LENGTH_SHORT
                ).show()
            }
            else -> {
                onTargetSet?.invoke(lat, lon)
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    companion object {
        const val TAG = "TargetInputDialogFragment"

        fun newInstance(onTargetSet: (Double, Double) -> Unit): TargetInputDialogFragment {
            return TargetInputDialogFragment().apply {
                this.onTargetSet = onTargetSet
            }
        }
    }
}
