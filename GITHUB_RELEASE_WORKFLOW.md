# GitHub Actions Workflow - V-Tune 3.O Auto Debug APK Release

## Overview
Automated CI/CD workflow for building and publishing Debug APK releases to GitHub.

## Triggers
- Push to `main` or `master` branch
- Manual dispatch (workflow_dispatch)

## Permissions
- `contents: write` - Required for creating GitHub releases and uploading APKs

## Jobs: auto-build-release

### Concurrency
- Group: `vtune-auto-release`
- Does not cancel existing runs

### Steps Summary

1. **Checkout Source** (`actions/checkout@v4`)
   - `fetch-depth: 0` - Fetches complete history and tags

2. **Setup Java 17** (`actions/setup-java@v4`)
   - Distribution: temurin
   - Java version: 17

3. **Setup Gradle** (`gradle/actions/setup-gradle@v4`)

4. **Generate New Version** (bash script)
   - Fetches all Git tags
   - Finds latest semver tag (e.g., `1.0.13`)
   - Increments patch version
   - Outputs `VERSION` and `TAG` variables

3. **Clean Project** (`./gradlew --no-daemon clean`)

4. **Build Fresh Debug APK** (`./gradlew --no-daemon assembleDebug`)

5. **Prepare APK** (bash)
   - Creates `release/` directory
   - Finds debug APK in build outputs
   - Copies to `release/V-Tune-3.O-debug-{VERSION}.apk`
   - Generates `SHA256SUMS.txt`

6. **Publish GitHub Release** (`softprops/action-gh-release@v2`)
   - `tag_name`: From version step
   - `target_commitish`: Git SHA
   - `name`: `V-Tune 3.O {VERSION}`
   - `body`: Release notes with version, build number, commit, build type
   - `files`: APK and SHA256SUMS
   - `draft: false`, `prerelease: true`, `make_latest: false`

7. **Verify Release** (`gh release view`)
   - Uses `GH_TOKEN` (github.token)
   - Views released tag and checks assets

## Integration Notes
- Compatible with existing `GitHubUpdateChecker` and `GitHubApkDownloader` code
- Versioning scheme: Semantic versioning with automatic patch increment
- Release notes automatically include build metadata (run number, commit SHA)
- APKs are marked as `prerelease: true` for testing before final release