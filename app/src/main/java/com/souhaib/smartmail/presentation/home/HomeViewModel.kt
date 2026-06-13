package com.souhaib.smartmail.presentation.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.souhaib.smartmail.domain.auth.GoogleAuthClient
import com.souhaib.smartmail.domain.repository.MailRepository
import com.souhaib.smartmail.domain.util.Resource
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val repository: MailRepository,
    private val googleAuthClient: GoogleAuthClient
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState = _uiState.asStateFlow()

    init {
        loadUserData()
        observeLocalDatabase() 
        
        // 💡 تحسين: تشغيل التحديث بعد استقرار المعمارية المحلية لضمان طلب شبكة واحد فقط
        viewModelScope.launch {
            refreshMailsFromBackend()
        }
    }

    private fun loadUserData() {
        val user = googleAuthClient.getSignedInUser()
        if (user != null) {
            _uiState.value = _uiState.value.copy(
                userName = user.username,
                userPhotoUrl = user.profilePictureUrl
            )
        }
    }

    private fun observeLocalDatabase() {
        repository.getSmartMails()
            .distinctUntilChanged() // 👈 سحر التحسين: يمنع إعادة إطلاق الـ Flow إذا كانت البيانات متطابقة هيكلياً أثناء الـ Sync
            .onEach { result ->
                when (result) {
                    is Resource.Loading -> {
                        if (_uiState.value.allMails.isEmpty()) {
                            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
                        }
                    }
                    is Resource.Success -> {
                        val mails = result.data ?: emptyList()
                        _uiState.value = _uiState.value.copy(
                            // نترك حقل الـ isLoading يتحكم فيه طلب الشبكة فقط لمنع التضارب
                            isLoading = if (_uiState.value.allMails.isEmpty()) false else _uiState.value.isLoading,
                            allMails = mails,
                            urgentMails = mails.filter { it.isUrgent },
                            error = null
                        )
                    }
                    is Resource.Error -> {
                        _uiState.value = _uiState.value.copy(
                            isLoading = false,
                            error = result.message ?: "حدث خطأ أثناء قراءة قاعدة البيانات"
                        )
                    }
                }
            }.launchIn(viewModelScope)
    }

    private fun refreshMailsFromBackend() {
        val user = googleAuthClient.getSignedInUser()
        val firebaseUid = user?.userId

        if (!firebaseUid.isNullOrEmpty()) {
            viewModelScope.launch {
                // نتحقق أولاً إن كان النظام في حالة تحميل حالية لمنع تكرار الطلبات (Debounce/Guard)
                if (_uiState.value.isLoading && _uiState.value.allMails.isNotEmpty()) return@launch
                
                _uiState.value = _uiState.value.copy(isLoading = true, error = null)
                repository.syncMailsFromBackend(userId = firebaseUid)
                _uiState.value = _uiState.value.copy(isLoading = false) // إغلاق المؤشر بعد انتهاء الـ Sync بنجاح
            }
        } else {
            _uiState.value = _uiState.value.copy(
                isLoading = false,
                error = "فشل العثور على معرف المستخدم. يرجى إعادة تسجيل الدخول."
            )
        }
    }

    fun onEvent(event: HomeUiEvent) {
        when (event) {
            is HomeUiEvent.RefreshMails -> {
                refreshMailsFromBackend() 
            }
            is HomeUiEvent.OnMailClicked -> {
                _uiState.value = _uiState.value.copy(selectedMail = event.mail)
            }
            is HomeUiEvent.OnDismissMailDetail -> {
                _uiState.value = _uiState.value.copy(selectedMail = null)
            }
            is HomeUiEvent.OnDeleteSwipe -> {
                viewModelScope.launch {
                    repository.deleteMail(event.mailId)
                }
            }
            is HomeUiEvent.OnMagicAiButtonClicked -> {
                _uiState.value = _uiState.value.copy(isMagicMode = !_uiState.value.isMagicMode)
            }
        }
    }
}
