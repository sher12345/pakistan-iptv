package com.pakiptv.tv.player

import android.os.Bundle
import android.widget.Toast
import androidx.annotation.OptIn
import androidx.appcompat.app.AppCompatActivity
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.datasource.DefaultHttpDataSource
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.hls.HlsMediaSource
import androidx.media3.exoplayer.source.MediaSource
import androidx.media3.ui.PlayerView
import com.pakiptv.tv.databinding.ActivityPlayerBinding

/**
 * Plays a single live stream URL, similar to pointing VLC at a network stream.
 * Media3/ExoPlayer natively handles HLS (.m3u8) — the format nearly all Pakistani
 * IPTV channels in the public playlist use.
 */
@OptIn(UnstableApi::class)
class PlayerActivity : AppCompatActivity() {

    private lateinit var binding: ActivityPlayerBinding
    private var player: ExoPlayer? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityPlayerBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val channelName = intent.getStringExtra(EXTRA_CHANNEL_NAME) ?: "Live TV"
        val streamUrl = intent.getStringExtra(EXTRA_STREAM_URL)
        val referrer = intent.getStringExtra(EXTRA_REFERRER)
        val userAgent = intent.getStringExtra(EXTRA_USER_AGENT)

        binding.channelTitle.text = channelName

        if (streamUrl.isNullOrBlank()) {
            Toast.makeText(this, "No stream URL for this channel", Toast.LENGTH_LONG).show()
            finish()
            return
        }

        initPlayer(streamUrl, referrer, userAgent)
    }

    private fun initPlayer(streamUrl: String, referrer: String?, userAgent: String?) {
        val httpDataSourceFactory = DefaultHttpDataSource.Factory()
            .setUserAgent(userAgent ?: "Mozilla/5.0 (Linux; Android 12; AndroidTV) ExoPlayerLib/Media3")
            .setAllowCrossProtocolRedirects(true)
            .apply {
                if (!referrer.isNullOrBlank()) {
                    setDefaultRequestProperties(mapOf("Referer" to referrer))
                }
            }

        val mediaSource: MediaSource = HlsMediaSource.Factory(httpDataSourceFactory)
            .createMediaSource(MediaItem.fromUri(streamUrl))

        val exoPlayer = ExoPlayer.Builder(this).build().also { player = it }
        binding.playerView.player = exoPlayer

        exoPlayer.addListener(object : Player.Listener {
            override fun onPlayerError(error: PlaybackException) {
                Toast.makeText(
                    this@PlayerActivity,
                    "Playback error: ${error.errorCodeName}. This channel's source may be temporarily offline.",
                    Toast.LENGTH_LONG
                ).show()
            }
        })

        exoPlayer.setMediaSource(mediaSource)
        exoPlayer.prepare()
        exoPlayer.playWhenReady = true
    }

    override fun onStop() {
        super.onStop()
        player?.release()
        player = null
    }

    companion object {
        const val EXTRA_CHANNEL_NAME = "extra_channel_name"
        const val EXTRA_STREAM_URL = "extra_stream_url"
        const val EXTRA_REFERRER = "extra_referrer"
        const val EXTRA_USER_AGENT = "extra_user_agent"
    }
}
