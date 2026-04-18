package util

import android.util.Log

object AndroidLogger {
    private const val TAG = "AOSPCredentialManager"

    @JvmStatic
    fun i(msg : String, throwable : Throwable? = null) = Log.i(TAG, msg, throwable)

    @JvmStatic
    fun d(msg : String, throwable : Throwable? = null) = Log.d(TAG, msg, throwable)

    @JvmStatic
    fun e(msg : String, throwable : Throwable? = null) = Log.e(TAG, msg, throwable)
}