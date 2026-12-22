package dev.dockdroid

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import java.io.File
import kotlin.concurrent.thread

object Clean {
    init { System.loadLibrary("dockdroid") }
    external fun stripAnsi(data: ByteArray): ByteArray
}

/** One button. %s in the command is replaced by the name box. */
data class Action(val label: String, val command: String, val danger: Boolean = false)

val actions = listOf(
    Action("My containers", "docker ps -a"),
    Action("My images", "docker images"),
    Action("Download image", "docker pull %s"),
    Action("Run image", "docker run -d %s"),
    Action("Start", "docker start %s"),
    Action("Stop", "docker stop %s"),
    Action("Logs", "docker logs --tail 200 %s"),
    Action("Delete container", "docker rm -f %s", true),
    Action("Delete image", "docker rmi %s", true),
    Action("Volumes", "docker volume ls"),
    Action("Networks", "docker network ls"),
    Action("Status", "docker info"),
)

class MainActivity : ComponentActivity() {
    private var host by mutableStateOf("127.0.0.1")
    private var port by mutableStateOf("2222")
    private var user by mutableStateOf("dock")
    private var password by mutableStateOf("")
    private var output by mutableStateOf("1. Start the VM in Termux\n2. Type your password in Connect\n3. Tap a button")
    private var busy by mutableStateOf(false)

    override fun onCreate(state: Bundle?) {
        super.onCreate(state)
        val saved = getPreferences(MODE_PRIVATE)
        host = saved.getString("host", host)!!
        port = saved.getString("port", port)!!
        user = saved.getString("user", user)!!
        setContent { MaterialTheme(colorScheme = darkColorScheme()) { Surface(Modifier.fillMaxSize()) { Screen() } } }
    }

    private fun run(command: String) {
        getPreferences(MODE_PRIVATE).edit()
            .putString("host", host).putString("port", port).putString("user", user).apply()
        busy = true
        output = "$ $command\nWorking..."
        val keys = File(filesDir, "known_hosts")
        thread {
            val result = try {
                val bytes = SshClient.run(host.trim(), port.toInt(), user.trim(), password, keys, command)
                String(Clean.stripAnsi(bytes))
            } catch (e: Exception) {
                "Could not run: ${e.message}"
            }
            runOnUiThread { output = "$ $command\n$result"; busy = false }
        }
    }

    @OptIn(ExperimentalLayoutApi::class)
    @Composable
    private fun Screen() {
        var tab by remember { mutableIntStateOf(0) }
        var name by remember { mutableStateOf("") }
        var command by remember { mutableStateOf("") }
        var pending by remember { mutableStateOf<String?>(null) }
        Column(Modifier.safeDrawingPadding().padding(16.dp).verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(8.dp)) {
            TabRow(tab) {
                listOf("Connect", "Docker", "Terminal").forEachIndexed { i, title ->
                    Tab(tab == i, onClick = { tab = i }, text = { Text(title) })
                }
            }
            when (tab) {
                0 -> {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button({ host = "127.0.0.1"; port = "2222"; user = "dock"; password = "" }) { Text("My VM") }
                        OutlinedButton({ host = ""; port = "22"; user = ""; password = "" }) { Text("My own SSH") }
                    }
                    Field("Server address", host) { host = it }
                    Field("Port", port) { port = it }
                    Field("User", user) { user = it }
                    OutlinedTextField(password, { password = it }, Modifier.fillMaxWidth(),
                        label = { Text("Password") }, singleLine = true,
                        visualTransformation = PasswordVisualTransformation())
                    Button({ run("uname -a && docker version") }, enabled = !busy) { Text("Test connection") }
                    TextButton({ File(filesDir, "known_hosts").delete(); output = "Saved server keys removed." }) {
                        Text("Forget saved server keys (after rebuilding the VM)")
                    }
                }
                1 -> {
                    Field("Container or image name", name) { name = it }
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        actions.forEach { a ->
                            Button(enabled = !busy && ("%s" !in a.command || name.isNotBlank()), onClick = {
                                val quoted = "'" + name.trim().replace("'", "'\\''") + "'"
                                val full = a.command.replace("%s", quoted)
                                if (a.danger) pending = full else run(full)
                            }) { Text(a.label) }
                        }
                    }
                }
                else -> {
                    Field("Any Linux command", command) { command = it }
                    Button({ run(command) }, enabled = !busy && command.isNotBlank()) { Text("Run") }
                }
            }
            SelectionContainer { Text(output, fontFamily = FontFamily.Monospace) }
        }
        pending?.let { full ->
            AlertDialog(onDismissRequest = { pending = null },
                title = { Text("Are you sure?") }, text = { Text(full) },
                confirmButton = { TextButton({ pending = null; run(full) }) { Text("Delete") } },
                dismissButton = { TextButton({ pending = null }) { Text("Cancel") } })
        }
    }

    @Composable
    private fun Field(label: String, value: String, change: (String) -> Unit) =
        OutlinedTextField(value, change, Modifier.fillMaxWidth(), label = { Text(label) }, singleLine = true)
}
