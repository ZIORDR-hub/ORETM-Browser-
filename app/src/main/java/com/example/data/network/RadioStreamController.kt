package com.example.data.network

import android.media.AudioAttributes
import android.media.MediaPlayer
import com.example.data.model.RadioPlayerState
import com.example.data.model.RadioStation
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/**
 * Manages live online FM radio playback across screens so audio continues in background
 * while browsing tabs or checking tools.
 */
class RadioStreamController {

    private var player: MediaPlayer? = null
    private val _state = MutableStateFlow(RadioPlayerState())
    val state: StateFlow<RadioPlayerState> = _state.asStateFlow()

    fun toggleStation(station: RadioStation) {
        val cur = _state.value
        if (cur.currentStationId == station.id && (cur.isPlaying || cur.isBuffering)) {
            stop()
        } else {
            playStation(station, useFallback = false)
        }
    }

    fun togglePlayPause() {
        val cur = _state.value
        val activeStation = cur.currentStation ?: cur.stations.firstOrNull() ?: return
        if (cur.isPlaying || cur.isBuffering) {
            stop()
        } else {
            playStation(activeStation, useFallback = false)
        }
    }

    private fun playStation(station: RadioStation, useFallback: Boolean) {
        releasePlayer()
        val targetUrl = if (useFallback && station.fallbackStreamUrl.isNotBlank()) {
            station.fallbackStreamUrl
        } else {
            station.streamUrl
        }

        _state.update {
            it.copy(
                currentStationId = station.id,
                isPlaying = false,
                isBuffering = true,
                statusMessage = if (useFallback) "Подключение к резервному потоку..." else "Буферизация ${station.name}..."
            )
        }

        runCatching {
            val mp = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .build()
                )
                setDataSource(targetUrl)
                setOnPreparedListener { ready ->
                    ready.start()
                    _state.update {
                        it.copy(
                            isPlaying = true,
                            isBuffering = false,
                            statusMessage = "В эфире • ${station.frequencyLabel}"
                        )
                    }
                }
                setOnErrorListener { _, _, _ ->
                    if (!useFallback && station.fallbackStreamUrl.isNotBlank()) {
                        playStation(station, useFallback = true)
                    } else {
                        releasePlayer()
                        _state.update {
                            it.copy(
                                isPlaying = false,
                                isBuffering = false,
                                statusMessage = "Поток временно недоступен. Попробуйте другую волну"
                            )
                        }
                    }
                    true
                }
                prepareAsync()
            }
            player = mp
        }.onFailure {
            if (!useFallback && station.fallbackStreamUrl.isNotBlank()) {
                playStation(station, useFallback = true)
            } else {
                releasePlayer()
                _state.update {
                    it.copy(
                        isPlaying = false,
                        isBuffering = false,
                        statusMessage = "Ошибка запуска эфира"
                    )
                }
            }
        }
    }

    suspend fun refreshStations() = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
        _state.update { it.copy(isRefreshing = true, statusMessage = "Проверка доступности радиопотоков...") }
        val updated = _state.value.stations.map { station ->
            val ok = probeStreamUrl(station.streamUrl) ||
                (station.fallbackStreamUrl.isNotBlank() && probeStreamUrl(station.fallbackStreamUrl))
            station.copy(isReachable = ok)
        }
        val aliveCount = updated.count { it.isReachable == true }
        _state.update {
            it.copy(
                stations = updated,
                isRefreshing = false,
                statusMessage = if (it.isPlaying && it.currentStation != null) {
                    "В эфире • ${it.currentStation!!.frequencyLabel} (онлайн: $aliveCount/${updated.size})"
                } else {
                    "Обновлено: $aliveCount из ${updated.size} станций онлайн"
                }
            )
        }
    }

    private fun probeStreamUrl(urlString: String): Boolean = runCatching {
        val conn = (java.net.URL(urlString).openConnection() as java.net.HttpURLConnection).apply {
            requestMethod = "HEAD"
            connectTimeout = 2500
            readTimeout = 2500
            instanceFollowRedirects = true
        }
        val code = conn.responseCode
        conn.disconnect()
        code in 200..399
    }.getOrDefault(false)

    fun stop() {
        releasePlayer()
        _state.update {
            it.copy(
                isPlaying = false,
                isBuffering = false,
                statusMessage = it.currentStation?.let { s -> "Пауза • ${s.name}" }
                    ?: "Выберите станцию для онлайн-эфира"
            )
        }
    }

    fun release() {
        releasePlayer()
    }

    private fun releasePlayer() {
        runCatching {
            player?.apply {
                if (isPlaying) stop()
                reset()
                release()
            }
        }
        player = null
    }
}
