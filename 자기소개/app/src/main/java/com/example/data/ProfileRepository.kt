package com.example.data

import kotlinx.coroutines.flow.Flow

/**
 * 4. Repository:
 * DAO와 ViewModel 사이에서 데이터 처리를 중계하는 저장소 클래스입니다.
 */
class ProfileRepository(private val profileDao: ProfileDao) {

  val allProfiles: Flow<List<ProfileEntity>> = profileDao.getAllProfiles()

  suspend fun insert(profile: ProfileEntity): Long = profileDao.insertProfile(profile)

  suspend fun update(profile: ProfileEntity) = profileDao.updateProfile(profile)

  suspend fun delete(profile: ProfileEntity) = profileDao.deleteProfile(profile)
}
