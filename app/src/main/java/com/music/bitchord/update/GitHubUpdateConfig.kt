package com.music.bitchord.update

object GitHubUpdateConfig {
    const val OWNER = "videshkarmakar-hue"
    const val REPOSITORY = "V-Tune-3.O"

    const val API_URL =
        "https://api.github.com/repos/$OWNER/$REPOSITORY/releases/latest"

    const val RELEASE_URL =
        "https://github.com/$OWNER/$REPOSITORY/releases/latest"

    const val CHECK_ON_LAUNCH = true
    const val MANDATORY_UPDATE = true
}