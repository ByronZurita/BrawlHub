package com.example.brawlhub.data

data class PlayerActivitySnapshot(
    val brawlhallaId: Int,
    val name: String,
    val rank: String,
    val xp: Int,
    val joinDate: Long,
    val lastActiveTimestamp: Long,
    val inactiveDays: Int,
    val previousXp: Int? = null,
    val lastSnapshotTimestamp: Long
)
