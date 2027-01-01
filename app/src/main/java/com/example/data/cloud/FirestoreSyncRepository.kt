package com.example.data.cloud

import android.content.Context
import android.util.Log
import androidx.annotation.Keep
import com.example.R
import com.example.data.local.*
import com.google.firebase.Firebase
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.*
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

enum class OperationType(val value: String) {
    CREATE("create"),
    UPDATE("update"),
    DELETE("delete"),
    LIST("list"),
    GET("get"),
    WRITE("write"),
}

fun handleFirestoreError(exception: Throwable, operationType: OperationType, path: String?): String {
    val causes = generateSequence(exception) { it.cause }
    val rootError = causes.firstOrNull { it is FirebaseFirestoreException }
        ?: causes.firstOrNull { it !is CancellationException }
        ?: exception

    val currentUser = Firebase.auth.currentUser
    val providerInfoList = currentUser?.providerData?.map { provider ->
        JSONObject().apply {
            put("providerId", provider.providerId)
            put("email", provider.email)
        }
    } ?: emptyList()

    val authInfoJson = JSONObject().apply {
        put("userId", currentUser?.uid)
        put("email", currentUser?.email)
        put("emailVerified", currentUser?.isEmailVerified)
        put("tenantId", currentUser?.tenantId)
        put("providerInfo", JSONArray(providerInfoList))
    }

    val errorInfoJson = JSONObject().apply {
        put("error", rootError.message ?: rootError.toString())
        put("operationType", operationType.value)
        put("path", path)
        put("authInfo", authInfoJson)
    }

    val jsonString = errorInfoJson.toString()
    Log.e("FirestoreError", "Firestore Error: $jsonString")
    return jsonString
}

