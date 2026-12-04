# 📱 자기소개 앱 (SelfIntro)

**Kotlin**과 **Jetpack Compose**, 그리고 **Room Database**를 활용해 제작한 안드로이드 자기소개 애플리케이션입니다.  
프로필 카드(이름, 학과, 관심 분야)와 인터랙티브 버튼(**인사하기**, **나의 꿈**, **나의 취미**)을 제공하며, 로컬 SQLite 데이터베이스(Room)를 통해 자기소개 정보를 영구적으로 저장·조회·수정·삭제(CRUD)할 수 있습니다.

---

## 1. 프로젝트 소개

- **프로젝트명:** 자기소개 (`SelfIntro`)
- **개발 목적:** Jetpack Compose 기반의 선언형 UI 구성과 Room Database + MVVM 패턴을 활용한 로컬 데이터 영속성 학습 및 구현
- **핵심 특징:**
  - Material Design 3 기반의 깔끔한 카드형 프로필 UI (Indigo · Sky Blue · Amber 컬러 테마)
  - `AnimatedVisibility`와 스프링 애니메이션을 적용한 부드러운 메시지 배너 전환
  - Room Database 연동을 통해 앱을 종료 후 재실행해도 추가/수정/삭제한 프로필 정보가 유지됨
  - `Flow` + `StateFlow` + `collectAsStateWithLifecycle()`을 이용한 반응형 UI 상태 관리

---

## 2. 개발 환경

| 구분 | 상세 내용 |
| :--- | :--- |
| **언어** | Kotlin `2.4.21` |
| **UI 프레임워크** | Jetpack Compose (Compose BOM `2024.09.00`), Material Design 3 |
| **로컬 데이터베이스** | Room `2.7.0` (`room-runtime`, `room-ktx`, `room-compiler`) |
| **코드 생성기** | KSP (Kotlin Symbol Processing) `2.3.5` |
| **아키텍처 / 상태 관리** | MVVM (`ViewModel` `2.8.7`, `StateFlow`, Repository Pattern) |
| **비동기 처리** | Kotlin Coroutines & Flow `1.10.2` |
| **빌드 도구** | Android Gradle Plugin `9.1.1`, Gradle `9.3.1` |
| **SDK 버전** | `minSdk 24` / `targetSdk 36` / `compileSdk 36` |
| **JDK** | Java 11 |

---

## 3. 주요 기능

### ① 프로필 카드 표시
- 원형 프로필 아바타(고양이 일러스트 포함), 이름(`송주호`), 전공 학과(`컴퓨터공학과`), 관심 분야(`인공지능`, `앱 개발`)를 카드 형태로 표시합니다.
- 관심 분야는 쉼표(`,`)로 구분된 문자열을 파싱해 `FlowRow` 칩 형태로 유동적으로 배치합니다.

### ② 인터랙티브 자기소개 버튼
- **인사하기:** 버튼을 누르면 `"반갑습니다!"` 문구와 현재 선택된 프로필의 관심 분야·학과·이름이 반영된 인사 배너가 나타납니다.
- **나의 꿈:** 버튼을 누르면 데이터베이스에 저장된 꿈 메시지(기본값: `"저는 훌륭한 AI 개발자가 되고 싶습니다!"`)가 표시됩니다.
- **나의 취미:** 버튼을 누르면 취미 소개 메시지(`"제 취미는 음악 감상과 새로운 앱 아이디어를 코딩해보는 것입니다!"`)가 표시됩니다.

### ③ Room Database 기반 프로필 관리 (CRUD)
- **저장 (Create):** **새 정보 저장** 버튼을 통해 이름, 학과, 관심 분야, 나의 꿈을 입력해 DB에 추가할 수 있습니다. (빈 항목 입력 시 유효성 검사 안내 표시)
- **조회 (Read):** 앱 시작 시 저장된 모든 프로필 목록을 조회하며, 목록에서 원하는 프로필을 탭해 메인 카드에 표시할 수 있습니다.
- **수정 (Update):** 프로필 카드 또는 목록의 연필 아이콘(수정)을 눌러 기존 정보를 수정하고 즉시 반영할 수 있습니다.
- **삭제 (Delete):** 휴지통 아이콘(삭제)을 눌러 데이터를 삭제할 수 있으며, 모든 데이터가 삭제된 경우 빈 상태 안내 화면과 추가 버튼을 제공합니다.

