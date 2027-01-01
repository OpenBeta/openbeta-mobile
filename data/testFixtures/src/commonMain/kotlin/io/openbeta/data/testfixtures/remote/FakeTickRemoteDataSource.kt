package io.openbeta.data.testfixtures.remote

import com.github.michaelbull.result.Err
import com.github.michaelbull.result.Ok
import io.openbeta.data.remote.AddTickMutation
import io.openbeta.data.remote.UpdateTickMutation
import io.openbeta.data.remote.UserTickDatesQuery
import io.openbeta.data.remote.fragment.TickFragment
import io.openbeta.data.remote.tick.TickRemoteDataSource
import io.openbeta.util.common.error.Error
import io.openbeta.util.common.result.ErrorOr

/**
 * In-memory [TickRemoteDataSource] that keeps each user's ticks and records every write.
 */
class FakeTickRemoteDataSource : TickRemoteDataSource {

  private val ticksByUser = mutableMapOf<String, List<TickFragment>>()

  /**
   * Every add tick mutation sent.
   */
  val addedTicks = mutableListOf<AddTickMutation>()

  /**
   * Every update tick mutation sent.
   */
  val updatedTicks = mutableListOf<UpdateTickMutation>()

  /**
   * Ids of every tick deleted from the backend.
   */
  val deletedTickIds = mutableListOf<String>()

  /**
   * Result of every add and update.
   */
  var writeResult: ErrorOr<Unit> = Ok(Unit)

  /**
   * Result of every backend deletion.
   */
  var deleteResult: ErrorOr<Unit> = Ok(Unit)

  /**
   * Error returned by every user tick request, or null to return the user's ticks.
   */
  var userTicksError: Error? = null

  /**
   * Result of every climb tick request.
   */
  var climbTicks: ErrorOr<List<TickFragment>> = Ok(emptyList())

  /**
   * Replaces the ticks of the user with the given [userId].
   */
  fun setTicks(
    userId: String,
    ticks: List<TickFragment>,
  ) {
    ticksByUser[userId] = ticks
  }

  override suspend fun addTick(tick: AddTickMutation): ErrorOr<Unit> {
    addedTicks += tick
    return writeResult
  }

  override suspend fun updateTick(tickUpdate: UpdateTickMutation): ErrorOr<Unit> {
    updatedTicks += tickUpdate
    return writeResult
  }

  override suspend fun getTicksForUser(
    userId: String,
    offset: Int,
    limit: Int,
  ): ErrorOr<List<TickFragment>> = userTicksError?.let { Err(it) } ?: Ok(
    ticksByUser[userId].orEmpty()
      .asSequence()
      .drop(offset)
      .take(limit)
      .toList(),
  )

  override suspend fun getTickDatesForUser(userId: String): ErrorOr<List<UserTickDatesQuery.UserTick>> =
    userTicksError?.let { Err(it) } ?: Ok(
      ticksByUser[userId].orEmpty().map { tick ->
        UserTickDatesQuery.UserTick(
          __typename = "TickType",
          _id = tick._id,
          dateClimbed = tick.dateClimbed,
        )
      },
    )

  override suspend fun getTicksForClimb(climbId: String) = climbTicks

  override suspend fun deleteTick(tickId: String): ErrorOr<Unit> {
    deletedTickIds += tickId
    return deleteResult
  }
}
