# Update Check Code Snippet

This is the code the user provided for checking updates using GitHubUpdateChecker.

## ✅ What's Correct

- Uses `GitHubUpdateChecker()` to check for updates
- Handles all `UpdateStatus` states: Available, ApkMissing, UpToDate, Error
- Gets the package version using `packageManager.getPackageInfo()`
- Uses `lifecycleScope.launch` for coroutine-based checking

## ⚠️ Issue - Suspend Function in when

The code has a **compilation error**: `val result = GitHubUpdateChecker().check(version)` is a `suspend fun` call, but it's used directly inside a `when` expression without proper coroutine context.

### Fix Options

**Option 1**: Use `async` + `await`:

```kotlin
lifecycleScope.launch {
    val version = packageManager
        .getPackageInfo(packageName, 0)
        .versionName ?: "1.0.0"

    // Launch the suspend function in a coroutine
    val job = lifecycleScope.launch {
        GitHubUpdateChecker().check(version)
    }

    when (val result = job.await()) {
        is UpdateStatus.Available -> {
            // Show update screen
        }
        UpdateStatus.ApkMissing -> {
            showUpdateMessage("Direct APK not available")
        }
        UpdateStatus.UpToDate -> {
            showUpdateMessage("App is up to date")
        }
        is UpdateStatus.Error -> {
            showUpdateMessage(result.message)
        }
    }
}
```

**Option 2**: Move the `when` inside the launched coroutine:

```kotlin
lifecycleScope.launch {
    val version = packageManager
        .getPackageInfo(packageName, 0)
        .versionName ?: "1.0.0"

    val result = withContext(Dispatchers.IO) {
        GitHubUpdateChecker().check(version)
    }

    when (result) {
        is UpdateStatus.Available -> { /* ... */ }
        UpdateStatus.ApkMissing -> { /* ... */ }
        UpdateStatus.UpToDate -> { /* ... */ }
        is UpdateStatus.Error -> { /* ... */ }
    }
}
```

## 📋 Note

The `GitHubUpdateChecker.check()` function already returns the correct `UpdateStatus` states:
- `Available` - has `ReleaseInfo` with version, notes, apkUrl
- `ApkMissing` - no APK found in release assets
- `UpToDate` - already on latest version
- `Error` - had an exception

All states are properly handled in the user's `when` expression - just need to fix the suspend function call context.