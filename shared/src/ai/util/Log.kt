package ai.util

object Log {
    fun d(tag: String, message: String, throwable: Throwable? = null) =
        common.android.Logging.log(tag, message, throwable)

    fun i(tag: String, message: String, throwable: Throwable? = null) =
        common.android.Logging.log(tag, message, throwable)

    fun w(tag: String, message: String, throwable: Throwable? = null) =
        common.android.Logging.log(tag, message, throwable)

    fun e(tag: String, message: String, throwable: Throwable? = null) =
        common.android.Logging.log(tag, message, throwable)
}
