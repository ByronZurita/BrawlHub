package com.example.brawlhub.backendconnection.backendmodels

import com.google.gson.annotations.SerializedName

data class ClanSearchResult(
    @SerializedName("clan_id") val clanId: Int,
    @SerializedName("clan_name") val clanName: String,
    @SerializedName("clan_create_date") val clanCreateDate: Long,
    @SerializedName("clan_xp") val clanXp: Long,
    @SerializedName("updatetime") val updateTime: String,
    @SerializedName("nb") val playerCount: Int
)
