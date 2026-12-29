package com.frankensosege.loockingforme.ui.license

/**
 * 오픈소스 라이선스 고지 항목
 *
 * - 앱에 포함(배포)되는 모델/라이브러리만 기재 (테스트·린트 전용 도구는 제외)
 * - 새 모델/라이브러리를 추가하면 이 목록과 assets/README_MODEL.txt를 함께 갱신할 것
 */
data class LicenseEntry(
    val name: String,
    val owner: String,
    val license: String,
    val url: String,
    val licenseUrl: String,
)

private const val APACHE_2_0_NAME = "Apache License 2.0"
private const val APACHE_2_0_URL  = "https://www.apache.org/licenses/LICENSE-2.0"

/** AI 모델 (얼굴 감지 / 얼굴 임베딩) */
val modelLicenses: List<LicenseEntry> = listOf(
    LicenseEntry(
        name       = "AuraFace-v1",
        owner      = "fal.ai",
        license    = APACHE_2_0_NAME,
        url        = "https://huggingface.co/fal/AuraFace-v1",
        licenseUrl = APACHE_2_0_URL,
    ),
    LicenseEntry(
        name       = "AuraFace-v1 TFLite (auraface_v1_glintr100_wi8.tflite)",
        owner      = "eungsang (converted from fal.ai AuraFace-v1)",
        license    = APACHE_2_0_NAME,
        url        = "https://huggingface.co/eungsang/auraface-v1-tflite",
        licenseUrl = APACHE_2_0_URL,
    ),
    LicenseEntry(
        name       = "Google ML Kit - Face Detection",
        owner      = "Google LLC",
        license    = "ML Kit Terms of Service",
        url        = "https://developers.google.com/ml-kit",
        licenseUrl = "https://developers.google.com/ml-kit/terms",
    ),
)

/** 라이브러리 */
val libraryLicenses: List<LicenseEntry> = listOf(
    LicenseEntry(
        name       = "TensorFlow Lite / TensorFlow Lite Support",
        owner      = "The TensorFlow Authors",
        license    = APACHE_2_0_NAME,
        url        = "https://www.tensorflow.org/lite",
        licenseUrl = APACHE_2_0_URL,
    ),
    LicenseEntry(
        name       = "AndroidX (Core, Lifecycle, Activity, Navigation, Room, ExifInterface, DocumentFile)",
        owner      = "The Android Open Source Project",
        license    = APACHE_2_0_NAME,
        url        = "https://developer.android.com/jetpack/androidx",
        licenseUrl = APACHE_2_0_URL,
    ),
    LicenseEntry(
        name       = "Jetpack Compose (UI, Material 3, Material Icons)",
        owner      = "The Android Open Source Project",
        license    = APACHE_2_0_NAME,
        url        = "https://developer.android.com/jetpack/compose",
        licenseUrl = APACHE_2_0_URL,
    ),
    LicenseEntry(
        name       = "Kotlin / kotlinx.coroutines",
        owner      = "JetBrains s.r.o. and Kotlin contributors",
        license    = APACHE_2_0_NAME,
        url        = "https://kotlinlang.org",
        licenseUrl = APACHE_2_0_URL,
    ),
    LicenseEntry(
        name = "Google Mobile Ads SDK (AdMob)", owner = "Google LLC",
        license = "Google Mobile Ads SDK Terms of Service",
        url = "https://developers.google.com/admob/android/terms",
        licenseUrl = "https://developers.google.com/admob/android/terms",
    ),
    LicenseEntry(
        name = "Google Play In-App Updates (Play Core app-update)", owner = "Google LLC",
        license = "Play Core Software Development Kit Terms of Service",
        url = "https://developer.android.com/guide/playcore/in-app-updates",
        licenseUrl = "https://developer.android.com/guide/playcore/license",
    ),
    LicenseEntry(
        name       = "Coil",
        owner      = "Coil contributors",
        license    = APACHE_2_0_NAME,
        url        = "https://coil-kt.github.io/coil/",
        licenseUrl = APACHE_2_0_URL,
    ),
)