@Keep
@IgnoreExtraProperties
data class KhatmGroupDoc(
    @DocumentId val id: String = "",
    val ownerId: String = "",
    val title: String = "",
    val description: String = "",
    val inviteCode: String = "",
    val memberUids: List<String> = emptyList(),
    val completedJuz: List<Long> = emptyList(),
    val status: String = "ACTIVE",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CloudUserProfileDoc(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "",
    val language: String = "ar",
    val calcMethod: String = "UMM_AL_QURA",
    val asrMethod: String = "SHAFI",
    val hijriOffset: Long = 0L,
    val totalTasbih: Long = 0L,
    val qadaFastingRemaining: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

data class CloudBackupSummary(
    val syncedWorshipDays: Int,
    val syncedBookmarks: Int,
    val syncedCustomAdhkar: Int
)

class FirestoreSyncRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String {
        return auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")
    }

    fun observeKhatmGroups(userId: String): Flow<List<KhatmGroupDoc>> = flow {
        val uid = requireUserId()
        check(uid == userId) { "Signed-in user mismatch" }
        val path = "khatm_groups"
        emitAll(
            db.collection(path)
                .whereArrayContains("memberUids", uid)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(KhatmGroupDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun createKhatmGroup(title: String, description: String): Result<String> {
        val cleanTitle = title.trim().take(100)
        val cleanDesc = description.trim().take(300)
        if (cleanTitle.length < 2) {
            return Result.failure(IllegalArgumentException("Title must be at least 2 characters"))
        }
        val groupId = "khatm_${UUID.randomUUID().toString().replace("-", "").take(12)}"
        val path = "khatm_groups/$groupId"
        return try {
            val uid = requireUserId()
            val inviteCode = groupId.takeLast(6).uppercase()
            val payload = mapOf(
                "ownerId" to uid,
                "title" to cleanTitle,
                "description" to cleanDesc,
                "inviteCode" to inviteCode,
                "memberUids" to listOf(uid),
                "completedJuz" to emptyList<Int>(),
                "status" to "ACTIVE",
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            db.collection("khatm_groups").document(groupId).set(payload).await()
            Result.success(groupId)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun joinKhatmGroupById(groupId: String): Result<Unit> {
        val cleanId = groupId.trim()
        if (!cleanId.matches(Regex("^[a-zA-Z0-9_\\-]{4,128}$"))) {
            return Result.failure(IllegalArgumentException("Invalid group ID"))
        }
        val path = "khatm_groups/$cleanId"
        return try {
            val uid = requireUserId()
            db.collection("khatm_groups").document(cleanId).update(
                mapOf(
                    "memberUids" to FieldValue.arrayUnion(uid),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun toggleKhatmJuz(group: KhatmGroupDoc, juzNumber: Int): Result<Unit> {
        if (juzNumber !in 1..30) return Result.failure(IllegalArgumentException("Invalid Juz"))
        if (group.status == "COMPLETED") return Result.failure(IllegalStateException("Group already completed"))
        val path = "khatm_groups/${group.id}"
        return try {
            requireUserId()
            val updated = group.completedJuz.map { it.toInt() }.toMutableSet()
            if (juzNumber in updated) updated.remove(juzNumber) else updated.add(juzNumber)
            val sortedList = updated.sorted()
            val nextStatus = if (sortedList.size >= 30) "COMPLETED" else "ACTIVE"
            db.collection("khatm_groups").document(group.id).update(
                mapOf(
                    "completedJuz" to sortedList,
                    "status" to nextStatus,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteKhatmGroup(groupId: String): Result<Unit> {
        val path = "khatm_groups/$groupId"
        return try {
            requireUserId()
            db.collection("khatm_groups").document(groupId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun backupLocalDataToCloud(
        settings: UserSettings,
        worshipLogs: List<WorshipLogEntity>,
        bookmarks: List<QuranBookmarkEntity>,
        customAdhkar: List<CustomDhikrEntity>
    ): Result<CloudBackupSummary> {
        val uid = try {
            requireUserId()
        } catch (e: Exception) {
            return Result.failure(e)
        }
        val userPath = "users/$uid"
        return try {
            val userRef = db.collection("users").document(uid)
            val existingUser = userRef.get().await()
            val displayName = (auth.currentUser?.displayName?.takeIf { it.isNotBlank() } ?: "مستخدم محرابي").take(80)
            if (existingUser.exists()) {
                userRef.update(
                    mapOf(
                        "displayName" to displayName,
                        "language" to settings.language.code,
                        "calcMethod" to settings.calcMethod.key,
                        "asrMethod" to settings.asrMethod.key,
                        "hijriOffset" to settings.hijriOffset,
                        "totalTasbih" to settings.totalTasbihCount.coerceIn(0L, 100_000_000L),
                        "qadaFastingRemaining" to settings.qadaFastingRemaining.coerceIn(0, 1000),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                userRef.set(
                    mapOf(
                        "userId" to uid,
                        "displayName" to displayName,
                        "language" to settings.language.code,
                        "calcMethod" to settings.calcMethod.key,
                        "asrMethod" to settings.asrMethod.key,
                        "hijriOffset" to settings.hijriOffset,
                        "totalTasbih" to settings.totalTasbihCount.coerceIn(0L, 100_000_000L),
                        "qadaFastingRemaining" to settings.qadaFastingRemaining.coerceIn(0, 1000),
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }

            worshipLogs.take(60).forEach { log ->
                val safeKey = log.dateKey.replace(Regex("[^a-zA-Z0-9_\\-]"), "")
                if (safeKey.length in 8..20) {
                    val logRef = userRef.collection("worship_logs").document(safeKey)
                    val snap = logRef.get().await()
                    if (snap.exists()) {
                        logRef.update(
                            mapOf(
                                "fajrStatus" to log.fajrStatus,
                                "dhuhrStatus" to log.dhuhrStatus,
                                "asrStatus" to log.asrStatus,
                                "maghribStatus" to log.maghribStatus,
                                "ishaStatus" to log.ishaStatus,
                                "witrDone" to log.witrDone,
                                "duhaDone" to log.duhaDone,
                                "qiyamDone" to log.qiyamDone,
                                "fastingDone" to log.fastingDone,
                                "taraweehDone" to log.taraweehDone,
                                "tasbihCount" to log.tasbihCount.coerceIn(0, 100000),
                                "updatedAt" to FieldValue.serverTimestamp()
                            )
                        ).await()
                    } else {
                        logRef.set(
                            mapOf(
                                "userId" to uid,
                                "dateKey" to safeKey,
                                "fajrStatus" to log.fajrStatus,
                                "dhuhrStatus" to log.dhuhrStatus,
                                "asrStatus" to log.asrStatus,
                                "maghribStatus" to log.maghribStatus,
                                "ishaStatus" to log.ishaStatus,
                                "witrDone" to log.witrDone,
                                "duhaDone" to log.duhaDone,
                                "qiyamDone" to log.qiyamDone,
                                "fastingDone" to log.fastingDone,
                                "taraweehDone" to log.taraweehDone,
                                "tasbihCount" to log.tasbihCount.coerceIn(0, 100000),
                                "createdAt" to FieldValue.serverTimestamp(),
                                "updatedAt" to FieldValue.serverTimestamp()
                            )
                        ).await()
                    }
                }
            }

            bookmarks.take(100).forEach { bm ->
                val safeId = bm.bookmarkId.replace(Regex("[^a-zA-Z0-9_\\-]"), "_")
                val bmRef = userRef.collection("quran_bookmarks").document(safeId)
                val snap = bmRef.get().await()
                val noteValue = bm.note.trim().take(500).takeIf { it.isNotEmpty() }
                if (snap.exists()) {
                    val map = mutableMapOf<String, Any>(
                        "surahNumber" to bm.surahNumber.coerceIn(1, 114),
                        "surahName" to bm.surahName.take(80),
                        "ayahNumber" to bm.ayahNumber.coerceIn(1, 286),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                    if (noteValue != null) map["note"] = noteValue
                    bmRef.update(map).await()
                } else {
                    val map = mapOf(
                        "userId" to uid,
                        "surahNumber" to bm.surahNumber.coerceIn(1, 114),
                        "surahName" to bm.surahName.take(80),
                        "ayahNumber" to bm.ayahNumber.coerceIn(1, 286),
                        "note" to noteValue,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    ).filterValues { it != null }
                    bmRef.set(map).await()
                }
            }

            customAdhkar.take(100).forEach { dh ->
                val safeId = dh.dhikrId.replace(Regex("[^a-zA-Z0-9_\\-]"), "_")
                val dhRef = userRef.collection("custom_adhkar").document(safeId)
                val snap = dhRef.get().await()
                if (snap.exists()) {
                    dhRef.update(
                        mapOf(
                            "title" to dh.title.take(120),
                            "arabicText" to dh.arabicText.take(1000),
                            "targetCount" to dh.targetCount.coerceIn(1, 10000),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
                } else {
                    dhRef.set(
                        mapOf(
                            "userId" to uid,
                            "title" to dh.title.take(120),
                            "arabicText" to dh.arabicText.take(1000),
                            "targetCount" to dh.targetCount.coerceIn(1, 10000),
                            "createdAt" to FieldValue.serverTimestamp(),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
                }
            }

            Result.success(
                CloudBackupSummary(
                    syncedWorshipDays = worshipLogs.size.coerceAtMost(60),
                    syncedBookmarks = bookmarks.size.coerceAtMost(100),
                    syncedCustomAdhkar = customAdhkar.size.coerceAtMost(100)
                )
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, userPath)
            Result.failure(e)
        }
    }

    suspend fun restoreCloudDataToLocal(
        dao: MihrabDao,
        prefs: PreferencesRepository
    ): Result<CloudBackupSummary> {
        val uid = try {
            requireUserId()
        } catch (e: Exception) {
            return Result.failure(e)
        }
        val userPath = "users/$uid"
        return try {
            val userRef = db.collection("users").document(uid)
            val userSnap = userRef.get().await()
            if (userSnap.exists()) {
                val totalTasbih = userSnap.getLong("totalTasbih") ?: 0L
                val qada = (userSnap.getLong("qadaFastingRemaining") ?: 0L).toInt()
                val hijri = (userSnap.getLong("hijriOffset") ?: 0L).toInt()
                prefs.setTotalTasbih(totalTasbih)
                prefs.setQadaFasting(qada)
                prefs.setHijriOffset(hijri)
            }

            val logsSnap = userRef.collection("worship_logs").get().await()
            logsSnap.documents.forEach { doc ->
                val data = doc.data ?: return@forEach
                dao.upsertWorshipLog(
                    WorshipLogEntity(
                        dateKey = doc.getString("dateKey") ?: doc.id,
                        fajrStatus = doc.getString("fajrStatus") ?: "NONE",
                        dhuhrStatus = doc.getString("dhuhrStatus") ?: "NONE",
                        asrStatus = doc.getString("asrStatus") ?: "NONE",
                        maghribStatus = doc.getString("maghribStatus") ?: "NONE",
                        ishaStatus = doc.getString("ishaStatus") ?: "NONE",
                        witrDone = doc.getBoolean("witrDone") ?: false,
                        duhaDone = doc.getBoolean("duhaDone") ?: false,
                        qiyamDone = doc.getBoolean("qiyamDone") ?: false,
                        fastingDone = doc.getBoolean("fastingDone") ?: false,
                        taraweehDone = doc.getBoolean("taraweehDone") ?: false,
                        tasbihCount = (data["tasbihCount"] as? Number)?.toInt() ?: 0
                    )
                )
            }

            val bmSnap = userRef.collection("quran_bookmarks").get().await()
            bmSnap.documents.forEach { doc ->
                val data = doc.data ?: return@forEach
                dao.upsertBookmark(
                    QuranBookmarkEntity(
                        bookmarkId = doc.id,
                        surahNumber = (data["surahNumber"] as? Number)?.toInt() ?: 1,
                        surahName = doc.getString("surahName") ?: "",
                        ayahNumber = (data["ayahNumber"] as? Number)?.toInt() ?: 1,
                        note = doc.getString("note") ?: ""
                    )
                )
            }

            val dhSnap = userRef.collection("custom_adhkar").get().await()
            dhSnap.documents.forEach { doc ->
                val data = doc.data ?: return@forEach
                dao.upsertCustomDhikr(
                    CustomDhikrEntity(
                        dhikrId = doc.id,
                        title = doc.getString("title") ?: "",
                        arabicText = doc.getString("arabicText") ?: "",
                        targetCount = (data["targetCount"] as? Number)?.toInt() ?: 33
                    )
                )
            }

            Result.success(
                CloudBackupSummary(
                    syncedWorshipDays = logsSnap.size(),
                    syncedBookmarks = bmSnap.size(),
                    syncedCustomAdhkar = dhSnap.size()
                )
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.GET, userPath)
            Result.failure(e)
        }
    }

    suspend fun deleteAllUserCloudData(): Result<Unit> {
        val uid = try {
            requireUserId()
        } catch (e: Exception) {
            return Result.failure(e)
        }
        val userPath = "users/$uid"
        return try {
            val userRef = db.collection("users").document(uid)
            listOf("worship_logs", "quran_bookmarks", "custom_adhkar").forEach { sub ->
                val docs = userRef.collection(sub).get().await()
                docs.documents.forEach { it.reference.delete().await() }
            }
            userRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, userPath)
            Result.failure(e)
        }
    }
}
