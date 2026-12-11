package com.example.tamilwave

data class AudioItem(
    val id: String,
    val title: String,
    val subtitle: String,
    val url: String
)

/**
 * DUMMY DATA. Every URL below is a public demo MP3 so playback can be tested.
 * Replace later with:
 *  - Radio: real stream URLs from the Radio Browser API (radio-browser.info)
 *  - Podcasts: episode URLs from RSS feeds (Podcast Index / iTunes Search API)
 *  - YouTube tab: playlists from the YouTube Data API (after Google sign-in)
 */
object DummyData {
    private const val DEMO = "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-"

    val radio = listOf(
        AudioItem("r1", "Suryan FM 91.5 (demo)", "Chennai • Tamil", "${DEMO}1.mp3"),
        AudioItem("r2", "Hello FM 106.4 (demo)", "Chennai • Tamil", "${DEMO}2.mp3"),
        AudioItem("r3", "Radio City 91.1 (demo)", "Chennai • Tamil", "${DEMO}3.mp3"),
        AudioItem("r4", "AIR Vividh Bharati (demo)", "All India Radio", "${DEMO}4.mp3"),
    )

    val podcasts = listOf(
        AudioItem("p1", "Tamil Tech Talks – Ep 12", "Demo Podcast", "${DEMO}5.mp3"),
        AudioItem("p2", "Kadhai Neram – Ep 7", "Demo Podcast", "${DEMO}6.mp3"),
        AudioItem("p3", "Cinema Pesalaam – Ep 31", "Demo Podcast", "${DEMO}7.mp3"),
    )

    val youtubePlaylists = listOf(
        AudioItem("y1", "Liked Music", "Your YouTube playlist (demo)", "${DEMO}8.mp3"),
        AudioItem("y2", "Morning Melodies", "Your YouTube playlist (demo)", "${DEMO}9.mp3"),
        AudioItem("y3", "Road Trip", "Your YouTube playlist (demo)", "${DEMO}10.mp3"),
    )
}
