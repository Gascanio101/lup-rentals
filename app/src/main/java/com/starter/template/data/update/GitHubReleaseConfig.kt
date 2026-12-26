package com.starter.template.data.update

import com.starter.template.BuildConfig

/** Single place to retarget the in-app updater if Lup Rentals moves to its own repo. */
object GitHubReleaseConfig {
    val OWNER: String = BuildConfig.GITHUB_OWNER
    val REPO: String = BuildConfig.GITHUB_REPO
    val latestUrl: String = "https://api.github.com/repos/$OWNER/$REPO/releases/latest"
}
