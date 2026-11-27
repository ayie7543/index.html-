package com.example.sgss360.ui.viewmodel

import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.sgss360.data.AppMeta
import com.example.sgss360.data.FileImportParser
import com.example.sgss360.data.FloatRecord
import com.example.sgss360.data.FloatRepository
import com.example.sgss360.data.ImportMode
import com.example.sgss360.data.RecordFilter
import com.example.sgss360.data.ReportExporter
import com.example.sgss360.ocr.OcrProcessor
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.Locale

data class ToastEvent(
    val message: String,
    val isError: Boolean = false
)

data class OcrBannerState(
    val visible: Boolean = false,
    val summary: String = "",
    val matchedIds: Set<String> = emptySet()
)

data class UploadStatus(
    val message: String,
    val isError: Boolean = false,
    val isLoading: Boolean = false
)

data class SgssUiState(
    val allRecords: List<FloatRecord> = emptyList(),
    val filteredRecords: List<FloatRecord> = emptyList(),
    val totalCount: Int = 0,
    val verifiedCount: Int = 0,
    val unverifiedCount: Int = 0,
    val percent: Int = 0,
    val searchQuery: String = "",
    val currentFilter: RecordFilter = RecordFilter.ALL,
    val meta: AppMeta = AppMeta(),
    val isDarkTheme: Boolean = true,
    val ocrBanner: OcrBannerState = OcrBannerState(),
    val isOcrProcessing: Boolean = false,
    val ocrProgressMessage: String = "",
    val uploadStatus: UploadStatus? = null
)

