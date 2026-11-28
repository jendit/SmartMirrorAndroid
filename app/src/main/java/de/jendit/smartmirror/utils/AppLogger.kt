package de.jendit.smartmirror.utils

import android.util.Log
import de.jendit.smartmirror.BuildConfig

internal fun debugLog(tag: String, message: String) {
    if (BuildConfig.DEBUG) {
        Log.d(tag, message)
    }
}
