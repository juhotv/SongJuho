package com.example.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.PersonOutline
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.ProfileEntity

@Composable
fun EmptyProfileCard(onAddClick: () -> Unit) {
  ElevatedCard(
    modifier = Modifier.fillMaxWidth().testTag("empty_profile_card"),
    shape = RoundedCornerShape(28.dp),
    colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface),
    elevation = CardDefaults.elevatedCardElevation(defaultElevation = 4.dp),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(28.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      Surface(
        shape = RoundedCornerShape(50),
        color = MaterialTheme.colorScheme.surfaceVariant,
        modifier = Modifier.size(72.dp),
      ) {
        Icon(
          imageVector = Icons.Rounded.PersonOutline,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.primary,
          modifier = Modifier.padding(18.dp),
        )
      }

      Spacer(modifier = Modifier.height(16.dp))

      Text(
        text = stringResource(id = R.string.empty_profiles_title),
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.onSurface,
        textAlign = TextAlign.Center,
      )

      Spacer(modifier = Modifier.height(8.dp))

      Text(
        text = stringResource(id = R.string.empty_profiles_subtitle),
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = TextAlign.Center,
      )

      Spacer(modifier = Modifier.height(20.dp))

      Button(
        onClick = onAddClick,
        modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp).testTag("empty_add_button"),
        shape = RoundedCornerShape(16.dp),
      ) {
        Icon(
          imageVector = Icons.Rounded.Add,
          contentDescription = null,
          modifier = Modifier.size(20.dp),
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
          text = stringResource(id = R.string.add_profile_button),
          fontWeight = FontWeight.Bold,
        )
      }
    }
  }
}

@Composable
fun SavedProfilesSection(
  profiles: List<ProfileEntity>,
  selectedProfileId: Int?,
  onSelectProfile: (Int) -> Unit,
  onAddClick: () -> Unit,
  onEditProfile: (ProfileEntity) -> Unit,
  onDeleteProfile: (ProfileEntity) -> Unit,
) {
  ElevatedCard(
    modifier = Modifier.fillMaxWidth().testTag("saved_profiles_card"),
    shape = RoundedCornerShape(24.dp),
    colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface),
    elevation = CardDefaults.elevatedCardElevation(defaultElevation = 2.dp),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(20.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Icon(
            imageVector = Icons.Rounded.Storage,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(20.dp),
          )
          Text(
            text = stringResource(id = R.string.saved_profiles_title),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
          )
        }

        FilledTonalButton(
          onClick = onAddClick,
          modifier = Modifier.heightIn(min = 48.dp).testTag("add_profile_button"),
          shape = RoundedCornerShape(14.dp),
        ) {
          Icon(
            imageVector = Icons.Rounded.Add,
            contentDescription = null,
            modifier = Modifier.size(18.dp),
          )
          Spacer(modifier = Modifier.width(4.dp))
          Text(
            text = stringResource(id = R.string.add_profile_button),
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
          )
        }
      }

      if (profiles.isNotEmpty()) {
        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))

        profiles.forEach { item ->
          val isSelected = item.id == selectedProfileId
          SavedProfileRow(
            profile = item,
            isSelected = isSelected,
            onSelect = { onSelectProfile(item.id) },
            onEdit = { onEditProfile(item) },
            onDelete = { onDeleteProfile(item) },
          )
        }
      }
    }
  }
}

