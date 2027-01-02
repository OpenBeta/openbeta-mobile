package io.openbeta.features.climb

import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import io.openbeta.data.climb.Climb
import io.openbeta.data.climb.Pitch
import io.openbeta.data.climb.Safety
import io.openbeta.data.climb.Type
import io.openbeta.data.location.Location
import kotlinx.datetime.LocalDate
import kotlinx.datetime.Month

internal class ClimbPreviewParameterProvider : PreviewParameterProvider<Climb> {

  override val values = sequenceOf(
    Climb(
      id = "1",
      metadata = Climb.Metadata(
        leftRightIndex = 1,
        createdAt = LocalDate(
          year = 2023,
          month = Month.DECEMBER,
          day = 12,
        ),
        updatedAt = LocalDate(
          year = 2024,
          month = Month.JANUARY,
          day = 1,
        ),
      ),
      name = "The Totem Pole",
      pathTokens = listOf(
        "USA",
        "Arizona",
        "Central Arizona",
        "Queen Creek Canyon",
        "Lower Devil's Canyon",
        "Totem-Proto Area",
      ),
      location = Location(
        latitude = 31.12,
        longitude = 32.13,
      ),
      ancestorIds = emptyList(),
      description = Climb.Description(
        general = """
            A tall, slender tower in a scenic location with good climbing and a tiny summit make for a great route. 
            Start low on the NE side and climb up and right, slowly circling around to the West side to a belay. 
            Belay here to avoid rope drag or, with a long rope, continue up to the top.
        """.trimIndent(),
        location = """
            Walk down into the main canyon from the parking area. There will be 2 tall towers on the right. The upper 
            one is Proto-pipe (it looks just like one) and the lower one is the Totem Pole.
        """.trimIndent(),
        protection = """
        Mostly bolted, but up high (at the crux) it helps to place a nut or two to reduce the slight runout.
        """.trimIndent(),
      ),
      length = 700,
      boltCount = 4,
      fa = "Joe Williams",
      types = listOf(Type.TRAD),
      grade = "5.9",
      safety = Safety.R,
      rating = Climb.Rating(
        average = 3.5,
        count = 12,
      ),
      userRating = null,
      pitches = listOf(
        Pitch(
          id = "1",
          pitchNumber = 1,
          description = "Climb the left-facing corner to a large ledge.",
          length = 30,
          boltCount = 4,
          grade = "5.9",
          types = listOf(Type.TRAD),
        ),
        Pitch(
          id = "2",
          pitchNumber = 2,
          description = "",
          length = 25,
          boltCount = null,
          grade = "5.8",
          types = listOf(Type.TRAD),
        ),
      ),
    ),
  )
}
