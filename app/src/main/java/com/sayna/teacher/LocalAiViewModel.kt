package com.sayna.teacher

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import com.google.ai.edge.litertlm.Backend
import com.google.ai.edge.litertlm.Contents
import com.google.ai.edge.litertlm.Conversation
import com.google.ai.edge.litertlm.ConversationConfig
import com.google.ai.edge.litertlm.Engine
import com.google.ai.edge.litertlm.EngineConfig
import com.google.ai.edge.litertlm.SamplerConfig
import java.util.concurrent.Executors
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.asCoroutineDispatcher
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlin.coroutines.cancellation.CancellationException

data class LocalAiState(
    val ready:Boolean=false,
    val loading:Boolean=false,
    val busy:Boolean=false,
    val reply:String="",
    val error:String?=null
)

class LocalAiViewModel(app:Application):AndroidViewModel(app) {
    private val executor=Executors.newSingleThreadExecutor()
    private val dispatcher=executor.asCoroutineDispatcher()
    private val scope=CoroutineScope(SupervisorJob()+dispatcher)
    private val mutex=Mutex()
    private var engine:Engine?=null
    private var conversation:Conversation?=null
    private var loadedModelPath:String?=null
    private val mutableState=MutableStateFlow(LocalAiState())
    val state:StateFlow<LocalAiState> = mutableState.asStateFlow()

    fun load(modelPath:String) {
        scope.launch {
            mutex.withLock {
                if(loadedModelPath==modelPath && conversation!=null) return@withLock
                release()
                mutableState.value=LocalAiState(loading=true)
                try {
                    val candidate=Engine(EngineConfig(
                        modelPath=modelPath,
                        backend=Backend.CPU(),
                        cacheDir=getApplication<Application>().cacheDir.path
                    ))
                    try {
                        candidate.initialize()
                    } catch(e:Exception) {
                        // An engine whose initialization failed must not be closed.
                        throw e
                    }
                    engine=candidate
                    loadedModelPath=modelPath
                    conversation=candidate.createConversation(
                        ConversationConfig(
                            systemInstruction=Contents.of(
                                "Ты — Сейна, терпеливый школьный репетитор для ученика 8 класса. " +
                                "Отвечай по-русски. Объясняй понятными шагами, сначала помогай понять правило, " +
                                "затем показывай решение. Не выдумывай факты и честно говори, если не уверена. " +
                                "Тон немного цундере, но доброжелательный и уважительный."
                            ),
                            samplerConfig=SamplerConfig(topK=40,topP=0.9,temperature=0.7)
                        )
                    )
                    mutableState.value=LocalAiState(ready=true)
                } catch(e:Exception) {
                    release()
                    mutableState.value=LocalAiState(error=e.message ?: "Не удалось запустить модель")
                }
            }
        }
    }

    fun send(text:String) {
        scope.launch {
            if(!mutableState.value.ready || mutableState.value.busy || text.isBlank()) return@launch
            mutableState.update { it.copy(busy=true,reply="",error=null) }
            try {
                checkNotNull(conversation).sendMessageAsync(text).collect { chunk ->
                    mutableState.update { it.copy(reply=it.reply+chunk.toString()) }
                }
            } catch(e:CancellationException) {
                throw e
            } catch(e:Exception) {
                mutableState.update { it.copy(error=e.message ?: "Ошибка генерации") }
            } finally {
                mutableState.update { it.copy(busy=false) }
            }
        }
    }

    private suspend fun release() {
        mutableState.update { it.copy(ready=false) }
        while(mutableState.value.busy) {
            conversation?.cancelProcess()
            delay(100)
        }
        conversation?.close()
        conversation=null
        engine?.close()
        engine=null
        loadedModelPath=null
    }

    override fun onCleared() {
        scope.launch {
            mutex.withLock { release() }
            executor.shutdown()
        }.invokeOnCompletion { scope.cancel() }
    }
}
