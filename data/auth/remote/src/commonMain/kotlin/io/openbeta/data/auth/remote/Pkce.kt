package io.openbeta.data.auth.remote

import kotlin.io.encoding.Base64
import kotlin.io.encoding.ExperimentalEncodingApi
import kotlin.random.Random

/**
 * PKCE (Proof Key for Code Exchange) utilities for OAuth 2.0 Authorization Code flow.
 */
object Pkce {

  /**
   * Generates a cryptographically random code verifier for PKCE.
   * The verifier is a 32-byte random string encoded as base64url.
   */
  @OptIn(ExperimentalEncodingApi::class)
  fun generateCodeVerifier(): String {
    val bytes = Random.nextBytes(32)
    return Base64.UrlSafe.encode(bytes).trimEnd('=')
  }

  /**
   * Generates a code challenge from the code verifier using SHA-256.
   * The challenge is the base64url-encoded SHA-256 hash of the verifier.
   */
  @OptIn(ExperimentalEncodingApi::class)
  fun generateCodeChallenge(codeVerifier: String): String {
    val hash = sha256(codeVerifier.encodeToByteArray())
    return Base64.UrlSafe.encode(hash).trimEnd('=')
  }

  /**
   * Generates a PKCE pair (code_verifier and code_challenge).
   */
  fun generatePkcePair(): PkcePair {
    val verifier = generateCodeVerifier()
    val challenge = generateCodeChallenge(verifier)
    return PkcePair(verifier, challenge)
  }
}

/**
 * A pair of PKCE values for OAuth 2.0 Authorization Code flow.
 */
data class PkcePair(
  val codeVerifier: String,
  val codeChallenge: String,
)

/**
 * Platform-specific SHA-256 implementation.
 */
internal expect fun sha256(input: ByteArray): ByteArray
