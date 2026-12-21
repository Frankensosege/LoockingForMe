package com.frankensosege.loockingforme.data.db

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.Update
import com.frankensosege.loockingforme.data.model.FaceFeature
import com.frankensosege.loockingforme.data.model.PhotoItem
import com.frankensosege.loockingforme.data.model.PhotoList
import kotlinx.coroutines.flow.Flow

// ─── DAOs ─────────────────────────────────────────────────────────────────────

@Dao
interface PhotoListDao {

    @Query("SELECT * FROM photo_lists ORDER BY is_unclassified ASC, created_at DESC")
    fun getAllLists(): Flow<List<PhotoList>>

    @Query("SELECT * FROM photo_lists WHERE id = :id LIMIT 1")
    suspend fun getListById(id: Long): PhotoList?

    /** 미분류 목록 조회 */
    @Query("SELECT * FROM photo_lists WHERE is_unclassified = 1 LIMIT 1")
    suspend fun getUnclassifiedList(): PhotoList?

    /** 일반 목록(미분류 제외) 전체 조회 — 재분류 목록 선택용 */
    @Query("SELECT * FROM photo_lists WHERE is_unclassified = 0 ORDER BY created_at DESC")
    suspend fun getClassifiedLists(): List<PhotoList>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertList(list: PhotoList): Long

    @Update
    suspend fun updateList(list: PhotoList)

    @Delete
    suspend fun deleteList(list: PhotoList)

    @Query("DELETE FROM photo_lists WHERE id = :id")
    suspend fun deleteListById(id: Long)
}

@Dao
interface PhotoItemDao {

    @Query("SELECT * FROM photo_items WHERE list_id = :listId ORDER BY similarity_score DESC")
    fun getItemsByListId(listId: Long): Flow<List<PhotoItem>>

    @Query("SELECT COUNT(*) FROM photo_items WHERE list_id = :listId")
    fun countByListIdFlow(listId: Long): Flow<Int>

    @Query("SELECT COUNT(*) FROM photo_items WHERE list_id = :listId")
    suspend fun countByListId(listId: Long): Int

    /** 특정 파일 URI가 분류된 목록 ID 집합 반환 (미분류 판별용) */
    @Query("SELECT DISTINCT list_id FROM photo_items WHERE file_uri = :fileUri AND list_id != :excludeListId")
    suspend fun getListIdsByFileUri(fileUri: String, excludeListId: Long): List<Long>

    /** 특정 파일 URI들이 일반 목록에 하나라도 존재하는지 확인 */
    @Query("""
        SELECT DISTINCT pi.file_uri 
        FROM photo_items pi
        INNER JOIN photo_lists pl ON pi.list_id = pl.id
        WHERE pl.is_unclassified = 0
          AND pi.file_uri IN (:fileUris)
    """)
    suspend fun getClassifiedFileUris(fileUris: List<String>): List<String>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<PhotoItem>)

    @Query("DELETE FROM photo_items WHERE list_id = :listId")
    suspend fun deleteByListId(listId: Long)

    @Query("DELETE FROM photo_items WHERE id IN (:ids)")
    suspend fun deleteByIds(ids: List<Long>)

    /** 미분류 목록에서 분류된 파일 제거 */
    @Query("""
        DELETE FROM photo_items 
        WHERE list_id = :unclassifiedListId 
          AND file_uri IN (:classifiedUris)
    """)
    suspend fun removeFromUnclassified(unclassifiedListId: Long, classifiedUris: List<String>)

    /** 선택 항목 조회 (재분류용) */
    @Query("SELECT * FROM photo_items WHERE id IN (:ids)")
    suspend fun getItemsByIds(ids: List<Long>): List<PhotoItem>

    /** 특정 목록의 모든 파일 URI 조회 (미분류 정리용) */
    @Query("SELECT file_uri FROM photo_items WHERE list_id = :listId")
    suspend fun getFileUrisByListId(listId: Long): List<String>
}

