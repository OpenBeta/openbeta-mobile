[![License](https://img.shields.io/github/license/OpenBeta/openbeta-mobile)](LICENSE)

### Project Overview
OpenBeta Mobile a mobile client for the [OpenBeta Climbing Route Catalog](https://github.com/OpenBeta/openbeta-graphql). The project is a [Kotlin Multiplatform](https://www.jetbrains.com/kotlin-multiplatform/) project using [Compose Multiplatform](https://www.jetbrains.com/compose-multiplatform/) for the UI. The codebase is written entirely in Kotlin and apart from the map view, nearly all the code is shared between iOS and Android. 

### Install on Android without the Play Store
Android [releases](https://github.com/OpenBeta/openbeta-mobile/releases) include a signed APK named `openbeta-<version>.apk`. It has the same signature as the Play Store version, so you can install one over the other as a normal update and keep your data.

To get updates automatically, add the app to [Obtainium](https://github.com/ImranR98/Obtainium):

1. Add an app with the source URL `https://github.com/OpenBeta/openbeta-mobile`.
2. Set **Filter release titles by regex** to `Android`, since iOS releases are in the same repository.
3. Set **Version regex** to `\d+\.\d+\.\d+`.

To check that an APK is genuine, run `apksigner verify --print-certs openbeta-<version>.apk` and compare the SHA-256 digest of the certificate with this fingerprint:
```
8E:38:28:3A:23:35:D3:08:57:4F:D2:33:42:33:A4:87:2D:16:6F:E0:DF:16:85:5A:7D:D6:E5:8D:DE:12:5B:D3
```
`apksigner` prints the digest in lowercase without colons.

### Want to help?
This project was developed and is maintained entirely by volunteer effort. Fellow climbers and software engineers donate their time and skills to support and give back to the climbing community. If you are interested in helping this project be succesful, please reach out on [Discord](https://discord.gg/xcWha22BhT)! 

### Architecture 
The App architecture can roughly be divided into two main layers, the Data layer and the UI layer. 

```mermaid
flowchart LR
  subgraph Data
    Apollo[Apollo / GraphQL] --> DataSource[Data Source]
    Room[(Room)] --> DataSource
    DataSource -->|ErrorOr| Repository
  end
  subgraph UI
    UiModel -->|UiState| Screen
    Screen -->|UiAction| UiModel
    UiModel --> Navigator
    Navigator -->|NavKey| BackStack[Back Stack]
  end
  Repository -->|Flow| UiModel
```

The data layer has two major components: Repositories and Data Sources. Data sources are generally a lightweight wrapper around either Room, Android's SQL wrapper, or Apollo, the GraphQL client we use. The main job of Data Sources is to catch exceptions and map them to our custom `Error` sealed class and to wrap the resulting data in an `ErrorOr` result ([kotlin-result](https://github.com/michaelbull/kotlin-result)). This nicely separates out third party integrations from the core logic of our app and allows us to avoid using try/catch blocks throughout the UI layer. Repositories provide a layer of abstraction on top of Data Sources that allows consumers to be ignorant of whether data comes from the network or from a local source. Repositories can also combine data from multiple sources and they are responsible for defining which Dispatcher async operations run on. Wherever data can change, repositories expose it as an observable `Flow` so the UI updates automatically.

The UI layer is built from Compose-based presenters on [Navigation 3](https://developer.android.com/guide/navigation/navigation-3). Each screen has the following pieces:

- **NavKey**: a `@Serializable` `NavKey` that identifies the destination and holds its arguments.
- **UiState**: an immutable data class describing everything the screen renders, plus an `onAction` callback. Loadable content is a sealed `XContent` interface that generally follows the LCE (Loading, Content, Error) pattern.
- **UiAction**: a sealed interface of every user interaction on the screen.
- **UiModel**: the presenter. Its `@Composable produceState()` function reads data from the Data layer and returns the current `UiState`.
- **Navigator**: a small class that turns navigation requests into `NavKey`s, so the UiModel never touches the back stack directly.
- **Screen**: a composable `XScreen(uiState)` that lays out the UI. It only reads the `UiState` and sends `UiAction`s back through `onAction`.

The UI layer follows a unidirectional flow of data. The Screen can never modify the `UiState`; it sends an action, and the UiModel produces a new state.

UiModels are written declaratively. Repositories expose `Flow`s, and the UiModel collects them with `collectAsRetainedStateWithLifecycle` and derives its content from the latest values. Avoid `combine`, `launchIn`, `LaunchedEffect` loads and helper functions inside `produceState()`. State that must survive leaving and returning to the screen is held with `retain {}`. Only actions that call suspend functions launch a coroutine, using the scope from `retainCoroutineScope()`.

Every screen is registered in its feature's Koin module with `navDestination`, which wires the Navigator to the back stack and injects the UiModel.

A typical screen looks like this:
```kotlin
@Serializable
data object BookmarksNavKey : NavKey

internal data class BookmarksUiState(
  val content: BookmarksContent,
  val onAction: (BookmarksUiAction) -> Unit,
) : UiState

internal sealed interface BookmarksContent {

  data object Loading : BookmarksContent

  data class Loaded(
    val bookmarks: List<Bookmark>,
  ) : BookmarksContent

  data object Error : BookmarksContent
}

internal sealed interface BookmarksUiAction : UiAction {

  data object BackClick : BookmarksUiAction

  data class BookmarkClick(val bookmark: Bookmark) : BookmarksUiAction

  data class DeleteBookmark(val id: String) : BookmarksUiAction

  data object RetryClick : BookmarksUiAction
}

internal class BookmarksNavigator(
  private val onGoBack: () -> Unit,
  private val onGoToArea: (AreaNavKey) -> Unit,
) {
  fun goBack() = onGoBack()

  fun goToArea(
    id: String,
    name: String,
  ) = onGoToArea(
    AreaNavKey(
      id = id,
      name = name,
    ),
  )
}

internal class BookmarksUiModel(
  private val navigator: BookmarksNavigator,
  private val bookmarkRepository: BookmarkRepository,
) : UiModel<BookmarksUiState> {

  @Composable
  override fun produceState(): BookmarksUiState {
    val scope = retainCoroutineScope()
    var retryCount by retain { mutableIntStateOf(0) }
    // Changing retryCount recreates the flow
    val bookmarksResult by collectAsRetainedStateWithLifecycle(
      retryCount,
      initialValue = null,
    ) {
      bookmarkRepository.bookmarks
    }

    val content = bookmarksResult?.fold(
      success = { bookmarks -> BookmarksContent.Loaded(bookmarks = bookmarks) },
      failure = { BookmarksContent.Error },
    ) ?: BookmarksContent.Loading

    return BookmarksUiState(
      content = content,
      onAction = { action ->
        when (action) {
          BackClick -> navigator.goBack()
          is BookmarkClick -> navigator.goToArea(
            id = action.bookmark.id,
            name = action.bookmark.name,
          )

          is DeleteBookmark -> scope.launch { bookmarkRepository.removeBookmark(action.id) }
          RetryClick -> retryCount++
        }
      },
    )
  }
}

@Composable
internal fun BookmarksScreen(uiState: BookmarksUiState) {
  // Your composable UI code would go here
}

internal val bookmarksModule = module {
  navDestination<BookmarksNavKey> { navKey, backStack ->
    val navigator = BookmarksNavigator(
      onGoBack = dropUnlessResumed { backStack.removeLastOrNull() },
      onGoToArea = dropUnlessResumed { areaNavKey: AreaNavKey -> backStack.add(areaNavKey) },
    )
    val uiModel = koinInject<BookmarksUiModel> { parametersOf(navigator) }

    BookmarksScreen(uiState = uiModel.produceState())
  }

  factory<BookmarksUiModel> { parameters ->
    BookmarksUiModel(
      navigator = parameters.get<BookmarksNavigator>(),
      bookmarkRepository = get<BookmarkRepository>(),
    )
  }
}
```

### Local Backend
The app talks to the production API (`https://api.openbeta.io/`) by default. To test changes that write data, such as adding climbs, point a debug build at a local [openbeta-graphql](https://github.com/OpenBeta/openbeta-graphql) server instead.

1. Start the server with authentication bypassed. Every request then runs as a test user with editor permissions, so you don't need to sign in to the app.
   ```
   docker compose up -d
   yarn seed-db
   LOCAL_DEV_BYPASS_AUTH=true yarn serve-dev
   ```
2. Add the server URL to `local.properties`. Use `http://10.0.2.2:4000/` for the Android emulator or `http://localhost:4000/` for the iOS simulator.
   ```
   OPENBETA_API_URL=http://10.0.2.2:4000/
   ```
3. Rebuild and run the debug app. Responses from the local server are cached separately from production data.

Notes:
- Search still uses the production search index, so search results may link to areas or climbs that don't exist in your local database.
- Remove `OPENBETA_API_URL` from `local.properties` before building a release, or the release will point at your local server.

### Style Guide
The code generally follows the [official Kotlin Styleguide](https://kotlinlang.org/docs/coding-conventions.html) with some small exceptions. This is configured with [EditorConfig](https://editorconfig.org/) so be sure to enable this in your IDE. Formatting and style is enforce by [Ktlint](https://github.com/pinterest/ktlint) on every PR via a Github Actions workflow. You can automatically format your code by running `./gradlew ktlintformat`. 

A pre-commit hook runs Ktlint and Detekt before each commit that touches Kotlin files. Enable it once per clone with `git config core.hooksPath .githooks`.

### Contributing
When contributing, please follow the [Conventional Commits](https://www.conventionalcommits.org/en/v1.0.0/) format for commit naming and descriptions. Branch names follow the same format, but use a / rather than :. For example the branch `feat/add-bookmarks-screen` might have a commit `feat: Setup bookmarks repository`. The following scopes are used for commits.
```
feat -> A new feature or enhancement
build -> Build script changes
chore -> Refactoring or code cleanup
fix -> A bug fix
documentation -> Documentation or readme changes
```
If none of these scopes fit, feel free to file an issue to propose a new scope. 
Please keep PRs and commits small and use multiple commits per PR if necessary. Provide detailed descriptions for PR and commit messages.
