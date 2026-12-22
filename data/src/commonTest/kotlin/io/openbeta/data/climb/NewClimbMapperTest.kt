package io.openbeta.data.climb

import com.apollographql.apollo.api.Optional
import io.openbeta.data.remote.type.DisciplineType
import io.openbeta.data.remote.type.GradeTypeInput
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals

class NewClimbMapperTest {

  @Test
  fun minimalClimbOnlySetsNameAndDisciplines() {
    val input = NewClimb(
      name = "  Bolt Line ",
      types = setOf(Type.SPORT),
    ).toInput(climbId = "climb")

    assertEquals(Optional.present("climb"), input.id)
    assertEquals(Optional.present("Bolt Line"), input.name)
    assertEquals(Optional.present(true), input.disciplines.getOrNull()?.sport)
    assertEquals(Optional.present(false), input.disciplines.getOrNull()?.trad)
    assertEquals(Optional.absent(), input.grade)
    assertEquals(Optional.absent(), input.length)
    assertEquals(Optional.absent(), input.boltsCount)
    assertEquals(Optional.absent(), input.description)
    assertEquals(Optional.absent(), input.location)
    assertEquals(Optional.absent(), input.protection)
    assertEquals(Optional.absent(), input.fa)
    assertEquals(Optional.absent(), input.pitches)
  }

  @Test
  fun allDisciplinesMapToDisciplineType() {
    val input = NewClimb(
      name = "Everything",
      types = Type.entries.toSet(),
    ).toInput(climbId = "climb")

    val all = Optional.present(true)
    assertEquals(
      DisciplineType(
        trad = all,
        sport = all,
        bouldering = all,
        deepwatersolo = all,
        alpine = all,
        snow = all,
        ice = all,
        mixed = all,
        aid = all,
        tr = all,
      ),
      input.disciplines.getOrNull(),
    )
  }

  @Test
  fun optionalFieldsAreSentWhenSet() {
    val input = NewClimb(
      name = "Bolt Line",
      types = setOf(Type.SPORT),
      grade = "5.10a",
      length = 25,
      boltCount = 8,
      fa = "A. Climber, 1990",
      description = "Fun",
      location = "Left side",
      protection = " ",
    ).toInput(climbId = "climb")

    assertEquals(Optional.present("5.10a"), input.grade)
    assertEquals(Optional.present(25), input.length)
    assertEquals(Optional.present(8), input.boltsCount)
    assertEquals(Optional.present("A. Climber, 1990"), input.fa)
    assertEquals(Optional.present("Fun"), input.description)
    assertEquals(Optional.present("Left side"), input.location)
    assertEquals(Optional.absent(), input.protection)
  }

  @Test
  fun pitchesReferenceClimbAndUseScaleOfTheirDiscipline() {
    val input = NewClimb(
      name = "Long Route",
      types = setOf(Type.TRAD),
      pitches = listOf(
        NewPitch(
          pitchNumber = 1,
          types = setOf(Type.TRAD),
          grade = "5.8",
        ),
        NewPitch(
          pitchNumber = 2,
          types = setOf(Type.BOULDERING),
          grade = "V2",
        ),
        NewPitch(
          pitchNumber = 3,
          types = setOf(Type.TRAD),
        ),
      ),
    ).toInput(climbId = "climb")

    val pitches = input.pitches.getOrNull().orEmpty().filterNotNull()
    assertEquals(listOf(1, 2, 3), pitches.map { it.pitchNumber })
    assertEquals(listOf("climb", "climb", "climb"), pitches.map { it.parentId.getOrNull() })
    assertEquals(3, pitches.map { it.id }.toSet().size)
    pitches.forEach { pitch -> assertNotEquals("climb", pitch.id.getOrNull()) }
    assertEquals(Optional.present(GradeTypeInput(yds = Optional.present("5.8"))), pitches[0].grades)
    assertEquals(Optional.present(GradeTypeInput(vscale = Optional.present("V2"))), pitches[1].grades)
    assertEquals(Optional.absent(), pitches[2].grades)
  }
}
