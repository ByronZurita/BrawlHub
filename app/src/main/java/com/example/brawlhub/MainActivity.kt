package com.example.brawlhub

import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.annotation.RequiresApi
import com.example.brawlhub.ui.screens.common.AppNavigation
import androidx.work.*
import java.util.concurrent.TimeUnit
import com.example.brawlhub.backendconnection.ClanUpdateWorker


class MainActivity : ComponentActivity() {
    @RequiresApi(Build.VERSION_CODES.O)
    override fun onCreate(savedInstanceState: Bundle?) {

        val workRequest = PeriodicWorkRequestBuilder<ClanUpdateWorker>(24, TimeUnit.HOURS)
            .setConstraints(
                Constraints.Builder()
                    .setRequiredNetworkType(NetworkType.CONNECTED)
                    .build()
            )
            .build()

        WorkManager.getInstance(this).enqueueUniquePeriodicWork(
            "updateClanWork",
            ExistingPeriodicWorkPolicy.KEEP,
            workRequest
        )
        super.onCreate(savedInstanceState)
        setContent {
            AppNavigation()
        }
    }
}
