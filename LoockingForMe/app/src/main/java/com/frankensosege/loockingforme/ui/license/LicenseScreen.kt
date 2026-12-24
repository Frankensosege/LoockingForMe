package com.frankensosege.loockingforme.ui.license

import android.annotation.SuppressLint
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.frankensosege.loockingforme.LoockingForMeApp
import com.frankensosege.loockingforme.data.strings.AppStrings
import com.frankensosege.loockingforme.data.strings.StringsRepository
import com.frankensosege.loockingforme.ui.theme.LoockingForMeTheme

/** 오픈소스 라이선스 화면 (설정 화면에서 진입) */
@SuppressLint("ComposeViewModelInjection")
@Composable
fun LicenseScreen(
    modifier: Modifier = Modifier,
    onNavigateBack: () -> Unit,
) {
    val context = LocalContext.current
    val app = context.applicationContext as LoockingForMeApp
    val vm: LicenseViewModel = viewModel(
        factory = LicenseViewModel.Factory(
            stringsRepository = StringsRepository(app.stringsDatabase.stringsDao()),
            appContext        = context.applicationContext,
        ),
    )
    val uiState by vm.uiState.collectAsStateWithLifecycle()

    LicenseScreenContent(
        strings        = uiState.strings,
        modifier       = modifier,
        onNavigateBack = onNavigateBack,
    )
}

@Composable
private fun LicenseScreenContent(
    strings: AppStrings,
    modifier: Modifier = Modifier,
    onNavigateBack: () -> Unit
) {
    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text  = strings.settingOssLicenses,
                        style = MaterialTheme.typography.titleLarge,
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector        = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = strings.licenseBack,
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor    = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                ),
            )
        },
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            contentPadding      = PaddingValues(
                horizontal = 16.dp,
                vertical   = 12.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item(key = "header_model") { SectionHeader(title = strings.licenseSectionModel) }
            items(items = modelLicenses, key = { "model_${it.name}" }) { entry ->
                LicenseItem(entry = entry)
            }
            item(key = "mlkit_notice") {
                Text(
                    text  = strings.licenseMlKitNotice,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            item(key = "divider") { HorizontalDivider() }

            item(key = "header_library") { SectionHeader(title = strings.licenseSectionLibrary) }
            items(items = libraryLicenses, key = { "lib_${it.name}" }) { entry ->
                LicenseItem(entry = entry)
            }
        }
    }
}

@Composable
private fun SectionHeader(title: String, modifier: Modifier = Modifier) {
    Text(
        text       = title,
        modifier   = modifier,
        style      = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.SemiBold,
        color      = MaterialTheme.colorScheme.primary,
    )
}

@Composable
private fun LicenseItem(entry: LicenseEntry, modifier: Modifier = Modifier) {
    val uriHandler = LocalUriHandler.current
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        Text(
            text       = entry.name,
            style      = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.Medium,
        )
        Text(
            text  = entry.owner,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            text           = entry.license,
            style          = MaterialTheme.typography.bodyMedium,
            color          = MaterialTheme.colorScheme.primary,
            textDecoration = TextDecoration.Underline,
            modifier       = Modifier
                .clickable { uriHandler.openUri(entry.licenseUrl) },
        )
        Text(
            text           = entry.url,
            style          = MaterialTheme.typography.bodySmall,
            color          = MaterialTheme.colorScheme.onSurfaceVariant,
            textDecoration = TextDecoration.Underline,
            modifier       = Modifier
                .clickable { uriHandler.openUri(entry.url) },
        )
    }
}

// ─── Preview ──────────────────────────────────────────────────────────────────

@Preview(showBackground = true, name = "LicenseScreen")
@Composable
private fun LicenseScreenPreview() {
    LoockingForMeTheme {
        Surface {
            LicenseScreenContent(
                strings        = AppStrings.defaultStrings,
                onNavigateBack = {},
            )
        }
    }
}
