package com.michealia0091.miniprojek3

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.michealia0091.miniprojek3.ui.screen.MainScreen
import com.michealia0091.miniprojek3.ui.theme.MiniProjek3Theme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            MiniProjek3Theme {
                MainScreen()
            }
        }
    }
}