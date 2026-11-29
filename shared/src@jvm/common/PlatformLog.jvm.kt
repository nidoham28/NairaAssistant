package common

import java.util.logging.Logger

actual fun platformLog(tag: String, message: String) {
    Logger.getLogger("me.rerere.common.$tag").info(message)
}