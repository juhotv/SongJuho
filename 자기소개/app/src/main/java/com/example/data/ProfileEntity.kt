package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * 1. Entity (데이터 모델):
 * Room 데이터베이스의 'profiles' 테이블 구조를 정의합니다.
 * 이 클래스의 프로퍼티(변수) 하나하나가 테이블의 열(Column)이 됩니다.
 */
@Entity(tableName = "profiles")
data class ProfileEntity(
  @PrimaryKey(autoGenerate = true) val id: Int = 0,
  val name: String,
  val department: String,
  val interests: String,
  val dream: String,
)
