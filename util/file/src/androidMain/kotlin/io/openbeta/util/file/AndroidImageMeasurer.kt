package io.openbeta.util.file

import android.graphics.BitmapFactory
import io.openbeta.util.common.error.Error
import io.openbeta.util.common.error.Error.IoError.InvalidFormat
import io.openbeta.util.common.log.log
import io.openbeta.util.common.result.Result
import kotlinx.io.RawSource
import kotlinx.io.asInputStream
import kotlinx.io.buffered
import java.io.IOException

internal class AndroidImageMeasurer : ImageMeasurer {

  override fun readImageSize(source: RawSource): Result<ImageSize> = try {
    log.d { "Measuring image" }

    source.buffered().asInputStream().use { inputStream ->
      val options = BitmapFactory.Options()
        .apply { inJustDecodeBounds = true }

      BitmapFactory.decodeStream(inputStream, null, options)

      if (options.outWidth <= 0 || options.outHeight <= 0) {
        log.e { "Invalid image format" }

        return Result.Failure(InvalidFormat)
      }

      Result.Success(
        ImageSize(
          width = options.outWidth,
          height = options.outHeight,
        ),
      )
    }
  } catch (e: IOException) {
    log.e(e) { "Error reading image size" }

    Result.Failure(Error.IoError.ReadError)
  } catch (e: OutOfMemoryError) {
    log.e(e) { "Error reading image size" }

    Result.Failure(Error.IoError.ReadError)
  }
}
