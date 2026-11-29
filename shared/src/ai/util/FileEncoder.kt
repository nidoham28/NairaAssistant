package ai.util

import ai.ui.UIMessagePart
import java.io.File
import java.net.URI
import java.net.URL
import java.util.Base64

data class EncodedImage(
    val base64: String,
    val mimeType: String,
)

fun UIMessagePart.Image.encodeBase64(withPrefix: Boolean = true): Result<EncodedImage> = runCatching {
    when {
        url.startsWith("file://") -> {
            val file = File(URI(url))
            require(file.exists()) { "File does not exist: $url" }
            val mimeType = file.guessMimeType().getOrThrow()
            val encoded = Base64.getEncoder().encodeToString(file.readBytes())
            EncodedImage(
                base64 = if (withPrefix) "data:$mimeType;base64,$encoded" else encoded,
                mimeType = mimeType,
            )
        }
        url.startsWith("data:") -> {
            val mimeType = url.substringAfter("data:").substringBefore(";")
            val payload = if (withPrefix) url else url.substringAfter(",", "")
            EncodedImage(payload, mimeType)
        }
        url.startsWith("http://") || url.startsWith("https://") -> {
            EncodedImage(if (withPrefix) url else url, "image/png")
        }
        else -> error("Unsupported URL format: $url")
    }
}

fun UIMessagePart.Image.toBitmap(context: PlatformContext, maxDimension: Int = 1536): Any? =
    null

fun UIMessagePart.Audio.audioBytes(context: PlatformContext): ByteArray? = runCatching {
    when {
        url.startsWith("data:") ->
            Base64.getDecoder().decode(url.substringAfter(",", "").substringBefore(' '))
        url.startsWith("file://") -> File(URI(url)).takeIf { it.exists() }?.readBytes()
        url.startsWith("http://") || url.startsWith("https://") ->
            URL(url).openStream().use { it.readBytes() }
        else -> null
    }
}.getOrNull()

fun UIMessagePart.Video.encodeBase64(withPrefix: Boolean = true): Result<String> = runCatching {
    require(url.startsWith("file://")) { "Unsupported URL format: $url" }
    val file = File(URI(url))
    require(file.exists()) { "File does not exist: $url" }
    val encoded = Base64.getEncoder().encodeToString(file.readBytes())
    if (withPrefix) "data:video/mp4;base64,$encoded" else encoded
}

fun UIMessagePart.Audio.encodeBase64(withPrefix: Boolean = true): Result<String> = runCatching {
    require(url.startsWith("file://")) { "Unsupported URL format: $url" }
    val file = File(URI(url))
    require(file.exists()) { "File does not exist: $url" }
    val encoded = Base64.getEncoder().encodeToString(file.readBytes())
    if (withPrefix) "data:audio/mp3;base64,$encoded" else encoded
}

fun File.guessMimeType(): Result<String> = runCatching {
    when (extension.lowercase()) {
        "jpg", "jpeg" -> "image/jpeg"
        "png" -> "image/png"
        "gif" -> "image/gif"
        "webp" -> "image/webp"
        "mp4" -> "video/mp4"
        "mp3" -> "audio/mpeg"
        "wav" -> "audio/wav"
        "flac" -> "audio/flac"
        "m4a" -> "audio/mp4"
        else -> "application/octet-stream"
    }
}
