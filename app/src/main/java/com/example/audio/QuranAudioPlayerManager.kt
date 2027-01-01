package com.example.audio

import android.media.AudioAttributes
import android.media.MediaPlayer
import android.os.Build
import com.example.data.content.QuranCatalog
import com.example.data.content.SurahInfo
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

enum class QuranRepeatMode {
    OFF,
    REPEAT_AYAH,
    REPEAT_SURAH
}

data class QuranPlaybackState(
    val surah: SurahInfo? = null,
    val currentAyah: Int = 1,
    val qariId: String = QuranCatalog.qaris.first().id,
    val isPlaying: Boolean = false,
    val isBuffering: Boolean = false,
    val isPaused: Boolean = false,
    val positionMs: Long = 0L,
    val durationMs: Long = 0L,
    val playbackSpeed: Float = 1.0f,
    val repeatMode: QuranRepeatMode = QuranRepeatMode.OFF,
    val errorCode: String? = null
) {
    val isActive: Boolean get() = surah != null
    val progressFraction: Float
        get() = if (durationMs > 0L) (positionMs.toFloat() / durationMs.toFloat()).coerceIn(0f, 1f) else 0f
}

/**
 * Shared full-Surah continuous audio recitation player.
 * Streams real EveryAyah recitations ayah-by-ayah with seamless auto-advance,
 * pause/resume, seek, speed control, repeat modes, and live Qari switching.
 */
object QuranAudioPlayerManager {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var mediaPlayer: MediaPlayer? = null
    private var progressJob: Job? = null
    private var prepareToken: Long = 0L

    private val _state = MutableStateFlow(QuranPlaybackState())
    val state: StateFlow<QuranPlaybackState> = _state.asStateFlow()

    fun playSurah(
        surah: SurahInfo,
        startAyah: Int = 1,
        qariId: String = _state.value.qariId
    ) {
        val safeAyah = startAyah.coerceIn(1, surah.ayahCount)
        _state.update {
            it.copy(
                surah = surah,
                currentAyah = safeAyah,
                qariId = qariId,
                isPlaying = false,
                isBuffering = true,
                isPaused = false,
                positionMs = 0L,
                durationMs = 0L,
                errorCode = null
            )
        }
        startAyahStream(surah, safeAyah, qariId)
    }

    fun togglePlayPause() {
        val cur = _state.value
        val surah = cur.surah ?: return
        val mp = mediaPlayer
        if (cur.isPlaying && mp != null) {
            try {
                if (mp.isPlaying) mp.pause()
                stopProgressTicker()
                _state.update { it.copy(isPlaying = false, isPaused = true) }
            } catch (_: Exception) {
                stop()
            }
        } else if (cur.isPaused && mp != null) {
            try {
                applySpeed(mp, cur.playbackSpeed)
                mp.start()
                _state.update { it.copy(isPlaying = true, isPaused = false, errorCode = null) }
                startProgressTicker()
            } catch (_: Exception) {
                playSurah(surah, cur.currentAyah, cur.qariId)
            }
        } else if (!cur.isBuffering) {
            playSurah(surah, cur.currentAyah, cur.qariId)
        }
    }

    fun skipNextAyah() {
        val cur = _state.value
        val surah = cur.surah ?: return
        val nextAyah = if (cur.currentAyah < surah.ayahCount) cur.currentAyah + 1 else 1
        playSurah(surah, nextAyah, cur.qariId)
    }

    fun skipPreviousAyah() {
        val cur = _state.value
        val surah = cur.surah ?: return
        val prevAyah = if (cur.currentAyah > 1) cur.currentAyah - 1 else 1
        playSurah(surah, prevAyah, cur.qariId)
    }

    fun seekToFraction(fraction: Float) {
        val mp = mediaPlayer ?: return
        val duration = _state.value.durationMs
        if (duration <= 0L) return
        val targetMs = (fraction.coerceIn(0f, 1f) * duration).toInt()
        try {
            mp.seekTo(targetMs)
            _state.update { it.copy(positionMs = targetMs.toLong()) }
        } catch (_: Exception) {}
    }

    fun setQari(qariId: String) {
        val cur = _state.value
        if (cur.qariId == qariId) return
        _state.update { it.copy(qariId = qariId) }
        val activeSurah = cur.surah
        if (activeSurah != null && (cur.isPlaying || cur.isBuffering || cur.isPaused)) {
            playSurah(activeSurah, cur.currentAyah, qariId)
        }
    }

    fun cyclePlaybackSpeed(): Float {
        val nextSpeed = when (_state.value.playbackSpeed) {
            0.75f -> 1.0f
            1.0f -> 1.25f
            1.25f -> 1.5f
            else -> 0.75f
        }
        _state.update { it.copy(playbackSpeed = nextSpeed) }
        val mp = mediaPlayer
        if (mp != null && _state.value.isPlaying) {
            applySpeed(mp, nextSpeed)
        }
        return nextSpeed
    }

