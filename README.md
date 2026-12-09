[![License](https://img.shields.io/github/license/OpenBeta/openbeta-mobile)](LICENSE)

### Project Overview
OpenBeta Mobile a mobile client for the [OpenBeta Climbing Route Catalog](https://github.com/OpenBeta/openbeta-graphql). The project is a [Kotlin Multiplatform](https://www.jetbrains.com/kotlin-multiplatform/) project using [Compose Multiplatform](https://www.jetbrains.com/compose-multiplatform/) for the UI. The codebase is written entirely in Kotlin and apart from the map view, nearly all the code is shared between iOS and Android. 

### Want to help?
This project was developed and is maintained entirely by volunteer effort. Fellow climbers and software engineers donate their time and skills to support and give back to the climbing community. If you are interested in helping this project be succesful, please reach out on [Discord](https://discord.gg/xcWha22BhT)! 

### Architecture 
The App architecture can roughly be divided into two main layers, the Data layer and the UI layer. 
<img width="446" alt="Screenshot 2024-10-28 at 4 21 52 PM" src="https://github.com/user-attachments/assets/39f4015a-c584-461e-a66d-d03cd16ca8a3">

The data layer has two major components: Repositories and Data Sources. Data sources are generally a lightweight wrapper around either Room, Android's SQL wrapper, or Apollo, the GraphQL client we use. The main job of Data Sources is to catch exceptions and map them to our custom `Error` sealed class and to wrap the resulting data in our `Result` class. This nicely separates out third party integrations from the core logic of our app and allows us to avoid using try/catch blocks throughout the UI layer. Repositories provide a layer of abstraction on top of Data Sources that allows consumers to be ignorant of whether data comes from the network or from a local source. Repositories can also combine data from multiple sources and they are responsible for defined which Dispatcher async operations run on. 

The UI Layer is comprised of ViewModels and Screens. ViewModels consume data from the Data layer and expose it via a `StateFlow` of ViewState objects. ViewState are immutable data classes (or sealed classes) that represent the current state of the view and generally follow the LCE (Loading, Content, Error) pattern. The Screen makes up what the user actually sees. It is a view made up of Composable functions that lay out the UI. The UI layer follows a unidirectional flow of data, where the Screen observes ViewState emissions from the ViewModel, but can never directly modify the ViewState in any way. It calls ui event methods on the ViewModel and the ViewModel then updates the ViewState accordingly. 

A typical screen looks like this
```
// This allows the various Composable functions to access the ActionHandler interface without "Prop Drilling" and passing many lambdas throughout the Composable heirarchy
private val LocalActionHandler = compositionLocalOf<BookmarksActionHandler> { } 

@Serializable
class BookmarksScreen : Screen {

  @Composable
  override fun Content() {
    // Get the ViewModel from Koin
    val viewModel = koinViewModel<BookmarksViewModel>()
    // Observe ViewState changes
    val viewState by viewModel.viewState.collectAsStateWithLifecycle()

    CompositionLocalProvider(LocalActionHandler provides viewModel) {

      BookmarksScaffold(viewState = viewState)
    }
  }

  @Composable
  internal fun BookmarksScaffold(viewState: BookmarksViewState) {
    // Your composable UI code would go here
  }
}

@Immutable
internal sealed interface BookmarksViewState {

  data object Loading : BookmarksViewState

  data class Content(
    val bookmarks: ImmutableList<Bookmark>,
  ) : BookmarksViewState

  data object Error : BookmarksViewState
}

internal interface BookmarksActionHandler {

  fun onBackClick() = Unit

  fun onBookmarkClick(bookmark: Bookmark) = Unit
}

internal class BookmarksViewModel(
  private val bookmarksRepository: BookmarkRepository,
  private val navigator: Navigator,
) : ViewModel(), BookmarksActionHandler {

  // Private backing value for the ViewState to prevent 
  private val _viewState = MutableStateFlow<BookmarksViewState>(Loading)
  val viewState = _viewState.asStateFlow()

  init {
    bookmarksRepository.bookmarks
      .onEach { results -> onBookmarkResults(results) }
      .launchIn(viewModelScope)
  }

  private fun onBookmarkResults(result: Result<List<Bookmark>>) = result.onSuccess(::onFetchBookmarksSuccess)
    .onFailure { onFetchBookmarksFailure() }

  private fun onFetchBookmarksSuccess(bookmarks: List<Bookmark>) = _viewState.update {
    Content(bookmarks = bookmarks)
  }

  fun onBackClick() = navigator.popBackStack()

  fun onBookmarkClick(bookmark: Bookmark) = navigate.navigate(AreaScreen( // etc...
}
```

### Style Guide
The code generally follows the [official Kotlin Styleguide](https://kotlinlang.org/docs/coding-conventions.html) with some small exceptions. This is configured with [EditorConfig](https://editorconfig.org/) so be sure to enable this in your IDE. Formatting and style is enforce by [Ktlint](https://github.com/pinterest/ktlint) on every PR via a Github Actions workflow. You can automatically format your code by running `./gradlew ktlintformat`. 

### Contributing
*NEVER COMMIT DIRECTLY TO DEVELOP!* Always create a pull request branched from DEVELOP so that your code can be reviewed and run our Ci pipeline before merging. 

When contributing, please follow the [Conventional Commits](https://www.conventionalcommits.org/en/v1.0.0/) format for commit naming and descriptions. Branch names follow the same format, but use a / rather than :. For example the branch `feat/add-bookmarks-screen` might have a commit `feat: Setup bookmarks repository`. The following scopes are used for commits.
```
feat -> A new feature or enhancement
build -> Build script changes
chore -> Refactoring or code cleanup
fix -> A bug fix
documentation -> Documentation or readme changes
```
If none of these scopes fit, feel free to file an issue to propose a new scope. 
Please keep PRs and commits small and use multiple commits per PR if necessary. Provide detailed descriptions for PR and commit messages. When merging _ALWAYS_ use "Merge Commit" and make sure all github workflows are passing before merging. Please get at least one review before merging. 
