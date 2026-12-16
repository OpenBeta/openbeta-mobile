package io.openbeta.data.testfixtures.remote

import io.openbeta.data.remote.fragment.TickFragment
import io.openbeta.data.remote.type.TickAttemptType
import io.openbeta.data.remote.type.TickStyle

/**
 * @return a [TickFragment] for a redpoint lead of a climb.
 */
fun tickFragment(
  id: String? = "tick-id",
  climbId: String? = "climb-id",
  pathTokens: List<String>? = listOf("USA", "Colorado"),
  name: String? = "Climb",
  dateClimbed: Any? = 0L,
  grade: String? = "5.10a",
  notes: String? = "Notes",
  style: TickStyle? = TickStyle.Lead,
  attemptType: TickAttemptType? = TickAttemptType.Redpoint,
  userId: String = "user-id",
  username: String = "username",
  displayName: String? = "Display Name",
  avatar: String? = null,
) = TickFragment(
  __typename = "TickType",
  _id = id,
  attemptType = attemptType,
  name = name,
  climb = climbId?.let { uuid ->
    TickFragment.Climb(
      __typename = "Climb",
      uuid = uuid,
      pathTokens = pathTokens,
    )
  },
  dateClimbed = dateClimbed,
  grade = grade,
  notes = notes,
  style = style,
  user = TickFragment.User(
    __typename = "UserPublicProfile",
    userUuid = userId,
    displayName = displayName,
    username = username,
    avatar = avatar,
  ),
)
