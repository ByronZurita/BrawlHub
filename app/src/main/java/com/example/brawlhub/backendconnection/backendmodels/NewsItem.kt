package com.example.brawlhub.backendconnection.backendmodels

import com.google.gson.annotations.SerializedName

data class NewsItem(
    val id: Int,
    val title: String?,
    @SerializedName("contents") val content: String?, // JSON key is "contents"
    val date: String?,  // converted into UNIX timestamp
    val author: String?,
    val feedlabel: String?,
    val url: String?,
    val gid: String?,
    val img: String?
)
