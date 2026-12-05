package com.seniorenlauncher.data.api

import retrofit2.http.GET

interface GitHubService {
    @GET("repos/$REPO/releases/latest")
    suspend fun getLatestRelease(): GitHubRelease

    companion object {
        /** Where this app's releases are published (see the release skill). */
        const val REPO = "yhurynovich/senioren-launcher-ru"
    }
}
