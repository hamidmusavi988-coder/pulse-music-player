package com.pulse.musicplayer.equalizer
import android.media.audiofx.BassBoost
import android.media.audiofx.Equalizer
import android.util.Log
class EqualizerManager(audioSessionId: Int) {
    private var equalizer: Equalizer? = null
    private var bassBoost: BassBoost? = null
    val bandCount: Int get() = try { equalizer?.numberOfBands?.toInt() ?: 5 } catch (e: Exception) { 5 }
    init {
        try {
            equalizer = Equalizer(0, audioSessionId).apply { enabled = true }
            bassBoost = BassBoost(0, audioSessionId).apply { enabled = true }
        } catch (e: Exception) { Log.w("PulseEQ", "Equalizer unavailable: ${e.message}") }
    }
    fun getBandRange(): Pair<Short, Short> = try { val r = equalizer?.bandLevelRange; Pair(r?.get(0) ?: -1500, r?.get(1) ?: 1500) } catch (e: Exception) { Pair(-1500, 1500) }
    fun getBandLevel(band: Short): Short = try { equalizer?.getBandLevel(band) ?: 0 } catch (e: Exception) { 0 }
    fun setBandLevel(band: Short, level: Short) { try { equalizer?.setBandLevel(band, level) } catch (e: Exception) { Log.w("PulseEQ", "$e") } }
    fun getCenterFreq(band: Short): Int = try { equalizer?.getCenterFreq(band) ?: 0 } catch (e: Exception) { 0 }
    fun presets(): List<String> = try { (0 until (equalizer?.numberOfPresets ?: 0)).map { equalizer!!.getPresetName(it.toShort()) } } catch (e: Exception) { emptyList() }
    fun usePreset(i: Short) { try { equalizer?.usePreset(i) } catch (e: Exception) { Log.w("PulseEQ", "$e") } }
    fun setBassBoost(strength: Short) { try { bassBoost?.setStrength(strength.coerceIn(0, 1000)) } catch (e: Exception) { Log.w("PulseEQ", "$e") } }
    fun getBassBoost(): Short = try { bassBoost?.roundedStrength ?: 0 } catch (e: Exception) { 0 }
    fun setEnabled(v: Boolean) { try { equalizer?.enabled = v; bassBoost?.enabled = v } catch (e: Exception) { Log.w("PulseEQ", "$e") } }
    fun release() { try { equalizer?.release(); bassBoost?.release() } catch (e: Exception) { Log.w("PulseEQ", "$e") } }
}
