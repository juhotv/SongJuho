package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.ProfileEntity
import com.example.data.ProfileRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/**
 * 화면에 필요한 상태(저장된 전체 목록, 현재 선택된 프로필, 로딩 여부)를 묶어 놓은 데이터 클래스입니다.
 */
data class ProfileUiState(
  val profiles: List<ProfileEntity> = emptyList(),
  val selectedProfile: ProfileEntity? = null,
  val isLoading: Boolean = true,
)

/**
 * 5. ViewModel:
 * Repository를 통해 DB 작업을 실행하고, Compose UI가 관찰할 수 있는 StateFlow 상태를 제공합니다.
 */
class ProfileViewModel(private val repository: ProfileRepository) : ViewModel() {

  private val selectedProfileId = MutableStateFlow<Int?>(null)

  val uiState: StateFlow<ProfileUiState> =
    combine(repository.allProfiles, selectedProfileId) { profiles, selectedId ->
        val current = profiles.find { it.id == selectedId } ?: profiles.firstOrNull()
        ProfileUiState(
          profiles = profiles,
          selectedProfile = current,
          isLoading = false,
        )
      }
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = ProfileUiState(),
      )

  fun selectProfile(profileId: Int) {
    selectedProfileId.value = profileId
  }

  fun saveProfile(
    name: String,
    department: String,
    interests: String,
    dream: String,
  ) {
    viewModelScope.launch {
      val newId =
        repository.insert(
          ProfileEntity(
            name = name.trim(),
            department = department.trim(),
            interests = interests.trim(),
            dream = dream.trim(),
          )
        )
      selectedProfileId.value = newId.toInt()
    }
  }

  fun updateProfile(
    existing: ProfileEntity,
    name: String,
    department: String,
    interests: String,
    dream: String,
  ) {
    viewModelScope.launch {
      repository.update(
        existing.copy(
          name = name.trim(),
          department = department.trim(),
          interests = interests.trim(),
          dream = dream.trim(),
        )
      )
    }
  }

  fun deleteProfile(profile: ProfileEntity) {
    viewModelScope.launch {
      repository.delete(profile)
      if (selectedProfileId.value == profile.id) {
        selectedProfileId.value = null
      }
    }
  }
}

class ProfileViewModelFactory(private val repository: ProfileRepository) :
  ViewModelProvider.Factory {
  @Suppress("UNCHECKED_CAST")
  override fun <T : ViewModel> create(modelClass: Class<T>): T {
    if (modelClass.isAssignableFrom(ProfileViewModel::class.java)) {
      return ProfileViewModel(repository) as T
    }
    throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
  }
}
