package com.dursunkatar.arnavigation.presentation.ui

import android.app.Dialog
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.util.Log
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.DialogFragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.DividerItemDecoration
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.dursunkatar.arnavigation.R
import com.dursunkatar.arnavigation.data.remote.NominatimResult
import com.dursunkatar.arnavigation.data.remote.PlaceSearchRepository
import com.dursunkatar.arnavigation.databinding.DialogPlaceSearchBinding
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import javax.inject.Inject

@AndroidEntryPoint
class PlaceSearchDialogFragment : DialogFragment() {

    private var _binding: DialogPlaceSearchBinding? = null
    private val binding get() = _binding!!

    @Inject
    lateinit var placeSearchRepository: PlaceSearchRepository

    private var onPlaceSelected: ((Double, Double, String) -> Unit)? = null
    private var searchJob: Job? = null
    private val results = mutableListOf<NominatimResult>()
    private lateinit var adapter: PlaceResultAdapter

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        _binding = DialogPlaceSearchBinding.inflate(layoutInflater)

        adapter = PlaceResultAdapter(results) { result ->
            val lat = result.lat.toDoubleOrNull() ?: return@PlaceResultAdapter
            val lon = result.lon.toDoubleOrNull() ?: return@PlaceResultAdapter
            onPlaceSelected?.invoke(lat, lon, result.display_name)
            dismiss()
        }

        binding.rvResults.apply {
            layoutManager = LinearLayoutManager(context)
            this.adapter = this@PlaceSearchDialogFragment.adapter
            addItemDecoration(DividerItemDecoration(context, DividerItemDecoration.VERTICAL))
        }

        binding.etSearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable?) {
                val query = s?.toString()?.trim() ?: ""
                if (query.length >= 3) {
                    searchWithDebounce(query)
                } else {
                    results.clear()
                    adapter.notifyDataSetChanged()
                }
            }
        })

        return AlertDialog.Builder(requireContext())
            .setTitle(getString(R.string.search_destination))
            .setView(binding.root)
            .setNegativeButton(getString(R.string.cancel), null)
            .create()
    }

    private fun searchWithDebounce(query: String) {
        searchJob?.cancel()
        searchJob = lifecycleScope.launch {
            delay(DEBOUNCE_MS)
            binding.progressBar.visibility = View.VISIBLE
            binding.tvError.visibility = View.GONE

            placeSearchRepository.searchPlaces(query)
                .onSuccess { newResults ->
                    binding.progressBar.visibility = View.GONE
                    results.clear()
                    results.addAll(newResults)
                    adapter.notifyDataSetChanged()
                    if (newResults.isEmpty()) {
                        binding.tvError.text = getString(R.string.no_results_found)
                        binding.tvError.visibility = View.VISIBLE
                    }
                }
                .onFailure { throwable ->
                    binding.progressBar.visibility = View.GONE
                    binding.tvError.text = getString(R.string.search_error)
                    binding.tvError.visibility = View.VISIBLE
                    writeErrorToFile(throwable)
                }
        }
    }

    /**
     * Writes a detailed error report to the app's external files directory so it can be
     * retrieved via ADB or a file manager without any storage permission on Android 10+.
     * Path: /sdcard/Android/data/com.dursunkatar.arnavigation/files/ar_search_error.txt
     */
    private fun writeErrorToFile(throwable: Throwable) {
        try {
            val timestamp = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
                .format(Date())
            val fullErrorText = buildString {
                appendLine("Time: $timestamp")
                appendLine("Exception class: ${throwable.javaClass.name}")
                appendLine("Message: ${throwable.message}")
                appendLine("Cause: ${throwable.cause}")
                appendLine("Stack trace:")
                appendLine(throwable.stackTraceToString())
                appendLine("---")
                appendLine("PlaceSearchRepository.lastError:")
                appendLine(PlaceSearchRepository.lastError)
            }

            val dir = requireContext().getExternalFilesDir(null)
            if (dir != null) {
                val logFile = File(dir, "ar_search_error.txt")
                logFile.writeText(fullErrorText)
                Log.i(TAG_FILE, "Error log written to: ${logFile.absolutePath}")
            } else {
                Log.w(TAG_FILE, "getExternalFilesDir returned null; cannot write error log")
            }

            // Show the first 100 chars of the error as a Toast for immediate on-device feedback
            val preview = throwable.javaClass.simpleName + ": " +
                (throwable.message ?: "null")
            Toast.makeText(
                requireContext(),
                preview.take(TOAST_MAX_CHARS),
                Toast.LENGTH_LONG
            ).show()
        } catch (ioEx: Exception) {
            Log.e(TAG_FILE, "Failed to write error log file", ioEx)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        searchJob?.cancel()
        _binding = null
    }

    companion object {
        const val TAG = "PlaceSearchDialogFragment"
        private const val TAG_FILE = "PlaceSearchFileLog"
        private const val DEBOUNCE_MS = 500L
        private const val TOAST_MAX_CHARS = 100

        fun newInstance(
            onPlaceSelected: (Double, Double, String) -> Unit
        ): PlaceSearchDialogFragment {
            return PlaceSearchDialogFragment().apply {
                this.onPlaceSelected = onPlaceSelected
            }
        }
    }
}

class PlaceResultAdapter(
    private val items: List<NominatimResult>,
    private val onClick: (NominatimResult) -> Unit
) : RecyclerView.Adapter<PlaceResultAdapter.ViewHolder>() {

    class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvPlaceName: TextView = itemView.findViewById(R.id.tvPlaceName)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = android.view.LayoutInflater.from(parent.context)
            .inflate(R.layout.item_place_result, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = items[position]
        holder.tvPlaceName.text = item.display_name
        holder.itemView.setOnClickListener { onClick(item) }
    }

    override fun getItemCount() = items.size
}
