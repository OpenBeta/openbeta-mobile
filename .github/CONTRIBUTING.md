# Contributing to OpenBeta Mobile

Thanks for helping out! OpenBeta Mobile is maintained entirely by volunteer effort from fellow climbers and software engineers. Every contribution counts.

## Getting Started

Reach out on [Discord](https://discord.gg/xcWha22BhT) if you'd like to get involved before diving in.

## Branching

**Never commit directly to `develop`.** Always create a pull request branched from `develop` so your code can be reviewed and pass CI before merging.

Branch names follow Conventional Commits format using `/` as a separator:

```
feat/add-bookmarks-screen
fix/crash-on-login
chore/update-dependencies
```

## Commits

Follow [Conventional Commits](https://www.conventionalcommits.org/en/v1.0.0/) for all commit messages:

| Scope | When to use |
|-------|-------------|
| `feat` | A new feature or enhancement |
| `fix` | A bug fix |
| `build` | Build script changes |
| `chore` | Refactoring or code cleanup |
| `docs` | Documentation or README changes |
| `ci` | CI/CD workflow changes |

If none of these fit, file an issue to propose a new scope.

Keep commits small and focused. Use multiple commits per PR when it helps reviewers follow the change.

## Pull Requests

- Branch from `develop`
- Provide a clear title and description explaining the *why*, not just the *what*
- Keep PRs small — large PRs are hard to review well
- Ensure all CI checks pass before requesting review
- Get at least one approval before merging
- Always merge using **Merge Commit** (not squash or rebase)

## Code Style

The project follows the [Kotlin Style Guide](https://kotlinlang.org/docs/coding-conventions.html) with minor exceptions configured via [EditorConfig](https://editorconfig.org/). Enable EditorConfig support in your IDE.

Style is enforced by [Ktlint](https://github.com/pinterest/ktlint) on every PR. To auto-format locally:

```
./gradlew ktlintformat
```

## iOS Setup

iOS builds require a developer Team ID for local signing. Copy the example config and fill in your value:

```
cp ios/Configuration/Local.xcconfig.example ios/Configuration/Local.xcconfig
```

`Local.xcconfig` is gitignored and will never be committed.
