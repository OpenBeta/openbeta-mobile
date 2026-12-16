package io.openbeta.data.testfixtures.remote

import io.openbeta.data.remote.AreaImagesQuery
import io.openbeta.data.remote.ClimbImagesQuery
import io.openbeta.data.remote.UserMediaQuery
import io.openbeta.data.remote.fragment.MediaFragment

/**
 * @return a page of the images of an area, where the cursor of each image is its id.
 */
fun areaImagesPage(
  images: List<MediaFragment>,
  hasNextPage: Boolean = false,
) = AreaImagesQuery.MediaPagination(
  __typename = "MediaPagination",
  areaUuid = "area-id",
  mediaConnection = AreaImagesQuery.MediaConnection(
    __typename = "MediaConnection",
    edges = images.map { image ->
      AreaImagesQuery.Edge(
        __typename = "MediaEdge",
        cursor = image.id,
        node = AreaImagesQuery.Node(
          __typename = "MediaWithTags",
          id = image.id,
          mediaFragment = image,
        ),
      )
    },
    pageInfo = AreaImagesQuery.PageInfo(
      __typename = "PageInfo",
      totalItems = images.size,
      hasNextPage = hasNextPage,
    ),
  ),
)

/**
 * @return a page of the images of a climb, where the cursor of each image is its id.
 */
fun climbImagesPage(
  images: List<MediaFragment>,
  hasNextPage: Boolean = false,
) = ClimbImagesQuery.MediaPagination(
  __typename = "MediaPagination",
  mediaConnection = ClimbImagesQuery.MediaConnection(
    __typename = "MediaConnection",
    edges = images.map { image ->
      ClimbImagesQuery.Edge(
        __typename = "MediaEdge",
        cursor = image.id,
        node = ClimbImagesQuery.Node(
          __typename = "MediaWithTags",
          id = image.id,
          mediaFragment = image,
        ),
      )
    },
    pageInfo = ClimbImagesQuery.PageInfo(
      __typename = "PageInfo",
      totalItems = images.size,
      hasNextPage = hasNextPage,
    ),
  ),
)

/**
 * @return a page of the images uploaded by a user, where the cursor of each image is its id.
 */
fun userImagesPage(
  images: List<MediaFragment>,
  hasNextPage: Boolean = false,
) = UserMediaQuery.GetUserMediaPagination(
  __typename = "UserMedia",
  mediaConnection = UserMediaQuery.MediaConnection(
    __typename = "MediaConnection",
    edges = images.map { image ->
      UserMediaQuery.Edge(
        __typename = "MediaEdge",
        cursor = image.id,
        node = UserMediaQuery.Node(
          __typename = "MediaWithTags",
          id = image.id,
          mediaFragment = image,
        ),
      )
    },
    pageInfo = UserMediaQuery.PageInfo(
      __typename = "PageInfo",
      hasNextPage = hasNextPage,
    ),
  ),
)
