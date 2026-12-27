package com.example.baitap2

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.baitap2.ui.navigation.TravelNavGraph
import com.example.baitap2.ui.theme.Baitap2Theme

/**
 * Single-Activity Entry Point tuân thủ nguyên lý Single Responsibility (SOLID).
 * Chỉ đảm nhiệm khởi tạo Edge-to-Edge Window và gắn kết cây giao diện Navigation Compose.
 */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val appContainer = (application as TravelApplication).container

        setContent {
            Baitap2Theme {
                TravelNavGraph(
                    repository = appContainer.travelRepository
                )
            }
        }
    }
}
