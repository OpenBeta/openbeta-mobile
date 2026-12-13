package io.openbeta.util.common.error

/**
 * Presentation level error interface. Low level exceptions are mapped to the implementations of this interface.
 */
sealed interface Error {

  /**
   * Represents a problem with your network connection.
   */
  data object Network : Error

  /**
   * Represents errors when reading or writing to a database.
   */
  sealed interface DbError : Error {

    /**
     * The data you are looking for is not in this database.
     */
    data object DataNotFound : DbError

    /**
     * There was a problem writing to this database.
     */
    data object WriteError : DbError

    /**
     * There was a problem reading from this database.
     */
    data object ReadError : DbError
  }

  /**
   * Represents request or response errors when making a network request.
   */
  sealed interface HttpError : Error {

    /**
     * The server refused the request, usually because the user is not authorized.
     */
    data object ForbiddenError : HttpError

    /**
     * The requested resource does not exist.
     */
    data object NotFoundError : HttpError

    /**
     * The server failed to handle the request.
     */
    data object ServerError : HttpError

    /**
     * Any other request or response error.
     */
    data object UnknownError : HttpError
  }

  /**
   * Represents the user denying a system permission.
   */
  data object SystemPermissionDeniedError : Error

  /**
   * No app can handle an action (e.g., opening a URL, launching an Intent).
   */
  data object AppNotFoundError : Error

  /**
   * Represents invalid input.
   */
  data object InputValidationError : Error
}
