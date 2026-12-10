/*
 * Loze Launcher
 * A fork of Zalith Launcher 2 (Copyright (C) 2025-2026 MovTery and contributors),
 * licensed under the GNU General Public License v3.0 or later.
 */

package com.movtery.zalithlauncher.utils

import android.os.Process
import android.os.SystemClock
import com.movtery.zalithlauncher.utils.logging.Logger

/**
 * Cold start timing, written to the app's own log so it can be read on a phone
 * without a computer attached.
 *
 * Every mark is milliseconds since the process was created, which includes the
 * work Android does before any of our code runs.
 */
object StartupTrace {
    private const val TAG = "StartupTrace"
    private val processStartElapsed: Long = Process.getStartElapsedRealtime()

    fun elapsedMs(): Long = SystemClock.elapsedRealtime() - processStartElapsed

    fun mark(stage: String) {
        Logger.info(TAG, "$stage at +${elapsedMs()} ms")
    }
}
