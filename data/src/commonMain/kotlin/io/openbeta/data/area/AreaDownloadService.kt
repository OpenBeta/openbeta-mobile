package io.openbeta.data.area

interface AreaDownloadService {

  suspend fun downloadArea(
    ancestors: List<String>,
    areaId: String,
    includeImages: Boolean,
  )
}
