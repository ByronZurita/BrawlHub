package com.example.brawlhub.backendconnection.backendmodels

data class PatchResponse(
    val id: Int,
    val version: String,
    val date: String,
    val disable: Boolean,
    val hide: Boolean,
    val current: Boolean
)
