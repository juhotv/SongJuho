package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Celebration
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Headphones
import androidx.compose.material.icons.rounded.RocketLaunch
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Smartphone
import androidx.compose.material.icons.rounded.WavingHand
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.AppDatabase
import com.example.data.ProfileEntity
import com.example.data.ProfileRepository
import com.example.ui.EmptyProfileCard
import com.example.ui.ProfileFormDialog
import com.example.ui.ProfileUiState
import com.example.ui.ProfileViewModel
import com.example.ui.ProfileViewModelFactory
import com.example.ui.SavedProfilesSection
import com.example.ui.theme.MyApplicationTheme

// 1. 앱의 시작점: MainActivity
class MainActivity : ComponentActivity() {

  // Room Database -> Repository -> ViewModel 순서로 연결
  private val database by lazy { AppDatabase.getDatabase(applicationContext) }
  private val repository by lazy { ProfileRepository(database.profileDao()) }
  private val viewModel: ProfileViewModel by viewModels { ProfileViewModelFactory(repository) }

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()

    setContent {
      MyApplicationTheme {
        // ViewModel의 StateFlow를 생명주기에 맞춰 안전하게 구독
        val uiState by viewModel.uiState.collectAsStateWithLifecycle()

        Scaffold(
          modifier = Modifier.fillMaxSize(),
          contentWindowInsets = WindowInsets.safeDrawing,
        ) { innerPadding ->
          SelfIntroScreen(
            uiState = uiState,
            onSelectProfile = viewModel::selectProfile,
            onSaveProfile = viewModel::saveProfile,
            onUpdateProfile = viewModel::updateProfile,
            onDeleteProfile = viewModel::deleteProfile,
            modifier = Modifier.padding(innerPadding),
          )
        }
      }
    }
  }
}

