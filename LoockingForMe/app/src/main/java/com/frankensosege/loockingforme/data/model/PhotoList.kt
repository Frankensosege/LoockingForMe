package com.frankensosege.loockingforme.data.model

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * 사진 분류 목록 엔티티
 * - 메인 화면에서 '+' 버튼으로 추가되는 목록
 */
@Entity(tableName = "photo_lists")
data class PhotoList(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    /** 목록 이름 */
    @ColumnInfo(name = "name")
    val name: String,

    /** 탐색 대상 디렉토리 URI (SAF URI 문자열, 기본값은 설정 화면에서 지정) */
    @ColumnInfo(name = "source_dir_uri")
    val sourceDirUri: String = "",

    /** 생성 타임스탬프 */
    @ColumnInfo(name = "created_at")
    val createdAt: Long = System.currentTimeMillis(),

    /** 마지막 스캔 타임스탬프 */
    @ColumnInfo(name = "last_scanned_at")
    val lastScannedAt: Long = 0L,

    /** 스캔 완료 여부 */
    @ColumnInfo(name = "is_scanned")
    val isScanned: Boolean = false,

    /** 미분류 목록 여부 — true이면 시스템 생성 미분류 목록 */
    @ColumnInfo(name = "is_unclassified")
    val isUnclassified: Boolean = false,
)
