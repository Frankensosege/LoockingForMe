package com.frankensosege.loockingforme

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.frankensosege.loockingforme.ui.navigation.LoockingForMeNavHost
import com.frankensosege.loockingforme.ui.theme.LoockingForMeTheme

import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import com.frankensosege.loockingforme.data.strings.AppStrings
import com.frankensosege.loockingforme.utils.AdManager

/**
 * 앱 진입점 Activity
 * - Edge-to-edge 레이아웃 활성화
 * - Compose 전담 UI 설정
 * - 화면 흐름은 NavHost가 전담
 */
class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            LoockingForMeTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    LoockingForMeNavHost()
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun MainActivityPreview() {
    LoockingForMeTheme {
        Surface(modifier = Modifier.fillMaxSize()) {
            // 미리보기용 — NavHost 대신 빈 Surface
        }
    }
}
