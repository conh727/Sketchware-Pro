package pro.sketchware.data.projects

import android.content.Context
import android.util.Log
import androidx.room.ColumnInfo
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.withTransaction
import a.a.a.lC
import a.a.a.yB
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import java.util.HashMap

class ProjectIndexStore(context: Context) {
    private val database = ProjectIndexDatabase.getInstance(context.applicationContext)
    private val dao = database.projectIndexDao()
    private val gson = Gson()
    private val projectMapType = object : TypeToken<HashMap<String, Any?>>() {}.type

    suspend fun loadCachedProjects(): ArrayList<HashMap<String, Any?>> {
        return try {
            dao.getAllProjects()
                .mapNotNull(::toProjectMap)
                .toCollection(ArrayList())
        } catch (exception: Exception) {
            Log.w(TAG, "Failed to read Room project index", exception)
            arrayListOf()
        }
    }

    suspend fun rebuildProjectIndex(): ArrayList<HashMap<String, Any?>> {
        val projects = ArrayList<HashMap<String, Any?>>()
        for (project in lC.a()) {
            projects.add(HashMap(project))
        }
        saveProjects(projects)
        return projects
    }

    suspend fun saveProjects(projects: List<HashMap<String, Any?>>) {
        try {
            database.withTransaction {
                dao.clearProjects()
                if (projects.isNotEmpty()) {
                    dao.upsertProjects(projects.map(::toEntity))
                }
            }
        } catch (exception: Exception) {
            Log.w(TAG, "Failed to write Room project index", exception)
        }
    }

    suspend fun invalidate() {
        try {
            dao.clearProjects()
        } catch (exception: Exception) {
            Log.w(TAG, "Failed to clear Room project index", exception)
        }
    }

    private fun toEntity(project: HashMap<String, Any?>): ProjectIndexEntity {
        val scId = yB.c(project, "sc_id")
        return ProjectIndexEntity(
            scId = scId,
            sortId = scId.toIntOrNull() ?: 0,
            workspaceName = yB.c(project, "my_ws_name"),
            appName = yB.c(project, "my_app_name"),
            packageName = yB.c(project, "my_sc_pkg_name"),
            versionName = yB.c(project, "sc_ver_name"),
            versionCode = yB.c(project, "sc_ver_code"),
            hasCustomIcon = yB.a(project, "custom_icon"),
            rawJson = gson.toJson(project),
            indexedAt = System.currentTimeMillis()
        )
    }

    private fun toProjectMap(entity: ProjectIndexEntity): HashMap<String, Any?>? {
        return try {
            gson.fromJson<HashMap<String, Any?>>(entity.rawJson, projectMapType)
        } catch (exception: Exception) {
            Log.w(TAG, "Failed to parse cached project ${entity.scId}", exception)
            hashMapOf(
                "sc_id" to entity.scId,
                "my_ws_name" to entity.workspaceName,
                "my_app_name" to entity.appName,
                "my_sc_pkg_name" to entity.packageName,
                "sc_ver_name" to entity.versionName,
                "sc_ver_code" to entity.versionCode,
                "custom_icon" to entity.hasCustomIcon
            )
        }
    }

    companion object {
        private const val TAG = "ProjectIndexStore"
    }
}

@Entity(tableName = "project_index")
data class ProjectIndexEntity(
    @PrimaryKey
    @ColumnInfo(name = "sc_id")
    val scId: String,
    @ColumnInfo(name = "sort_id", index = true)
    val sortId: Int,
    @ColumnInfo(name = "workspace_name")
    val workspaceName: String,
    @ColumnInfo(name = "app_name")
    val appName: String,
    @ColumnInfo(name = "package_name")
    val packageName: String,
    @ColumnInfo(name = "version_name")
    val versionName: String,
    @ColumnInfo(name = "version_code")
    val versionCode: String,
    @ColumnInfo(name = "has_custom_icon")
    val hasCustomIcon: Boolean,
    @ColumnInfo(name = "raw_json")
    val rawJson: String,
    @ColumnInfo(name = "indexed_at")
    val indexedAt: Long
)

@Dao
interface ProjectIndexDao {
    @Query("SELECT * FROM project_index ORDER BY sort_id DESC")
    suspend fun getAllProjects(): List<ProjectIndexEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProjects(projects: List<ProjectIndexEntity>)

    @Query("DELETE FROM project_index")
    suspend fun clearProjects()
}

@Database(
    entities = [ProjectIndexEntity::class],
    version = 1,
    exportSchema = false
)
abstract class ProjectIndexDatabase : RoomDatabase() {
    abstract fun projectIndexDao(): ProjectIndexDao

    companion object {
        @Volatile
        private var instance: ProjectIndexDatabase? = null

        fun getInstance(context: Context): ProjectIndexDatabase {
            return instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    ProjectIndexDatabase::class.java,
                    DATABASE_NAME
                )
                    .fallbackToDestructiveMigration(false)
                    .build()
                    .also { instance = it }
            }
        }

        private const val DATABASE_NAME = "project_index.db"
    }
}
