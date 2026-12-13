package com.hanan.remote

import android.net.Uri
import android.widget.VideoView

class VideoController(private val videoView: VideoView) {

    fun playFromUrl(url: String) {
        try {
            videoView.setVideoURI(Uri.parse(url))
            videoView.setOnPreparedListener { mp ->
                mp.isLooping = false
                videoView.start()
            }
            videoView.setOnErrorListener { _, what, extra ->
                android.util.Log.e("HANAN_VIDEO", "Error: $what/$extra")
                true
            }
        } catch (e: Exception) {
            android.util.Log.e("HANAN_VIDEO", "Failed", e)
        }
    }

    fun stop() {
        if (videoView.isPlaying) videoView.stopPlayback()
    }
}
