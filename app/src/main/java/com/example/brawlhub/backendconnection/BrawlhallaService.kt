package com.example.brawlhub.backendconnection

import com.example.brawlhub.backendconnection.backendmodels.ClanInfoResponse
import com.example.brawlhub.backendconnection.backendmodels.ClanPlayersResponse
import com.example.brawlhub.backendconnection.backendmodels.ClanSearchResult
import com.example.brawlhub.backendconnection.backendmodels.NewsItem
import com.example.brawlhub.backendconnection.backendmodels.PatchResponse
import okhttp3.ResponseBody
import retrofit2.http.GET
import retrofit2.http.Query

interface BrawlhallaService {

    // DO NOT CHANGE

    @GET("newsHome")
    suspend fun getNews(@Query("count") count: Int = 20): List<NewsItem>

    @GET("getPatch.php")
    suspend fun getLatestPatch(): List<PatchResponse>

    @GET("searchClan.php")
    suspend fun searchClan(@Query("name") name: String): List<ClanSearchResult>

    @GET("clan.php")
    suspend fun getClanInfo(
        @Query("name") clanId: Int,
        @Query("patch") patch: Int
    ): ClanInfoResponse

    @GET("clanPlayers.php")
    suspend fun getClanPlayers(@Query("name") clanId: Int): List<ClanPlayersResponse>

    @GET("updatec.php")
    suspend fun updateClan(
        @Query("name") clanId: Int
    ): ResponseBody

    @GET("topClan.php")
    suspend fun getTopClans(): List<ClanSearchResult>
}