---

## 4. 데이터베이스 구조

### 전체 데이터 흐름 (MVVM + Repository 패턴)

```text
[Jetpack Compose UI]  ◀── StateFlow 관찰 ──  [ProfileViewModel]
         │                                           │
     사용자 액션                               suspend 호출
         ▼                                           ▼
[ProfileFormDialog / 목록]                 [ProfileRepository]
                                                     │
                                                     ▼
                                           [ProfileDao (SQLite)]
                                                     │
                                                     ▼
                                              [AppDatabase]
```

### 테이블 스키마 (`profiles`)

`ProfileEntity` (`app/src/main/java/com/example/data/ProfileEntity.kt`)

| 컬럼명 | 타입 | 제약 조건 | 설명 |
| :--- | :--- | :--- | :--- |
| `id` | `Int` | `PrimaryKey (autoGenerate = true)` | 각 자기소개 레코드를 구분하는 고유 ID |
| `name` | `String` | `NOT NULL` | 사용자 이름 |
| `department` | `String` | `NOT NULL` | 전공 학과 |
| `interests` | `String` | `NOT NULL` | 관심 분야 (쉼표로 구분하여 저장) |
| `dream` | `String` | `NOT NULL` | 나의 꿈 메시지 |

### 주요 컴포넌트 구성

- **`ProfileEntity.kt`**: `profiles` 테이블의 열 구조를 정의하는 Room `@Entity` 데이터 클래스
- **`ProfileDao.kt`**:
  - `getAllProfiles(): Flow<List<ProfileEntity>>` — 저장된 프로필 전체를 실시간 관찰
  - `insertProfile(profile): Long` — 새 프로필 저장 (`suspend`)
  - `updateProfile(profile)` — 기존 프로필 수정 (`suspend`)
  - `deleteProfile(profile)` — 프로필 삭제 (`suspend`)
- **`AppDatabase.kt`**: 싱글톤 패턴으로 `self_intro_database`를 관리하는 `@Database` 클래스. 최초 DB 생성 시(`onCreate`) 기본 자기소개 데이터 1건을 자동 삽입합니다.
- **`ProfileRepository.kt`**: DAO 접근을 캡슐화하여 ViewModel에 제공하는 저장소 계층
- **`ProfileViewModel.kt`**: UI 상태(`ProfileUiState`)를 `StateFlow`로 노출하고 코루틴(`viewModelScope`)으로 CRUD 작업을 처리

### 프로젝트 폴더 구조

```text
app/src/main/java/com/example/
├── MainActivity.kt                      # 앱 진입점 및 메인 자기소개 UI
├── data/
│   ├── AppDatabase.kt                   # Room Database 싱글톤 및 초기 데이터 시딩
│   ├── ProfileDao.kt                    # CRUD 쿼리 정의 (Flow / suspend)
│   ├── ProfileEntity.kt                 # profiles 테이블 모델
│   └── ProfileRepository.kt             # 데이터 접근 추상화 저장소
└── ui/
    ├── ProfileManagementComponents.kt   # 저장 목록 카드, 빈 상태 카드, 입력/수정 다이얼로그
    ├── ProfileViewModel.kt              # UI 상태 관리 및 비동기 CRUD 처리
    └── theme/                           # Color.kt, Theme.kt, Type.kt (Material 3 테마)
```

---

## 5. 실행 방법

### 사전 요구 사항
- **Android Studio** (최신 안정 버전 권장, AGP 9.x 및 JDK 11 이상 지원 환경)
- **Android Emulator** 또는 **실제 안드로이드 기기** (Android 7.0 / API 24 이상)

### 빌드 및 실행 절차

1. **저장소 클론**
   ```bash
   git clone https://github.com/<your-username>/<your-repo-name>.git
   cd <your-repo-name>
   ```
