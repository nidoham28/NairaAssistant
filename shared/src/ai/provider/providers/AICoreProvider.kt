package ai.provider.providers

import ai.provider.AICORE_DEFAULT_MODELS
import ai.provider.ImageGenerationParams
import ai.provider.Model
import ai.provider.Provider
import ai.provider.ProviderSetting
import ai.provider.TextGenerationParams
import ai.provider.TextGenerationResult
import ai.ui.ImageGenerationItem
import ai.ui.StreamChunk
import ai.ui.UIMessage
import ai.util.PlatformContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf

class AICoreProvider(private val context: PlatformContext? = null) :
    Provider<ProviderSetting.AICore> {

    override suspend fun listModels(providerSetting: ProviderSetting.AICore): List<Model> =
        AICORE_DEFAULT_MODELS

    override suspend fun getBalance(providerSetting: ProviderSetting.AICore): String =
        "On-device - no API balance"

    override suspend fun generateText(
        providerSetting: ProviderSetting.AICore,
        messages: List<UIMessage>,
        params: TextGenerationParams,
    ): TextGenerationResult =
        throw UnsupportedOperationException("AICore is not configured for this platform")

    override suspend fun streamText(
        providerSetting: ProviderSetting.AICore,
        messages: List<UIMessage>,
        params: TextGenerationParams,
    ): Flow<StreamChunk> =
        throw UnsupportedOperationException("AICore is not configured for this platform")

    override suspend fun generateImage(
        providerSetting: ProviderSetting,
        params: ImageGenerationParams,
    ): Flow<ImageGenerationItem> = flowOf()

    suspend fun checkStatus(providerSetting: ProviderSetting.AICore): Int = 0
}
