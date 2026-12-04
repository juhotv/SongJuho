package com.example.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

/**
 * 2. DAO (Data Access Object):
 * 데이터베이스에 접근해 조회, 저장, 수정, 삭제 작업을 수행하는 인터페이스입니다.
 * Flow를 반환하면 데이터가 바뀔 때마다 UI가 자동으로 최신 상태로 갱신됩니다.
 */
@Dao
interface ProfileDao {

  // 조회 (Read): 저장된 모든 프로필을 최신순/ID순으로 실시간 관찰
  @Query("SELECT * FROM profiles ORDER BY id ASC")
  fun getAllProfiles(): Flow<List<ProfileEntity>>

  // 저장 (Create): 새로운 프로필을 DB에 추가하고 생성된 ID를 반환
  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertProfile(profile: ProfileEntity): Long

  // 수정 (Update): 기존 프로필(같은 id)의 내용을 변경
  @Update
  suspend fun updateProfile(profile: ProfileEntity)

  // 삭제 (Delete): 선택한 프로필을 DB에서 제거
  @Delete
  suspend fun deleteProfile(profile: ProfileEntity)
}
