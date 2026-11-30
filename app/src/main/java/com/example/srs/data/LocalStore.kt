package com.example.srs.data

import com.example.srs.domain.*
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

/**
 * Простое локальное хранилище: состояние в памяти (StateFlow) + автосохранение в JSON-файл.
 * Для MVP этого достаточно. Позже его можно заменить на Room — репозитории (интерфейсы) не изменятся.
 */
class LocalStore(private val file: File, scope: CoroutineScope) {

    private val initial: Pair<List<Deck>, List<Note>> =
        runCatching { read() }.getOrNull() ?: (Seed.decks() to Seed.notes())

    val decks = MutableStateFlow(initial.first)
    val notes = MutableStateFlow(initial.second)

    private var nextDeckId = (initial.first.maxOfOrNull { it.id } ?: 0L) + 1
    private var nextNoteId = (initial.second.maxOfOrNull { it.id } ?: 0L) + 1

    fun newDeckId(): Long = nextDeckId++
    fun newNoteId(): Long = nextNoteId++

    init {
        scope.launch { persistLoop() }
    }

    @OptIn(FlowPreview::class)
    private suspend fun persistLoop() {
        combine(decks, notes) { d, n -> d to n }
            .drop(1)
            .debounce(400)
            .collect { (d, n) -> withContext(Dispatchers.IO) { runCatching { write(d, n) } } }
    }

    private fun read(): Pair<List<Deck>, List<Note>>? {
        if (!file.exists()) return null
        val root = JSONObject(file.readText())
        val d = root.getJSONArray("decks").let { a -> List(a.length()) { deckFromJson(a.getJSONObject(it)) } }
        val n = root.getJSONArray("notes").let { a -> List(a.length()) { noteFromJson(a.getJSONObject(it)) } }
        return d to n
    }

    private fun write(d: List<Deck>, n: List<Note>) {
        val root = JSONObject()
        root.put("decks", JSONArray().also { arr -> d.forEach { arr.put(deckToJson(it)) } })
        root.put("notes", JSONArray().also { arr -> n.forEach { arr.put(noteToJson(it)) } })
        val tmp = File(file.parentFile, file.name + ".tmp")
        tmp.writeText(root.toString())
        tmp.renameTo(file)
    }

    private fun deckToJson(d: Deck) = JSONObject()
        .put("id", d.id).put("name", d.name).put("type", d.type.name)
        .put("lang", d.language?.tag ?: JSONObject.NULL)
        .put("studyMode", d.studyMode.name)
        .put("ipaEnabled", d.ipaEnabled).put("ttsEnabled", d.ttsEnabled).put("autoSpeak", d.autoSpeak)
        .put("newPerDay", d.newPerDay).put("reviewsPerDay", d.reviewsPerDay)
        .put("desiredRetention", d.desiredRetention)

    private fun deckFromJson(o: JSONObject) = Deck(
        id = o.getLong("id"),
        name = o.getString("name"),
        type = DeckType.valueOf(o.getString("type")),
        language = if (o.isNull("lang")) null else Languages.byTag(o.getString("lang")),
        studyMode = StudyMode.valueOf(o.optString("studyMode", "NORMAL")),
        ipaEnabled = o.optBoolean("ipaEnabled", true),
        ttsEnabled = o.optBoolean("ttsEnabled", true),
        autoSpeak = o.optBoolean("autoSpeak", false),
        newPerDay = o.optInt("newPerDay", 20),
        reviewsPerDay = o.optInt("reviewsPerDay", 200),
        desiredRetention = o.optInt("desiredRetention", 90),
    )

    private fun noteToJson(n: Note) = JSONObject()
        .put("id", n.id).put("deckId", n.deckId).put("front", n.front).put("back", n.back)
        .put("ipa", n.ipa).put("state", n.state.name)
        .put("dueAt", n.dueAt ?: JSONObject.NULL)
        .put("schedulerData", n.schedulerData ?: JSONObject.NULL)
        .put("createdAt", n.createdAt)

    private fun noteFromJson(o: JSONObject) = Note(
        id = o.getLong("id"),
        deckId = o.getLong("deckId"),
        front = o.getString("front"),
        back = o.getString("back"),
        ipa = o.optString("ipa", ""),
        state = NoteState.valueOf(o.getString("state")),
        dueAt = if (o.isNull("dueAt")) null else o.getLong("dueAt"),
        schedulerData = if (o.isNull("schedulerData")) null else o.getString("schedulerData"),
        createdAt = o.optLong("createdAt", 0L),
    )
}
