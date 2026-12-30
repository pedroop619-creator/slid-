package com.example.data

import android.content.Context
import android.util.AtomicFile
import java.io.File
import java.io.FileNotFoundException
import java.io.IOException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONException
import org.json.JSONObject

internal class LocalProgressStorage private constructor(context: Context) : ProgressStorage {
    private val file = AtomicFile(File(context.noBackupFilesDir, "slide-quest-local.json"))
    private val mutex = Mutex()
    private val progress = MutableStateFlow(PlayerProgress())

    override fun observe(): Flow<PlayerProgress> = flow {
        try {
            withContext(Dispatchers.IO) {
                mutex.withLock { loadIfNeeded() }
            }
        } catch (_: IOException) {
            // Keep the original file when it cannot be read.
        } catch (_: JSONException) {
            // A malformed file must not be replaced with empty progress.
        }
        emitAll(progress)
    }

    override suspend fun <T> change(update: (PlayerProgress) -> Pair<PlayerProgress, T>): T =
        withContext(Dispatchers.IO) {
            mutex.withLock {
                val current = loadIfNeeded()
                val (next, result) = update(current)
                if (next != current) {
                    val bytes = JSONObject(next.toProgressFields()).toString().toByteArray(Charsets.UTF_8)
                    val stream = file.startWrite()
                    try {
                        stream.write(bytes)
                        file.finishWrite(stream)
                    } catch (error: IOException) {
                        file.failWrite(stream)
                        throw error
                    }
                    progress.value = next
                }
                result
            }
        }

    private fun loadIfNeeded(): PlayerProgress {
        val current = progress.value
        if (current.connected) return current
        val saved = try {
            JSONObject(file.readFully().toString(Charsets.UTF_8)).toValues().toPlayerProgress()
        } catch (error: FileNotFoundException) {
            if (file.baseFile.exists()) throw error
            PlayerProgress()
        }
        return saved.copy(connected = true).also { progress.value = it }
    }

    private fun JSONObject.toValues(): Map<String, Any?> =
        keys().asSequence().associateWith { key -> get(key).normalized() }

    private fun Any?.normalized(): Any? = when {
        this == null || this == JSONObject.NULL -> null
        this is JSONObject -> toValues()
        this is JSONArray -> List(length()) { get(it).normalized() }
        else -> this
    }

    companion object {
        @Volatile private var instance: LocalProgressStorage? = null

        fun get(context: Context): LocalProgressStorage = instance ?: synchronized(this) {
            instance ?: LocalProgressStorage(context.applicationContext).also { instance = it }
        }
    }
}