@Dao
interface FaceFeatureDao {

    @Query("SELECT * FROM face_features WHERE list_id = :listId LIMIT 1")
    suspend fun getFeatureByListId(listId: Long): FaceFeature?

    @Query("SELECT * FROM face_features WHERE list_id = :listId LIMIT 1")
    fun getFeatureByListIdFlow(listId: Long): Flow<FaceFeature?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFeature(feature: FaceFeature): Long

    @Query("DELETE FROM face_features WHERE list_id = :listId")
    suspend fun deleteByListId(listId: Long)
}

// ─── Database ─────────────────────────────────────────────────────────────────

/**
 * 앱 메인 Room DB (v7)
 * v4 → v5: photo_lists에 is_unclassified 컬럼 추가
 * v5 → v6: face_features.list_id에 unique 인덱스 추가 (목록당 얼굴 1개 보장)
 * v6 → v7: 얼굴 모델 교체(FaceNet → AuraFace)로 기존 임베딩 비호환 → face_features 초기화
 */
@Database(
    entities     = [PhotoList::class, PhotoItem::class, FaceFeature::class],
    version      = 7,
    exportSchema = true,
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun photoListDao(): PhotoListDao
    abstract fun photoItemDao(): PhotoItemDao
    abstract fun faceFeatureDao(): FaceFeatureDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        private val MIGRATION_3_4 = object : androidx.room.migration.Migration(3, 4) {
            override fun migrate(database: androidx.sqlite.db.SupportSQLiteDatabase) {
                database.execSQL("DROP INDEX IF EXISTS `index_photo_items_file_uri`")
                database.execSQL(
                    "CREATE UNIQUE INDEX IF NOT EXISTS `index_photo_items_list_id_file_uri` " +
                    "ON `photo_items` (`list_id`, `file_uri`)"
                )
            }
        }

        private val MIGRATION_4_5 = object : androidx.room.migration.Migration(4, 5) {
            override fun migrate(database: androidx.sqlite.db.SupportSQLiteDatabase) {
                database.execSQL(
                    "ALTER TABLE photo_lists ADD COLUMN is_unclassified INTEGER NOT NULL DEFAULT 0"
                )
            }
        }

        private val MIGRATION_5_6 = object : androidx.room.migration.Migration(5, 6) {
            override fun migrate(database: androidx.sqlite.db.SupportSQLiteDatabase) {
                // face_features 기존 중복 데이터 정리 (list_id별 최신 1개만 보존)
                database.execSQL("""
                    DELETE FROM face_features
                    WHERE id NOT IN (
                        SELECT MAX(id) FROM face_features GROUP BY list_id
                    )
                """.trimIndent())
                // list_id unique 인덱스 생성
                database.execSQL(
                    "CREATE UNIQUE INDEX IF NOT EXISTS `index_face_features_list_id` " +
                    "ON `face_features` (`list_id`)"
                )
            }
        }

        /**
         * 얼굴 인식 모델 교체(FaceNet 160 → AuraFace 112)
         * 임베딩 차원(512)은 같지만 임베딩 공간이 달라 기존 샘플과 비교하면 결과가 무의미하므로
         * 저장된 얼굴 샘플만 삭제한다. 목록/분류 결과(photo_lists, photo_items)는 유지한다.
         */
        private val MIGRATION_6_7 = object : androidx.room.migration.Migration(6, 7) {
            override fun migrate(database: androidx.sqlite.db.SupportSQLiteDatabase) {
                database.execSQL("DELETE FROM face_features")
            }
        }

        fun getInstance(context: Context): AppDatabase =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "lfmf_app.db",
                )
                    .addMigrations(MIGRATION_3_4, MIGRATION_4_5, MIGRATION_5_6, MIGRATION_6_7)
                    .fallbackToDestructiveMigration()
                    .build()
                    .also { INSTANCE = it }
            }
    }
}
