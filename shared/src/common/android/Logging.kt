package common.android

object Logging {
    fun isDebugLoggingEnabled(): Boolean = false

    fun log(tag: String, message: String, throwable: Throwable? = null) {
        val suffix = throwable?.let { " ${it.stackTraceToString()}" }.orEmpty()
        println("[$tag] $message$suffix")
    }
}