// 2. 자기소개 전체 화면 Composable
@Composable
fun SelfIntroScreen(
  uiState: ProfileUiState,
  onSelectProfile: (Int) -> Unit,
  onSaveProfile: (name: String, department: String, interests: String, dream: String) -> Unit,
  onUpdateProfile: (
    existing: ProfileEntity,
    name: String,
    department: String,
    interests: String,
    dream: String,
  ) -> Unit,
  onDeleteProfile: (ProfileEntity) -> Unit,
  modifier: Modifier = Modifier,
) {
  // 인사, 꿈, 취미 메시지 표시 여부를 기억하는 상태 변수 (초기값: false)
  var isGreeted by remember { mutableStateOf(false) }
  var isDreamVisible by remember { mutableStateOf(false) }
  var isHobbyVisible by remember { mutableStateOf(false) }

  // 추가/수정 다이얼로그 상태
  var isDialogOpen by remember { mutableStateOf(false) }
  var editingProfile by remember { mutableStateOf<ProfileEntity?>(null) }

  val backgroundBrush =
    Brush.verticalGradient(
      colors =
        listOf(
          MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
          MaterialTheme.colorScheme.background,
          MaterialTheme.colorScheme.background,
        )
    )

  Box(
    modifier =
      modifier
        .fillMaxSize()
        .background(backgroundBrush)
        .verticalScroll(rememberScrollState())
        .padding(horizontal = 24.dp, vertical = 32.dp),
    contentAlignment = Alignment.Center,
  ) {
    if (uiState.isLoading) {
      CircularProgressIndicator(modifier = Modifier.testTag("loading_indicator"))
    } else {
      val activeProfile = uiState.selectedProfile

      Column(
        modifier = Modifier.fillMaxWidth().widthIn(max = 520.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(20.dp),
      ) {
        if (activeProfile != null) {
          // 프로필 카드 (Room DB에서 조회한 이름, 학과, 관심 분야 표시)
          ProfileCard(
            profile = activeProfile,
            onEditClick = {
              editingProfile = activeProfile
              isDialogOpen = true
            },
            onDeleteClick = { onDeleteProfile(activeProfile) },
          )

          // '인사하기', '나의 꿈', '나의 취미' 버튼 영역
          Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            Button(
              onClick = { isGreeted = !isGreeted },
              modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp).testTag("greet_button"),
              shape = RoundedCornerShape(18.dp),
              elevation = ButtonDefaults.buttonElevation(defaultElevation = 3.dp),
            ) {
              Icon(
                imageVector = Icons.Rounded.WavingHand,
                contentDescription = null,
                modifier = Modifier.size(20.dp),
              )
              Spacer(modifier = Modifier.width(10.dp))
              Text(
                text = stringResource(id = R.string.greet_button_text),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
              )
            }

            FilledTonalButton(
              onClick = { isDreamVisible = !isDreamVisible },
              modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp).testTag("dream_button"),
              shape = RoundedCornerShape(18.dp),
            ) {
              Icon(
                imageVector = Icons.Rounded.RocketLaunch,
                contentDescription = null,
                modifier = Modifier.size(20.dp),
              )
              Spacer(modifier = Modifier.width(10.dp))
              Text(
                text = stringResource(id = R.string.dream_button_text),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
              )
            }

            OutlinedButton(
              onClick = { isHobbyVisible = !isHobbyVisible },
              modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp).testTag("hobby_button"),
              shape = RoundedCornerShape(18.dp),
              border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)),
            ) {
              Icon(
                imageVector = Icons.Rounded.Headphones,
                contentDescription = null,
                modifier = Modifier.size(20.dp),
              )
              Spacer(modifier = Modifier.width(10.dp))
              Text(
                text = stringResource(id = R.string.hobby_button_text),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
              )
            }
          }

          // '반갑습니다!' 메시지 카드
          AnimatedVisibility(
            visible = isGreeted,
            enter =
              fadeIn() +
                expandVertically(
                  animationSpec =
                    spring(
                      dampingRatio = Spring.DampingRatioMediumBouncy,
                      stiffness = Spring.StiffnessLow,
                    )
                ),
            exit = fadeOut() + shrinkVertically(),
          ) {
            GreetingBanner(profile = activeProfile)
          }

          // '나의 꿈' 메시지 카드 (Room DB에 저장된 dream 표시)
          AnimatedVisibility(
            visible = isDreamVisible,
            enter =
              fadeIn() +
                expandVertically(
                  animationSpec =
                    spring(
                      dampingRatio = Spring.DampingRatioMediumBouncy,
                      stiffness = Spring.StiffnessLow,
                    )
                ),
            exit = fadeOut() + shrinkVertically(),
          ) {
            DreamBanner(dream = activeProfile.dream)
          }

          // '나의 취미' 메시지 카드
          AnimatedVisibility(
            visible = isHobbyVisible,
            enter =
              fadeIn() +
                expandVertically(
                  animationSpec =
                    spring(
                      dampingRatio = Spring.DampingRatioMediumBouncy,
                      stiffness = Spring.StiffnessLow,
                    )
                ),
            exit = fadeOut() + shrinkVertically(),
          ) {
            HobbyBanner()
          }
        } else {
          // 모든 정보가 삭제된 경우 빈 상태 카드 표시
          EmptyProfileCard(
            onAddClick = {
              editingProfile = null
              isDialogOpen = true
            }
          )
        }

        // Room DB 저장/조회/수정/삭제 관리 카드
        SavedProfilesSection(
          profiles = uiState.profiles,
          selectedProfileId = activeProfile?.id,
          onSelectProfile = onSelectProfile,
          onAddClick = {
            editingProfile = null
            isDialogOpen = true
          },
          onEditProfile = { profile ->
            editingProfile = profile
            isDialogOpen = true
          },
          onDeleteProfile = onDeleteProfile,
        )
      }
    }
  }

  if (isDialogOpen) {
    ProfileFormDialog(
      initialProfile = editingProfile,
      onDismiss = { isDialogOpen = false },
      onConfirm = { name, department, interests, dream ->
        val target = editingProfile
        if (target == null) {
          onSaveProfile(name, department, interests, dream)
        } else {
          onUpdateProfile(target, name, department, interests, dream)
        }
        isDialogOpen = false
      },
    )
  }
}

