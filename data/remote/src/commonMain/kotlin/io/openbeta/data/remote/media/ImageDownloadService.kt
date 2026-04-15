package io.openbeta.data.remote.media

interface ImageDownloadService {

  suspend fun download(urls: List<String>)
}
