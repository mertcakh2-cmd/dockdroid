package dev.dockdroid

import android.app.Activity
import android.app.AlertDialog
import android.net.Uri
import android.os.Bundle
import android.widget.*
import org.json.JSONObject
import kotlin.concurrent.thread

object Logs {
    init { System.loadLibrary("dockdroid") }
    external fun demux(data: ByteArray): ByteArray
}

class MainActivity : Activity() {
    private lateinit var input: EditText
    private lateinit var output: TextView

    override fun onCreate(state: Bundle?) {
        super.onCreate(state)
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(24, 24, 24, 24)
        }
        input = EditText(this).apply { hint = "name, ID, image, or: GET /path {json}" }
        output = TextView(this).apply { setTextIsSelectable(true); text = "Start the tunnel, then tap Info." }
        root.addView(input)

        row(root, "Containers" to { call("GET", "/containers/json?all=1") },
            "Images" to { call("GET", "/images/json") },
            "Info" to { call("GET", "/info") })
        row(root, "Volumes" to { call("GET", "/volumes") },
            "Networks" to { call("GET", "/networks") },
            "Logs" to { call("GET", "/containers/${arg()}/logs?stdout=1&stderr=1&tail=200", logs = true) })
        row(root, "Run" to { run() },
            "Start" to { call("POST", "/containers/${arg()}/start") },
            "Stop" to { call("POST", "/containers/${arg()}/stop") })
        row(root, "Pull" to { pull() },
            "Remove" to { confirm("/containers/${arg()}?force=true") },
            "Rm image" to { confirm("/images/${value()}") })
        row(root, "API call" to { api() })

        root.addView(ScrollView(this).apply { addView(output) })
        setContentView(root)
    }

    private fun value() = input.text.toString().trim()
    private fun arg() = Uri.encode(value())

    private fun row(root: LinearLayout, vararg actions: Pair<String, () -> Unit>) {
        val line = LinearLayout(this)
        for ((label, action) in actions) line.addView(Button(this).apply {
            text = label
            setOnClickListener { action() }
        }, LinearLayout.LayoutParams(0, -2, 1f))
        root.addView(line)
    }

    private fun confirm(path: String) {
        AlertDialog.Builder(this).setMessage("Remove ${value()}?")
            .setPositiveButton("Remove") { _, _ -> call("DELETE", path) }
            .setNegativeButton("Cancel", null).show()
    }

    private fun pull() {
        val image = value()
        val tagged = image.substringAfterLast('/').contains(':') || image.contains('@')
        call("POST", "/images/create?fromImage=${Uri.encode(image)}" + if (tagged) "" else "&tag=latest")
    }

    private fun run() = background {
        val body = JSONObject().put("Image", value()).toString()
        val made = DockerClient.request("POST", "/containers/create", body)
        if (made.code != 201) return@background made.text()
        val id = JSONObject(made.text()).getString("Id")
        val started = DockerClient.request("POST", "/containers/$id/start", "")
        "start: ${started.code} ${started.text()}\n$id"
    }

    private fun api() {
        val parts = value().split(" ", limit = 3)
        if (parts.size < 2) { output.text = "Format: METHOD /path {json}"; return }
        val method = parts[0].uppercase()
        val send = { call(method, parts[1], parts.getOrElse(2) { "" }) }
        if (method == "GET") send() else AlertDialog.Builder(this).setMessage("Send ${value()}?")
            .setPositiveButton("Send") { _, _ -> send() }
            .setNegativeButton("Cancel", null).show()
    }

    private fun call(method: String, path: String, json: String = "", logs: Boolean = false) = background {
        val r = DockerClient.request(method, path, json)
        val body = if (logs && r.code == 200) String(Logs.demux(r.body)) else r.text()
        "HTTP ${r.code}\n" + body.replace("},{", "},\n\n{").replace(",\"", ",\n\"")
    }

    private fun background(work: () -> String) {
        output.text = "Working..."
        thread {
            val result = try { work() } catch (e: Exception) { "Error: ${e.message}" }
            runOnUiThread { output.text = result.take(100_000) }
        }
    }
}