// 3. 프로필 정보를 보여주는 카드 Composable
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProfileCard(
  profile: ProfileEntity,
  onEditClick: () -> Unit,
  onDeleteClick: () -> Unit,
) {
  val interestList =
    remember(profile.interests) {
      profile.interests.split(",").map { it.trim() }.filter { it.isNotEmpty() }
    }

  ElevatedCard(
    modifier = Modifier.fillMaxWidth().testTag("profile_card"),
    shape = RoundedCornerShape(28.dp),
    colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface),
    elevation = CardDefaults.elevatedCardElevation(defaultElevation = 4.dp),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(24.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      // 상단 배지 및 수정/삭제 버튼
      Box(modifier = Modifier.fillMaxWidth()) {
        Surface(
          modifier = Modifier.align(Alignment.Center),
          shape = RoundedCornerShape(50),
          color = MaterialTheme.colorScheme.primaryContainer,
        ) {
          Text(
            text = stringResource(id = R.string.profile_badge_label),
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onPrimaryContainer,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
          )
        }

        Row(modifier = Modifier.align(Alignment.CenterEnd)) {
          IconButton(
            onClick = onEditClick,
            modifier = Modifier.minimumInteractiveComponentSize().testTag("card_edit_button"),
          ) {
            Icon(
              imageVector = Icons.Rounded.Edit,
              contentDescription = stringResource(id = R.string.edit_button_description),
              tint = MaterialTheme.colorScheme.primary,
            )
          }
          IconButton(
            onClick = onDeleteClick,
            modifier = Modifier.minimumInteractiveComponentSize().testTag("card_delete_button"),
          ) {
            Icon(
              imageVector = Icons.Rounded.DeleteOutline,
              contentDescription = stringResource(id = R.string.delete_button_description),
              tint = MaterialTheme.colorScheme.error,
            )
          }
        }
      }

      Spacer(modifier = Modifier.height(16.dp))

      // 원형 프로필 아바타 이미지
      Image(
        painter = painterResource(id = R.drawable.img_profile_avatar_cat),
        contentDescription = stringResource(id = R.string.avatar_content_description),
        contentScale = ContentScale.Crop,
        modifier =
          Modifier.size(116.dp)
            .clip(CircleShape)
            .border(width = 3.dp, color = MaterialTheme.colorScheme.primary, shape = CircleShape),
      )

      Spacer(modifier = Modifier.height(16.dp))

      // 이름
      Text(
        text = profile.name,
        style = MaterialTheme.typography.headlineMedium,
        fontWeight = FontWeight.ExtraBold,
        color = MaterialTheme.colorScheme.onSurface,
        textAlign = TextAlign.Center,
        modifier = Modifier.testTag("profile_name_text"),
      )

      Spacer(modifier = Modifier.height(8.dp))

      // 학과
      Surface(
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.secondaryContainer,
      ) {
        Row(
          modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Icon(
            imageVector = Icons.Rounded.School,
            contentDescription = stringResource(id = R.string.department_label),
            tint = MaterialTheme.colorScheme.onSecondaryContainer,
            modifier = Modifier.size(18.dp),
          )
          Text(
            text = profile.department,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSecondaryContainer,
            modifier = Modifier.testTag("profile_department_text"),
          )
        }
      }

      Spacer(modifier = Modifier.height(24.dp))

      HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.35f))

      Spacer(modifier = Modifier.height(20.dp))

      // 관심 분야 섹션 제목
      Text(
        text = stringResource(id = R.string.interests_label),
        style = MaterialTheme.typography.labelLarge,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )

      Spacer(modifier = Modifier.height(12.dp))

      // 관심 분야 카드 목록
      FlowRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        interestList.forEachIndexed { index, interest ->
          val icon = if (index % 2 == 0) Icons.Rounded.AutoAwesome else Icons.Rounded.Smartphone
          InterestCard(
            title = interest,
            icon = icon,
            modifier = Modifier.testTag("interest_chip_$index"),
          )
        }
      }
    }
  }
}

