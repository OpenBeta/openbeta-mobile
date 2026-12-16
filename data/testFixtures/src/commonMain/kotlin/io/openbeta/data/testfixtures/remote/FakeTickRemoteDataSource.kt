package io.openbeta.data.testfixtures.remote

import com.github.michaelbull.result.Ok
import io.openbeta.data.remote.AddTickMutation
import io.openbeta.data.remote.UpdateTickMutation
import io.openbeta.data.remote.fragment.TickFragment
import io.openbeta.data.remote.tick.TickRemoteDataSource
import io.openbeta.util.common.result.ErrorOr
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update

/**
 * In-memory [TickRemoteDataSource] that keeps each user's cached ticks and records every write.
 */
class FakeTickRemoteDataSource : TickRemoteDataSource {

  private val ticksByUser = MutableStateFlow(emptyMap<String, List<TickFragment>>())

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
   * Result of every climb tick request.
   */
  var climbTicks: ErrorOr<List<TickFragment>> = Ok(emptyList())

  /**
   * Replaces the cached ticks of the user with the given [userId].
   */
  fun setTicks(
    userId: String,
    ticks: List<TickFragment>,
  ) {
    ticksByUser.update { it + (userId to ticks) }
  }

  override suspend fun addTick(tick: AddTickMutation): ErrorOr<Unit> {
    addedTicks += tick
    return writeResult
  }

  override suspend fun updateTick(tickUpdate: UpdateTickMutation): ErrorOr<Unit> {
    updatedTicks += tickUpdate
    return writeResult
  }

  override fun getTicksForUser(userId: String): Flow<ErrorOr<List<TickFragment>>> = ticksByUser.map { ticks ->
    Ok(ticks[userId].orEmpty())
  }

  override suspend fun getTicksForClimb(climbId: String) = climbTicks

  override suspend fun deleteTick(tickId: String): ErrorOr<Unit> {
    deletedTickIds += tickId
    return deleteResult
  }

  override suspend fun removeTickFromCache(
    tickId: String,
    userId: String,
  ): TickFragment? {
    val tick = ticksByUser.value[userId].orEmpty().find { it._id == tickId } ?: return null
    ticksByUser.update { ticks -> ticks + (userId to ticks[userId].orEmpty() - tick) }
    return tick
  }

  override suspend fun restoreTickToCache(
    tick: TickFragment,
    userId: String,
  ) {
    ticksByUser.update { ticks -> ticks + (userId to ticks[userId].orEmpty() + tick) }
  }
}