@Composable
private fun SavedProfileRow(
  profile: ProfileEntity,
  isSelected: Boolean,
  onSelect: () -> Unit,
  onEdit: () -> Unit,
  onDelete: () -> Unit,
) {
  val containerColor =
    if (isSelected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
    else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)
  val borderColor =
    if (isSelected) MaterialTheme.colorScheme.primary
    else MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)

  Surface(
    modifier =
      Modifier.fillMaxWidth()
        .clip(RoundedCornerShape(16.dp))
        .clickable(onClick = onSelect)
        .testTag("saved_profile_row_${profile.id}"),
    shape = RoundedCornerShape(16.dp),
    color = containerColor,
    border = BorderStroke(if (isSelected) 1.5.dp else 1.dp, borderColor),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(start = 14.dp, top = 10.dp, bottom = 10.dp, end = 6.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Column(modifier = Modifier.weight(1f)) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Text(
            text = profile.name,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
          if (isSelected) {
            Surface(
              shape = RoundedCornerShape(8.dp),
              color = MaterialTheme.colorScheme.primary,
            ) {
              Text(
                text = stringResource(id = R.string.selected_badge),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
              )
            }
          }
        }
        Spacer(modifier = Modifier.height(2.dp))
        Text(
          text = "${profile.department} · ${profile.interests}",
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        Text(
          text = profile.dream,
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.secondary,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }

      IconButton(
        onClick = onEdit,
        modifier = Modifier.minimumInteractiveComponentSize().testTag("row_edit_button_${profile.id}"),
      ) {
        Icon(
          imageVector = Icons.Rounded.Edit,
          contentDescription = stringResource(id = R.string.edit_button_description),
          tint = MaterialTheme.colorScheme.primary,
        )
      }

      IconButton(
        onClick = onDelete,
        modifier =
          Modifier.minimumInteractiveComponentSize().testTag("row_delete_button_${profile.id}"),
      ) {
        Icon(
          imageVector = Icons.Rounded.DeleteOutline,
          contentDescription = stringResource(id = R.string.delete_button_description),
          tint = MaterialTheme.colorScheme.error,
        )
      }
    }
  }
}

@Composable
fun ProfileFormDialog(
  initialProfile: ProfileEntity?,
  onDismiss: () -> Unit,
  onConfirm: (name: String, department: String, interests: String, dream: String) -> Unit,
) {
  var name by remember(initialProfile) { mutableStateOf(initialProfile?.name ?: "") }
  var department by remember(initialProfile) { mutableStateOf(initialProfile?.department ?: "") }
  var interests by remember(initialProfile) { mutableStateOf(initialProfile?.interests ?: "") }
  var dream by remember(initialProfile) { mutableStateOf(initialProfile?.dream ?: "") }
  var showError by remember { mutableStateOf(false) }

  val isEditMode = initialProfile != null

  AlertDialog(
    onDismissRequest = onDismiss,
    title = {
      Text(
        text =
          stringResource(
            id = if (isEditMode) R.string.edit_profile_title else R.string.create_profile_title
          ),
        fontWeight = FontWeight.Bold,
      )
    },
    text = {
      Column(
        modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        OutlinedTextField(
          value = name,
          onValueChange = {
            name = it
            showError = false
          },
          label = { Text(stringResource(id = R.string.field_name_label)) },
          singleLine = true,
          modifier = Modifier.fillMaxWidth().testTag("input_name"),
        )

        OutlinedTextField(
          value = department,
          onValueChange = {
            department = it
            showError = false
          },
          label = { Text(stringResource(id = R.string.field_department_label)) },
          singleLine = true,
          modifier = Modifier.fillMaxWidth().testTag("input_department"),
        )

        OutlinedTextField(
          value = interests,
          onValueChange = {
            interests = it
            showError = false
          },
          label = { Text(stringResource(id = R.string.field_interests_label)) },
          placeholder = { Text("예: 인공지능, 앱 개발") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth().testTag("input_interests"),
        )

        OutlinedTextField(
          value = dream,
          onValueChange = {
            dream = it
            showError = false
          },
          label = { Text(stringResource(id = R.string.field_dream_label)) },
          minLines = 2,
          maxLines = 3,
          modifier = Modifier.fillMaxWidth().testTag("input_dream"),
        )

        if (showError) {
          Text(
            text = stringResource(id = R.string.validation_empty_fields),
            color = MaterialTheme.colorScheme.error,
            style = MaterialTheme.typography.bodySmall,
          )
        }
      }
    },
    confirmButton = {
      Button(
        onClick = {
          if (
            name.isBlank() || department.isBlank() || interests.isBlank() || dream.isBlank()
          ) {
            showError = true
          } else {
            onConfirm(name, department, interests, dream)
          }
        },
        modifier = Modifier.heightIn(min = 48.dp).testTag("dialog_confirm_button"),
      ) {
        Text(
          text =
            stringResource(
              id = if (isEditMode) R.string.update_button_text else R.string.save_button_text
            )
        )
      }
    },
    dismissButton = {
      TextButton(
        onClick = onDismiss,
        modifier = Modifier.heightIn(min = 48.dp).testTag("dialog_cancel_button"),
      ) {
        Text(text = stringResource(id = R.string.cancel_button_text))
      }
    },
  )
}
