package com.example.brawlhub.backendconnection.backendmodels

import com.google.gson.annotations.SerializedName

data class ClanPlayersResponse(
    val level: Int,
    val name: String,
    val rank: String,
    val xp: Int,
    @SerializedName("join_date") val joinDate: Long,
    @SerializedName("brawlhalla_id") val brawlhallaId: Int
)