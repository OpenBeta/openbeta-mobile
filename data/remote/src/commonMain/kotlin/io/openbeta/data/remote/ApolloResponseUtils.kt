package io.openbeta.data.remote

import com.apollographql.apollo.api.ApolloResponse
import com.apollographql.apollo.api.Operation
import com.apollographql.apollo.exception.ApolloException
import com.github.michaelbull.result.Err
import com.github.michaelbull.result.Ok
import com.github.michaelbull.result.Result

/**
 * @return the data of this response, or the exception if the request failed or the response has GraphQL errors.
 */
internal fun <D : Operation.Data> ApolloResponse<D>.toResult(): Result<D, ApolloException> = try {
  Ok(dataAssertNoErrors)
} catch (e: ApolloException) {
  Err(exception ?: e)
}