2. **Android Studio에서 프로젝트 열기**
   - `File > Open...`을 선택하고 클론한 프로젝트 루트 폴더를 엽니다.
   - Gradle 동기화가 완료될 때까지 기다립니다.
3. **앱 실행**
   - 상단 실행 대상에서 에뮬레이터 또는 연결된 안드로이드 기기를 선택합니다.
   - `Run 'app'` (`Shift + F10`)을 눌러 앱을 빌드 및 실행합니다.
4. **터미널에서 빌드 / 테스트 확인 (선택 사항)**
   ```bash
   ./gradlew assembleDebug
   ./gradlew :app:testDebugUnitTest
   ```

---

## 6. 개발 과정

1. **기본 자기소개 UI 구축 (Jetpack Compose)**
   - `Material 3` 컬러 시스템과 카드 레이아웃을 설계하고 이름, 학과, 관심 분야를 표시하는 `ProfileCard` 구현
   - `remember { mutableStateOf(...) }` 상태와 `AnimatedVisibility`를 활용해 **'인사하기'** 버튼 클릭 시 `'반갑습니다!'` 배너가 나타나도록 구현
2. **기능 확장 및 콘텐츠 커스터마이징**
   - `'인사하기'` 버튼 아래에 **'나의 꿈'**, **'나의 취미'** 버튼을 추가하고 각각의 애니메이션 배너 구현
   - 프로필 정보 개인화(이름 변경) 및 고양이 캐릭터가 함께 있는 커스텀 원형 프로필 일러스트·앱 아이콘 적용
3. **Room Database 연동 및 MVVM 아키텍처 리팩토링**
   - KSP 기반 Room 의존성 활성화 후 `Entity` → `DAO` → `Database` → `Repository` → `ViewModel` 계층 분리
   - 최초 설치 시 기본 데이터를 시딩하고, 추가/수정/삭제 다이얼로그와 저장된 프로필 목록 UI를 연결해 앱 재실행 후에도 데이터가 영구 유지되도록 완성

---

## 7. 실행 화면

> 💡 GitHub 저장소에 스크린샷 이미지를 올리려면 프로젝트 루트에 `docs/screenshots/` 폴더를 만들고 아래 파일명으로 이미지를 추가해 주세요.

| 메인 프로필 화면 | 인사하기 / 나의 꿈 / 나의 취미 배너 |
| :---: | :---: |
| ![메인 프로필 화면](docs/screenshots/main_profile.png) | ![배너 확장 화면](docs/screenshots/banners_expanded.png) |
| 프로필 카드와 액션 버튼, 저장 목록 표시 | 버튼 클릭 시 애니메이션과 함께 메시지 표시 |

| 자기소개 추가 / 수정 다이얼로그 | 데이터 전체 삭제 시 빈 상태 화면 |
| :---: | :---: |
| ![프로필 입력 다이얼로그](docs/screenshots/profile_dialog.png) | ![빈 상태 화면](docs/screenshots/empty_state.png) |
| 이름, 학과, 관심 분야, 나의 꿈 입력 및 수정 | 모든 프로필 삭제 시 안내 및 새 정보 저장 버튼 제공 |

### 화면 레이아웃 요약

```text
┌───────────────────────────────────────┐
│            [ MY PROFILE ]      ✏️  🗑️ │
│              ( 🐱 아바타 )            │
│                 송주호                │
│            🎓 컴퓨터공학과            │
│   ─────────────────────────────────   │
│        [✨ 인공지능]  [📱 앱 개발]    │
├───────────────────────────────────────┤
│         [ 👋 인사하기 ]               │
│         [ 🚀 나의 꿈  ]               │
│         [ 🎧 나의 취미 ]              │
├───────────────────────────────────────┤
│  🎉 반갑습니다! (버튼 클릭 시 표시)   │
│  🚀 저는 훌륭한 AI 개발자가 되고...   │
│  🎧 제 취미는 음악 감상과 새로운...   │
├───────────────────────────────────────┤
│  💾 저장된 자기소개 목록  [+ 새 정보] │
│  • 송주호 [선택됨]             ✏️  🗑️ │
└───────────────────────────────────────┘
```
