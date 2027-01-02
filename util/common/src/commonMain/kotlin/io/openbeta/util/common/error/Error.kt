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

  /**
   * Represents the reasons a username can't be used.
   */
  sealed interface UsernameError : Error {

    /**
     * The username has an invalid length or contains invalid characters.
     */
    data object InvalidFormat : UsernameError

    /**
     * The username contains a word that is reserved by OpenBeta.
     */
    data object Reserved : UsernameError

    /**
     * Another user has this username, or one that only differs in punctuation.
     */
    data object Taken : UsernameError

    /**
     * The user has to wait [daysToWait] days before they can change their username again.
     *
     * @property daysToWait Number of days until the username can be changed.
     */
    data class ChangedTooRecently(val daysToWait: Int) : UsernameError
  }
}
