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

    data object ForbiddenError : HttpError

    data object NotFoundError : HttpError

    data object ServerError : HttpError

    data object UnknownError : HttpError
  }

  /**
   * Represents the user denying a system permission.
   */
  data object SystemPermissionDeniedError : Error

  /**
   * Represents errors when reading or writing files or streams.
   */
  sealed interface IoError : Error {

    /**
     * The file or data format is invalid or unsupported.
     */
    data object InvalidFormat : IoError

    /**
     * There was a problem reading from the source.
     */
    data object ReadError : IoError

    /**
     * There was a problem writing to the destination.
     */
    data object WriteError : IoError
  }
}
