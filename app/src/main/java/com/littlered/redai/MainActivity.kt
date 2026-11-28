package com.littlered.redai

import android.app.Activity
import android.os.Bundle
import android.graphics.Color
import android.graphics.Typeface
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import java.io.File
import java.io.FileOutputStream
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import dev.ffmpegkit.llama.Llama
import dev.ffmpegkit.llama.LlamaConfig
import dev.ffmpegkit.llama.LlamaModel

class MainActivity : Activity() {
    private val bg = Color.rgb(10, 10, 13)
    private val panel = Color.rgb(24, 23, 28)
    private val red = Color.rgb(238, 28, 55)
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    private val history = mutableListOf<Pair<String, String>>()
    private lateinit var conversation: LinearLayout
    private lateinit var status: TextView
    private lateinit var send: Button
    private lateinit var input: EditText
    private var model: LlamaModel? = null
    private var busy = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = bg
        window.navigationBarColor = bg
        window.decorView.systemUiVisibility = View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR.inv()

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(22, 26, 22, 18)
            setBackgroundColor(bg)
        }
        val header = TextView(this).apply {
            text = "RED AI"
            textSize = 29f
            setTextColor(Color.WHITE)
            typeface = Typeface.create("sans-serif", Typeface.BOLD)
        }
        root.addView(header)
        root.addView(label("LITTLEREDBIGSMILE  /  PRIVATE AI", 10f, red))
        status = TextView(this).apply {
            text = "Preparing your private AI…"
            textSize = 13f
            setTextColor(Color.LTGRAY)
            setPadding(14, 14, 14, 14)
            setBackgroundColor(panel)
        }
        root.addView(status, LinearLayout.LayoutParams(-1, -2).apply { topMargin = 18 })
        root.addView(label("YOUR CONVERSATION", 11f, red).also { it.setPadding(0, 22, 0, 10) })

        val scroll = ScrollView(this)
        conversation = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(14, 14, 14, 14)
            setBackgroundColor(panel)
        }
        conversation.addView(message("RED AI", "Welcome. Your conversations are processed on this phone."))
        scroll.addView(conversation)
        root.addView(scroll, LinearLayout.LayoutParams(-1, 0, 1f))

        val composer = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        input = EditText(this).apply {
            hint = "Message Red AI…"
            setHintTextColor(Color.LTGRAY)
            setTextColor(Color.WHITE)
            setSingleLine(false)
            setBackgroundColor(panel)
            setPadding(12, 10, 12, 10)
            isEnabled = false
        }
        composer.addView(input, LinearLayout.LayoutParams(0, -2, 1f))
        send = Button(this).apply {
            text = "SEND"
            setTextColor(Color.WHITE)
            setBackgroundColor(red)
            isEnabled = false
            setOnClickListener { sendMessage() }
        }
        composer.addView(send)
        root.addView(composer, LinearLayout.LayoutParams(-1, -2).apply { topMargin = 12 })
        setContentView(root)
        loadBundledBrain()
    }

    private fun loadBundledBrain() {
        status.text = "Installing the built-in AI brain… keep Red AI open."
        scope.launch {
            try {
                val file = withContext(Dispatchers.IO) {
                    val modelFile = File(filesDir, "models/redai.gguf")
                    if (!modelFile.exists() || modelFile.length() < 400_000_000L) {
                        val dir = modelFile.parentFile ?: throw IllegalStateException("Model folder unavailable")
                        if (!dir.exists() && !dir.mkdirs()) throw IllegalStateException("Cannot create model folder")
                        val partial = File(dir, "redai.gguf.part")
                        assets.open("models/redai.gguf").use { source ->
                            FileOutputStream(partial).use { target -> source.copyTo(target, 256 * 1024) }
                        }
                        if (partial.length() < 400_000_000L) {
                            partial.delete()
                            throw IllegalStateException("The bundled AI model is incomplete")
                        }
                        if (modelFile.exists()) modelFile.delete()
                        if (!partial.renameTo(modelFile)) throw IllegalStateException("Could not install the AI model")
                    }
                    modelFile
                }
                status.text = "Loading the on-device AI engine… first launch can take a little while."
                val loadedModel = withContext(Dispatchers.Default) {
                    Llama.loadModel(
                        modelPath = file.absolutePath,
                        config = LlamaConfig(contextSize = 1024, threads = 4, gpuLayers = 0, temperature = 0.7f, topP = 0.9f, topK = 40)
                    )
                }
                model = loadedModel
                status.text = "ON-DEVICE AI READY  •  OFFLINE"
                input.isEnabled = true
                send.isEnabled = true
            } catch (e: Throwable) {
                status.text = "AI could not start: ${e.message ?: "not enough free memory or storage"}"
                input.isEnabled = false
                send.isEnabled = false
            }
        }
    }

    private fun sendMessage() {
        val userText = input.text.toString().trim()
        val activeModel = model
        if (userText.isEmpty() || activeModel == null || busy) return
        input.text.clear()
        history.add("user" to userText)
        conversation.addView(message("YOU", userText))
        val prompt = history.takeLast(8).joinToString("\n") { (role, text) ->
            (if (role == "user") "User" else "Assistant") + ": " + text
        } + "\nAssistant:"
        busy = true
        input.isEnabled = false
        send.isEnabled = false
        status.text = "RED AI IS THINKING…"
        scope.launch {
            try {
                val result = withContext(Dispatchers.Default) {
                    Llama.complete(
                        model = activeModel,
                        prompt = prompt,
                        systemPrompt = "You are Red AI, a thoughtful, truthful, concise and helpful private assistant. Be clear, kind and intellectually honest.",
                        maxTokens = 160
                    )
                }
                val answer = result.text.trim().ifEmpty { "I couldn't produce a reply. Please try again." }
                history.add("assistant" to answer)
                conversation.addView(message("RED AI", answer))
                status.text = "ON-DEVICE AI READY  •  OFFLINE  •  ${"%.1f".format(result.tokensPerSecond)} TOK/S"
            } catch (e: Throwable) {
                status.text = "Generation error: ${e.message ?: "unknown error"}"
                conversation.addView(message("RED AI", "I couldn't complete that reply. Please try again."))
            } finally {
                busy = false
                input.isEnabled = true
                send.isEnabled = true
            }
        }
    }

    override fun onDestroy() {
        scope.cancel()
        // Never free native weights while a completion may still be using them.
        if (!busy) model?.let { Llama.releaseModel(it) }
        model = null
        super.onDestroy()
    }

    private fun label(value: String, size: Float, color: Int) = TextView(this).apply {
        text = value
        textSize = size
        setTextColor(color)
        letterSpacing = 0.12f
    }

    private fun message(who: String, body: String) = TextView(this).apply {
        text = "$who\n$body"
        textSize = 15f
        setTextColor(if (who == "YOU") Color.rgb(255, 170, 180) else Color.WHITE)
        setPadding(12, 12, 12, 12)
        setBackgroundColor(panel)
        layoutParams = LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = 10 }
    }
}
