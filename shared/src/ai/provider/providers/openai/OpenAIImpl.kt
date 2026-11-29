package ai.provider.providers.openai

import kotlinx.coroutines.flow.Flow
import ai.provider.ProviderSetting
import ai.provider.TextGenerationResult
import ai.provider.TextGenerationParams
import ai.ui.StreamChunk
import ai.ui.UIMessage

interface OpenAIImpl {
    suspend fun generateText(
        providerSetting: ProviderSetting.OpenAI,
        messages: List<UIMessage>,
        params: TextGenerationParams,
    ): TextGenerationResult

    suspend fun streamText(
        providerSetting: ProviderSetting.OpenAI,
        messages: List<UIMessage>,
        params: TextGenerationParams,
    ): Flow<StreamChunk>
}
