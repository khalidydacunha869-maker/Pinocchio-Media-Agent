package com.pinocchio.mediaagent

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.DocumentsContract
import android.view.Gravity
import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import androidx.documentfile.provider.DocumentFile

class MainActivity : Activity() {
    private val prefs by lazy { getSharedPreferences("agent", MODE_PRIVATE) }
    private lateinit var status: TextView
    private lateinit var results: TextView
    private val chooseFolderRequest = 4101
    private val extensions = setOf("mp4", "mkv", "avi", "mov", "m4v", "webm", "3gp", "ts")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        buildScreen()
        val saved = prefs.getString("tree_uri", null)
        if (saved != null) {
            status.text = "Pasta guardada. Toca em Analisar biblioteca para atualizar a lista."
        }
    }

    private fun buildScreen() {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(24, 32, 24, 24)
            setBackgroundColor(0xFF101418.toInt())
        }
        val title = TextView(this).apply {
            text = "PINOCCHIO\nMEDIA AGENT"
            textSize = 26f
            setTextColor(0xFFFFC857.toInt())
            gravity = Gravity.CENTER
        }
        val subtitle = TextView(this).apply {
            text = "Agente de armazenamento • Android 14"
            textSize = 14f
            setTextColor(0xFFB8C2CC.toInt())
            gravity = Gravity.CENTER
            setPadding(0, 8, 0, 24)
        }
        status = TextView(this).apply {
            text = "Estado: ainda não configurado\nEscolhe a pasta onde guardas os filmes."
            textSize = 15f
            setTextColor(0xFFE8EDF2.toInt())
            setPadding(14, 16, 14, 16)
            setBackgroundColor(0xFF202830.toInt())
        }
        val choose = Button(this).apply {
            text = "1. ESCOLHER PASTA DOS FILMES"
            setOnClickListener { chooseFolder() }
        }
        val scan = Button(this).apply {
            text = "2. ANALISAR BIBLIOTECA"
            setOnClickListener { scanLibrary() }
        }
        val note = TextView(this).apply {
            text = "PRÉ-VERSÃO 0.1\nNesta etapa, a aplicação lê apenas a pasta que autorizares e identifica os ficheiros de vídeo. A ligação ao servidor e a transferência remota serão ativadas na próxima etapa."
            textSize = 13f
            setTextColor(0xFFFFD98A.toInt())
            setPadding(4, 18, 4, 18)
        }
        results = TextView(this).apply {
            text = "A biblioteca ainda não foi analisada."
            textSize = 14f
            setTextColor(0xFFE8EDF2.toInt())
            setPadding(4, 8, 4, 8)
        }
        val scroll = ScrollView(this).apply { addView(results) }
        root.addView(title, matchWrap())
        root.addView(subtitle, matchWrap())
        root.addView(status, matchWrap())
        root.addView(choose, matchWrap())
        root.addView(scan, matchWrap())
        root.addView(note, matchWrap())
        root.addView(scroll, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f))
        setContentView(root)
    }

    private fun matchWrap() = LinearLayout.LayoutParams(
        ViewGroup.LayoutParams.MATCH_PARENT,
        ViewGroup.LayoutParams.WRAP_CONTENT
    ).apply { bottomMargin = 12 }

    private fun chooseFolder() {
        val intent = Intent(Intent.ACTION_OPEN_DOCUMENT_TREE).apply {
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            addFlags(Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION)
            putExtra(DocumentsContract.EXTRA_INITIAL_URI, Uri.parse("content://com.android.externalstorage.documents/document/primary%3AMovies"))
        }
        startActivityForResult(intent, chooseFolderRequest)
    }

    @Deprecated("Using activity result API for broad Android compatibility")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode != chooseFolderRequest || resultCode != RESULT_OK) return
        val uri = data?.data ?: return
        val flags = data.flags and (Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION)
        try { contentResolver.takePersistableUriPermission(uri, flags) } catch (_: Exception) { }
        prefs.edit().putString("tree_uri", uri.toString()).apply()
        status.text = "Estado: pasta autorizada ✓\n${uri.lastPathSegment ?: uri}"
        results.text = "Pasta selecionada. Agora toca em Analisar biblioteca."
    }

    private fun scanLibrary() {
        val raw = prefs.getString("tree_uri", null)
        if (raw == null) {
            status.text = "Escolhe primeiro a pasta dos filmes."
            return
        }
        val tree = DocumentFile.fromTreeUri(this, Uri.parse(raw))
        if (tree == null || !tree.canRead()) {
            status.text = "Não foi possível ler a pasta. Autoriza novamente."
            return
        }
        val found = mutableListOf<DocumentFile>()
        fun walk(dir: DocumentFile, depth: Int) {
            if (depth > 8) return
            dir.listFiles().forEach { file ->
                if (file.isDirectory) walk(file, depth + 1)
                else {
                    val ext = file.name?.substringAfterLast('.', "")?.lowercase()
                    if (ext != null && ext in extensions) found.add(file)
                }
            }
        }
        try {
            walk(tree, 0)
            val lines = found.sortedBy { it.name?.lowercase() }.mapIndexed { index, file ->
                val size = file.length().let { if (it > 0) " • ${formatBytes(it)}" else "" }
                "${index + 1}. ${file.name ?: "Sem nome"}$size"
            }
            results.text = if (lines.isEmpty()) "Nenhum vídeo encontrado nesta pasta." else lines.joinToString("\n")
            status.text = "Biblioteca analisada ✓\n${found.size} ficheiro(s) de vídeo encontrados."
        } catch (e: Exception) {
            status.text = "Erro ao analisar: ${e.message ?: "acesso recusado"}"
        }
    }

    private fun formatBytes(bytes: Long): String {
        val mb = bytes / 1024.0 / 1024.0
        return if (mb >= 1024) String.format("%.2f GB", mb / 1024) else String.format("%.1f MB", mb)
    }
}
