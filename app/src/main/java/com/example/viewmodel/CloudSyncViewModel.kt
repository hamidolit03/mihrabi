package com.example.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.cloud.FirestoreSyncRepository
import com.example.data.cloud.KhatmGroupDoc
import com.example.data.local.*
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

sealed interface CloudUiState<out T> {
    data object Loading : CloudUiState<Nothing>
    data class Success<T>(val data: T) : CloudUiState<T>
    data class Error(val message: String) : CloudUiState<Nothing>
}

class CloudSyncViewModel(
    private val cloudRepo: FirestoreSyncRepository,
    private val dao: MihrabDao,
    private val prefs: PreferencesRepository,
    private val currentUserId: String
) : ViewModel() {

    val khatmGroupsState: StateFlow<CloudUiState<List<KhatmGroupDoc>>> =
        cloudRepo.observeKhatmGroups(currentUserId)
            .map<List<KhatmGroupDoc>, CloudUiState<List<KhatmGroupDoc>>> { CloudUiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val rootError = firestoreError ?: error
                Log.w("CloudSyncVM", "Error observing khatm groups", rootError)
                emit(CloudUiState.Error(rootError.message ?: "تعذر تحميل مجموعات الختم"))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000L),
                initialValue = CloudUiState.Loading
            )

    private val _statusMessage = MutableStateFlow<String?>(null)
    val statusMessage: StateFlow<String?> = _statusMessage.asStateFlow()

    private val _isBusy = MutableStateFlow(false)
    val isBusy: StateFlow<Boolean> = _isBusy.asStateFlow()

    fun clearStatus() {
        _statusMessage.value = null
    }

    fun backupNow(
        settings: UserSettings,
        worshipLogs: List<WorshipLogEntity>,
        bookmarks: List<QuranBookmarkEntity>,
        customAdhkar: List<CustomDhikrEntity>
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = cloudRepo.backupLocalDataToCloud(settings, worshipLogs, bookmarks, customAdhkar)
            _isBusy.value = false
            _statusMessage.value = res.fold(
                onSuccess = { s ->
                    "تم النسخ الاحتياطي بنجاح (${s.syncedWorshipDays} يوم عبادة، ${s.syncedBookmarks} علامة، ${s.syncedCustomAdhkar} ذكر)"
                },
                onFailure = { e -> "تعذر النسخ الاحتياطي: ${e.localizedMessage ?: "خطأ غير متوقع"}" }
            )
        }
    }

    fun restoreNow() {
        viewModelScope.launch {
            _isBusy.value = true
            val res = cloudRepo.restoreCloudDataToLocal(dao, prefs)
            _isBusy.value = false
            _statusMessage.value = res.fold(
                onSuccess = { s ->
                    "تمت الاستعادة بنجاح (${s.syncedWorshipDays} يوم، ${s.syncedBookmarks} علامة، ${s.syncedCustomAdhkar} ذكر)"
                },
                onFailure = { e -> "تعذرت الاستعادة: ${e.localizedMessage ?: "خطأ غير متوقع"}" }
            )
        }
    }

    fun deleteCloudData() {
        viewModelScope.launch {
            _isBusy.value = true
            val res = cloudRepo.deleteAllUserCloudData()
            _isBusy.value = false
            _statusMessage.value = res.fold(
                onSuccess = { "تم حذف بياناتك السحابية بالكامل بنجاح." },
                onFailure = { e -> "تعذر حذف البيانات: ${e.localizedMessage ?: "خطأ"}" }
            )
        }
    }

    fun createKhatmGroup(title: String, description: String) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = cloudRepo.createKhatmGroup(title, description)
            _isBusy.value = false
            _statusMessage.value = res.fold(
                onSuccess = { id -> "تم إنشاء مجموعة الختم بنجاح! رمز الدعوة: $id" },
                onFailure = { e -> "تعذر إنشاء المجموعة: ${e.localizedMessage ?: "خطأ"}" }
            )
        }
    }

    fun joinKhatmGroup(groupId: String) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = cloudRepo.joinKhatmGroupById(groupId)
            _isBusy.value = false
            _statusMessage.value = res.fold(
                onSuccess = { "تم الانضمام إلى مجموعة الختم بنجاح!" },
                onFailure = { e -> "تعذر الانضمام: تحقق من صحة رمز المجموعة (${e.localizedMessage ?: ""})" }
            )
        }
    }

    fun toggleJuz(group: KhatmGroupDoc, juzNumber: Int) {
        viewModelScope.launch {
            val res = cloudRepo.toggleKhatmJuz(group, juzNumber)
            res.onFailure { e ->
                _statusMessage.value = "تعذر تحديث الجزء: ${e.localizedMessage ?: "خطأ"}"
            }
        }
    }

    fun deleteKhatmGroup(groupId: String) {
        viewModelScope.launch {
            val res = cloudRepo.deleteKhatmGroup(groupId)
            _statusMessage.value = res.fold(
                onSuccess = { "تم حذف المجموعة." },
                onFailure = { e -> "تعذر الحذف: ${e.localizedMessage ?: "خطأ"}" }
            )
        }
    }
}
