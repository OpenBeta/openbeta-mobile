package io.openbeta.ui.common.email

interface EmailLauncher {

  suspend fun launchEmailClient(
    subject: String,
    recipient: String,
  )
}
