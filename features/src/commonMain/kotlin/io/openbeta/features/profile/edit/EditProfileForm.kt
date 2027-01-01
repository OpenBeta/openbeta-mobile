package io.openbeta.features.profile.edit

import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import io.openbeta.util.common.error.Error.UsernameError

/**
 * Unsaved edits to a profile with [savedName], [savedUsername] and [savedBio].
 */
@Stable
internal class EditProfileForm(
  private val savedName: String,
  private val savedUsername: String,
  private val savedBio: String,
) {

  val nameState = TextFieldState(savedName)
  val usernameState = TextFieldState(savedUsername)
  val bioState = TextFieldState(savedBio)
  private var rejectedUsername by mutableStateOf<RejectedUsername?>(null)

  val name get() = nameState.text.toString().trim()
  val bio get() = bioState.text.toString().trim()
  private val username get() = usernameState.text.toString().trim()

  /**
   * The edited username, or null if it is unchanged. Saved usernames can break the current rules, so they are never
   * validated or saved again.
   */
  val newUsername get() = username.takeIf { it != savedUsername }

  /**
   * The reason the entered username was rejected, or null once it is edited.
   */
  val usernameError get() = rejectedUsername?.takeIf { it.username == username }?.error

  val hasChanges get() = name != savedName.trim() || newUsername != null || bio != savedBio.trim()

  fun rejectUsername(error: UsernameError) {
    rejectedUsername = RejectedUsername(
      username = username,
      error = error,
    )
  }

  private data class RejectedUsername(
    val username: String,
    val error: UsernameError,
  )
}