    fun cycleRepeatMode(): QuranRepeatMode {
        val nextMode = when (_state.value.repeatMode) {
            QuranRepeatMode.OFF -> QuranRepeatMode.REPEAT_AYAH
            QuranRepeatMode.REPEAT_AYAH -> QuranRepeatMode.REPEAT_SURAH
            QuranRepeatMode.REPEAT_SURAH -> QuranRepeatMode.OFF
        }
        _state.update { it.copy(repeatMode = nextMode) }
        return nextMode
    }

    fun clearError() {
        _state.update { it.copy(errorCode = null) }
    }

    fun stop() {
        prepareToken++
        stopProgressTicker()
        releasePlayer()
        _state.update {
            it.copy(
                surah = null,
                currentAyah = 1,
                isPlaying = false,
                isBuffering = false,
                isPaused = false,
                positionMs = 0L,
                durationMs = 0L,
                errorCode = null
            )
        }
    }

    private fun startAyahStream(surah: SurahInfo, ayahNumber: Int, qariId: String) {
        val token = ++prepareToken
        stopProgressTicker()
        releasePlayer()

        val url = QuranCatalog.ayahAudioUrl(qariId, surah.number, ayahNumber)
        try {
            val mp = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .build()
                )
                setDataSource(url)
                setOnPreparedListener { prepared ->
                    if (token != prepareToken) {
                        try { prepared.release() } catch (_: Exception) {}
                        return@setOnPreparedListener
                    }
                    applySpeed(prepared, _state.value.playbackSpeed)
                    prepared.start()
                    val dur = prepared.duration.coerceAtLeast(0).toLong()
                    _state.update {
                        it.copy(
                            isPlaying = true,
                            isBuffering = false,
                            isPaused = false,
                            positionMs = 0L,
                            durationMs = dur,
                            errorCode = null
                        )
                    }
                    startProgressTicker()
                }
                setOnCompletionListener {
                    if (token != prepareToken) return@setOnCompletionListener
                    val currentState = _state.value
                    when {
                        currentState.repeatMode == QuranRepeatMode.REPEAT_AYAH -> {
                            playSurah(surah, ayahNumber, currentState.qariId)
                        }
                        ayahNumber < surah.ayahCount -> {
                            playSurah(surah, ayahNumber + 1, currentState.qariId)
                        }
                        currentState.repeatMode == QuranRepeatMode.REPEAT_SURAH -> {
                            playSurah(surah, 1, currentState.qariId)
                        }
                        else -> {
                            stopProgressTicker()
                            _state.update {
                                it.copy(
                                    isPlaying = false,
                                    isPaused = false,
                                    isBuffering = false,
                                    positionMs = it.durationMs
                                )
                            }
                        }
                    }
                }
                setOnErrorListener { _, _, _ ->
                    if (token != prepareToken) return@setOnErrorListener true
                    stopProgressTicker()
                    _state.update {
                        it.copy(
                            isPlaying = false,
                            isBuffering = false,
                            isPaused = false,
                            errorCode = "network_required"
                        )
                    }
                    true
                }
                prepareAsync()
            }
            mediaPlayer = mp
        } catch (_: Exception) {
            _state.update {
                it.copy(
                    isPlaying = false,
                    isBuffering = false,
                    isPaused = false,
                    errorCode = "playback_failed"
                )
            }
        }
    }

    private fun applySpeed(mp: MediaPlayer, speed: Float) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            try {
                mp.playbackParams = mp.playbackParams.setSpeed(speed)
            } catch (_: Exception) {}
        }
    }

    private fun startProgressTicker() {
        stopProgressTicker()
        progressJob = scope.launch {
            while (isActive) {
                val mp = mediaPlayer
                if (mp != null) {
                    try {
                        if (mp.isPlaying) {
                            val pos = mp.currentPosition.coerceAtLeast(0).toLong()
                            val dur = mp.duration.coerceAtLeast(0).toLong()
                            _state.update { it.copy(positionMs = pos, durationMs = dur) }
                        }
                    } catch (_: Exception) {}
                }
                delay(180L)
            }
        }
    }

    private fun stopProgressTicker() {
        progressJob?.cancel()
        progressJob = null
    }

    private fun releasePlayer() {
        val mp = mediaPlayer
        mediaPlayer = null
        if (mp != null) {
            try {
                if (mp.isPlaying) mp.stop()
            } catch (_: Exception) {}
            try {
                mp.release()
            } catch (_: Exception) {}
        }
    }
}