class SgssViewModel(
    private val repository: FloatRepository
) : ViewModel() {

    private val searchQuery = MutableStateFlow("")
    private val currentFilter = MutableStateFlow(RecordFilter.ALL)
    private val ocrBanner = MutableStateFlow(OcrBannerState())
    private val isOcrProcessing = MutableStateFlow(false)
    private val ocrProgressMessage = MutableStateFlow("")
    private val uploadStatus = MutableStateFlow<UploadStatus?>(null)

    private val _toastEvents = MutableSharedFlow<ToastEvent>()
    val toastEvents: SharedFlow<ToastEvent> = _toastEvents.asSharedFlow()

    val uiState: StateFlow<SgssUiState> = combine(
        repository.records,
        repository.appMeta,
        repository.isDarkTheme,
        searchQuery,
        currentFilter,
        ocrBanner,
        isOcrProcessing,
        ocrProgressMessage,
        uploadStatus
    ) { values ->
        @Suppress("UNCHECKED_CAST")
        val records = values[0] as List<FloatRecord>
        val meta = values[1] as AppMeta
        val isDark = values[2] as Boolean
        val query = values[3] as String
        val filter = values[4] as RecordFilter
        val banner = values[5] as OcrBannerState
        val ocrLoading = values[6] as Boolean
        val ocrMsg = values[7] as String
        val upload = values[8] as UploadStatus?

        val q = query.trim().lowercase(Locale.ROOT)
        val filtered = records.filter { rec ->
            val matchesFilter = when (filter) {
                RecordFilter.ALL -> true
                RecordFilter.VERIFIED -> rec.verified
                RecordFilter.UNVERIFIED -> !rec.verified
            }
            if (!matchesFilter) return@filter false
            if (q.isEmpty()) return@filter true

            rec.customerId.lowercase(Locale.ROOT).contains(q) ||
                rec.locationId.lowercase(Locale.ROOT).contains(q) ||
                rec.locationName.lowercase(Locale.ROOT).contains(q) ||
                rec.no.toString().contains(q)
        }

        val total = records.size
        val verified = records.count { it.verified }
        val unverified = total - verified
        val pct = if (total > 0) ((verified.toFloat() / total) * 100f).toInt() else 0

        SgssUiState(
            allRecords = records,
            filteredRecords = filtered,
            totalCount = total,
            verifiedCount = verified,
            unverifiedCount = unverified,
            percent = pct,
            searchQuery = query,
            currentFilter = filter,
            meta = meta,
            isDarkTheme = isDark,
            ocrBanner = banner,
            isOcrProcessing = ocrLoading,
            ocrProgressMessage = ocrMsg,
            uploadStatus = upload
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = SgssUiState()
    )

    init {
        viewModelScope.launch {
            repository.ensureSeeded()
        }
    }

    fun toggleTheme() {
        viewModelScope.launch {
            repository.setDarkTheme(!uiState.value.isDarkTheme)
        }
    }

    fun updateSearchQuery(query: String) {
        searchQuery.value = query
    }

    fun clearSearch() {
        searchQuery.value = ""
    }

    fun setFilter(filter: RecordFilter) {
        currentFilter.value = filter
    }

    fun toggleVerify(id: String) {
        viewModelScope.launch {
            val updated = repository.toggleVerify(id)
            if (updated != null && updated.verified) {
                _toastEvents.emit(
                    ToastEvent("Disahkan BETUL: ${updated.customerId} (${updated.locationId})")
                )
            }
        }
    }

    fun saveRecord(
        existingId: String?,
        no: Int,
        bank: String,
        customerId: String,
        locationId: String,
        locationName: String
    ) {
        viewModelScope.launch {
            val isUpdate = repository.saveRecord(
                existingId = existingId,
                no = no,
                bank = bank,
                customerId = customerId,
                locationId = locationId,
                locationName = locationName
            )
            _toastEvents.emit(
                ToastEvent(if (isUpdate) "Rekod berjaya dikemas kini" else "Rekod baru berjaya ditambah")
            )
        }
    }

    fun deleteRecord(id: String) {
        viewModelScope.launch {
            repository.deleteRecord(id)
            _toastEvents.emit(ToastEvent("Rekod telah dipadam"))
        }
    }

    fun dismissOcrBanner() {
        ocrBanner.value = OcrBannerState()
    }

    fun clearUploadStatus() {
        uploadStatus.value = null
    }

    fun processBitmapOcr(bitmap: Bitmap, rotationDegrees: Int = 0, onFinished: () -> Unit) {
        viewModelScope.launch {
            isOcrProcessing.value = true
            ocrProgressMessage.value = "Mengimbas teks daripada gambar..."
            try {
                val rawText = OcrProcessor.recognizeFromBitmap(bitmap, rotationDegrees)
                handleOcrText(rawText)
                onFinished()
            } catch (e: Exception) {
                ocrProgressMessage.value = "Gagal membaca gambar. Cuba gambar yang lebih jelas."
                _toastEvents.emit(ToastEvent("Ralat semasa imbasan OCR", isError = true))
            } finally {
                isOcrProcessing.value = false
            }
        }
    }

    fun processUriOcr(context: Context, uri: Uri, onFinished: () -> Unit) {
        viewModelScope.launch {
            isOcrProcessing.value = true
            ocrProgressMessage.value = "Memulakan enjin OCR..."
            try {
                val rawText = OcrProcessor.recognizeFromUri(context, uri)
                handleOcrText(rawText)
                onFinished()
            } catch (e: Exception) {
                ocrProgressMessage.value = "Gagal membaca gambar. Cuba gambar yang lebih jelas."
                _toastEvents.emit(ToastEvent("Ralat semasa imbasan OCR", isError = true))
            } finally {
                isOcrProcessing.value = false
            }
        }
    }

    private suspend fun handleOcrText(rawText: String) {
        val result = repository.matchOcrTextAndAutoVerify(rawText)
        val trimmed = rawText.replace("\n", " ").trim()
        if (result.matchedIds.isNotEmpty()) {
            val preview = trimmed.take(60)
            ocrBanner.value = OcrBannerState(
                visible = true,
                summary = "Berjaya padan ${result.matchedIds.size} lokasi. (${result.autoVerifiedCount} ditanda BETUL). Teks: \"$preview...\"",
                matchedIds = result.matchedIds
            )
            searchQuery.value = ""
            currentFilter.value = RecordFilter.ALL
            _toastEvents.emit(
                ToastEvent("${result.matchedIds.size} lokasi dipadankan & ditanda BETUL!")
            )
        } else {
            val preview = trimmed.take(100).ifEmpty { "(tiada teks dikesan)" }
            ocrBanner.value = OcrBannerState(
                visible = true,
                summary = "Tiada padanan ditemui. Teks: \"$preview\"",
                matchedIds = emptySet()
            )
            _toastEvents.emit(
                ToastEvent("Tiada padanan. Pastikan gambar jelas.", isError = true)
            )
        }
    }

    fun importDailyFile(context: Context, uri: Uri, mode: ImportMode, onSuccessDismiss: () -> Unit) {
        viewModelScope.launch {
            uploadStatus.value = UploadStatus("Memproses fail...", isLoading = true)
            try {
                val parsed = FileImportParser.parseUri(context, uri)
                val count = repository.importRecords(parsed.records, mode, parsed.fileName)
                ocrBanner.value = OcrBannerState()
                uploadStatus.value = UploadStatus(
                    message = "Berjaya memuatkan $count rekod daripada ${parsed.fileName}!",
                    isError = false,
                    isLoading = false
                )
                _toastEvents.emit(ToastEvent("$count rekod harian dimuatkan!"))
                onSuccessDismiss()
            } catch (e: Exception) {
                uploadStatus.value = UploadStatus(
                    message = "Ralat: ${e.message ?: "Gagal membaca fail."}",
                    isError = true,
                    isLoading = false
                )
            }
        }
    }

    fun exportCsvToUri(context: Context, uri: Uri) {
        viewModelScope.launch {
            try {
                val csv = ReportExporter.generateCsvContent(uiState.value.allRecords)
                ReportExporter.writeToUri(context, uri, csv)
                _toastEvents.emit(ToastEvent("Laporan CSV disimpan"))
            } catch (e: Exception) {
                _toastEvents.emit(ToastEvent("Gagal menyimpan laporan CSV", isError = true))
            }
        }
    }

    fun exportJsonToUri(context: Context, uri: Uri) {
        viewModelScope.launch {
            try {
                val json = ReportExporter.generateJsonBackup(uiState.value.allRecords)
                ReportExporter.writeToUri(context, uri, json)
                _toastEvents.emit(ToastEvent("Fail sandaran JSON disimpan"))
            } catch (e: Exception) {
                _toastEvents.emit(ToastEvent("Gagal menyimpan sandaran JSON", isError = true))
            }
        }
    }

    fun shareCsvReport(context: Context) {
        viewModelScope.launch {
            try {
                val intent = ReportExporter.createShareCsvIntent(context, uiState.value.allRecords)
                context.startActivity(intent)
            } catch (e: Exception) {
                _toastEvents.emit(ToastEvent("Gagal berkongsi fail.", isError = true))
            }
        }
    }

    fun resetAllVerifications() {
        viewModelScope.launch {
            repository.resetAllVerifications()
            ocrBanner.value = OcrBannerState()
            _toastEvents.emit(ToastEvent("Semua tanda betul telah direset"))
        }
    }

    fun restoreDefaultMasterList() {
        viewModelScope.launch {
            repository.restoreDefaultMasterList()
            ocrBanner.value = OcrBannerState()
            searchQuery.value = ""
            currentFilter.value = RecordFilter.ALL
            _toastEvents.emit(ToastEvent("168 rekod asal berjaya dipulihkan"))
        }
    }

    class Factory(private val repository: FloatRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return SgssViewModel(repository) as T
        }
    }
}