// 4. 관심 분야 항목을 표현하는 재사용 가능한 작은 카드 Composable
@Composable
fun InterestCard(
  title: String,
  icon: ImageVector,
  modifier: Modifier = Modifier,
) {
  Surface(
    modifier = modifier.heightIn(min = 52.dp),
    shape = RoundedCornerShape(16.dp),
    color = MaterialTheme.colorScheme.surfaceVariant,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)),
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.Center,
    ) {
      Icon(
        imageVector = icon,
        contentDescription = null,
        tint = MaterialTheme.colorScheme.primary,
        modifier = Modifier.size(20.dp),
      )
      Spacer(modifier = Modifier.width(8.dp))
      Text(
        text = title,
        style = MaterialTheme.typography.bodyLarge,
        fontWeight = FontWeight.SemiBold,
        color = MaterialTheme.colorScheme.onSurface,
      )
    }
  }
}

// 5. '반갑습니다!' 인사 메시지 배너 Composable
@Composable
fun GreetingBanner(profile: ProfileEntity) {
  Surface(
    modifier = Modifier.fillMaxWidth().testTag("greeting_message_card"),
    shape = RoundedCornerShape(20.dp),
    color = MaterialTheme.colorScheme.tertiaryContainer,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.tertiary.copy(alpha = 0.4f)),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(20.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Icon(
          imageVector = Icons.Rounded.Celebration,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.onTertiaryContainer,
          modifier = Modifier.size(24.dp),
        )
        Text(
          text = stringResource(id = R.string.greeting_message),
          style = MaterialTheme.typography.headlineSmall,
          fontWeight = FontWeight.Bold,
          color = MaterialTheme.colorScheme.onTertiaryContainer,
          modifier = Modifier.testTag("greeting_message_text"),
        )
      }
      Spacer(modifier = Modifier.height(6.dp))
      Text(
        text =
          stringResource(
            id = R.string.greeting_submessage,
            profile.interests,
            profile.department,
            profile.name,
          ),
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onTertiaryContainer.copy(alpha = 0.9f),
        textAlign = TextAlign.Center,
      )
    }
  }
}

// 6. 꿈 메시지 배너 Composable
@Composable
fun DreamBanner(dream: String) {
  Surface(
    modifier = Modifier.fillMaxWidth().testTag("dream_message_card"),
    shape = RoundedCornerShape(20.dp),
    color = MaterialTheme.colorScheme.secondaryContainer,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.4f)),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(20.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.Center,
    ) {
      Icon(
        imageVector = Icons.Rounded.RocketLaunch,
        contentDescription = null,
        tint = MaterialTheme.colorScheme.onSecondaryContainer,
        modifier = Modifier.size(24.dp),
      )
      Spacer(modifier = Modifier.width(10.dp))
      Text(
        text = dream,
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.onSecondaryContainer,
        textAlign = TextAlign.Center,
        modifier = Modifier.testTag("dream_message_text"),
      )
    }
  }
}

// 7. 취미를 소개하는 메시지 배너 Composable
@Composable
fun HobbyBanner() {
  Surface(
    modifier = Modifier.fillMaxWidth().testTag("hobby_message_card"),
    shape = RoundedCornerShape(20.dp),
    color = MaterialTheme.colorScheme.primaryContainer,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(20.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.Center,
    ) {
      Icon(
        imageVector = Icons.Rounded.Headphones,
        contentDescription = null,
        tint = MaterialTheme.colorScheme.onPrimaryContainer,
        modifier = Modifier.size(24.dp),
      )
      Spacer(modifier = Modifier.width(10.dp))
      Text(
        text = stringResource(id = R.string.hobby_message),
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.onPrimaryContainer,
        textAlign = TextAlign.Center,
        modifier = Modifier.testTag("hobby_message_text"),
      )
    }
  }
}

// 8. Android Studio 미리보기용 Preview
@Preview(showBackground = true)
@Composable
fun SelfIntroScreenPreview() {
  val sampleProfile =
    ProfileEntity(
      id = 1,
      name = "송주호",
      department = "컴퓨터공학과",
      interests = "인공지능, 앱 개발",
      dream = "저는 훌륭한 AI 개발자가 되고 싶습니다!",
    )
  MyApplicationTheme {
    SelfIntroScreen(
      uiState =
        ProfileUiState(
          profiles = listOf(sampleProfile),
          selectedProfile = sampleProfile,
          isLoading = false,
        ),
      onSelectProfile = {},
      onSaveProfile = { _, _, _, _ -> },
      onUpdateProfile = { _, _, _, _, _ -> },
      onDeleteProfile = {},
    )
  }
}
