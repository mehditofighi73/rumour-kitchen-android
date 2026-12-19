package com.example.lib

import android.content.Context
import com.example.data.ConstraintsData
import com.example.model.Constraint
import com.example.model.ConstraintType
import com.example.model.DishMenu
import com.example.model.GameState
import com.example.model.Ingredient
import com.example.model.IngredientVotes
import com.example.model.Player
import com.example.model.Round
import com.example.model.RoundScoreDelta
import com.example.model.Screen
import com.example.model.VotePhase
import org.json.JSONArray
import org.json.JSONObject

object GameStateCodec {
    private const val VERSION = 1

    fun encode(state: GameState): String {
        val root = JSONObject()
        root.put("version", VERSION)
        root.put("screen", state.screen.name)
        root.put("previousScreen", state.previousScreen.name)
        root.put("totalRounds", state.totalRounds)
        root.put("playerCountDraft", state.playerCountDraft)
        root.put("startedAt", state.startedAt)
        root.put("masterSeed", state.masterSeed)

        val playersArr = JSONArray()
        state.players.forEach { p ->
            playersArr.put(
                JSONObject().apply {
                    put("id", p.id)
                    put("name", p.name)
                    put("score", p.score)
                    put("titles", JSONArray(p.titles))
                },
            )
        }
        root.put("players", playersArr)

        if (state.round != null) {
            root.put("round", encodeRound(state.round))
        }

        val histArr = JSONArray()
        state.history.forEach { histArr.put(encodeRound(it)) }
        root.put("history", histArr)
        return root.toString()
    }

    fun decode(raw: String): GameState? {
        return runCatching {
            val root = JSONObject(raw)
            if (root.optInt("version", 0) != VERSION) return null
            val players = mutableListOf<Player>()
            val pArr = root.optJSONArray("players") ?: JSONArray()
            for (i in 0 until pArr.length()) {
                val obj = pArr.getJSONObject(i)
                val tArr = obj.optJSONArray("titles") ?: JSONArray()
                val titles = (0 until tArr.length()).map { tArr.getString(it) }
                players.add(
                    Player(
                        id = obj.getString("id"),
                        name = obj.getString("name"),
                        score = obj.optInt("score", 0),
                        titles = titles,
                    ),
                )
            }
            val round = if (root.has("round") && !root.isNull("round")) {
                decodeRound(root.getJSONObject("round"))
            } else {
                null
            }
            val history = mutableListOf<Round>()
            val hArr = root.optJSONArray("history") ?: JSONArray()
            for (i in 0 until hArr.length()) {
                history.add(decodeRound(hArr.getJSONObject(i)))
            }
            val screen = runCatching { Screen.valueOf(root.getString("screen")) }.getOrDefault(Screen.HOME)
            val prev = runCatching { Screen.valueOf(root.optString("previousScreen", "HOME")) }
                .getOrDefault(Screen.HOME)
            GameState(
                screen = screen,
                previousScreen = prev,
                totalRounds = root.optInt("totalRounds", 3),
                playerCountDraft = root.optInt("playerCountDraft", 4).coerceIn(3, 12),
                players = players,
                round = round,
                history = history,
                startedAt = root.optLong("startedAt", 0L),
                masterSeed = root.optLong("masterSeed", 0L),
            )
        }.getOrNull()
    }

    private fun encodeRound(r: Round): JSONObject {
        val obj = JSONObject()
        obj.put("index", r.index)
        obj.put("seed", r.seed)
        obj.put("baseRumor", r.baseRumor)
        obj.put("constraintId", r.constraint.id)
        obj.put("constraintType", r.constraint.type.name)
        obj.put("constraintTitle", r.constraint.title)
        obj.put("constraintHint", r.constraint.hint)
        obj.put("constraintDifficulty", r.constraint.difficulty)
        obj.put("secretSaboteurId", r.secretSaboteurId)
        obj.put("secretWitnessId", r.secretWitnessId)
        obj.put("dealIndex", r.dealIndex)
        obj.put("dealRoleVisible", r.dealRoleVisible)
        obj.put("cookIndex", r.cookIndex)
        obj.put("votePhase", r.votePhase.name)
        obj.put("currentVoterIndex", r.currentVoterIndex)
        obj.put("suggestedSpices", JSONArray(r.suggestedSpices))
        obj.put("fastestPlayerId", r.fastestPlayerId)
        obj.put("saboteurCaught", r.saboteurCaught)
        obj.put("revealed", r.revealed)
        obj.put(
            "menu",
            JSONObject().apply {
                put("dishName", r.menu.dishName)
                put("price", r.menu.price)
                put("servedAtPersian", r.menu.servedAtPersian)
            },
        )
        val ingArr = JSONArray()
        r.ingredients.forEach { ing ->
            ingArr.put(
                JSONObject().apply {
                    put("id", ing.id)
                    put("authorId", ing.authorId)
                    put("text", ing.text)
                    put("isLie", ing.isLie)
                    put("responseMs", ing.responseMs)
                    put(
                        "votes",
                        JSONObject().apply {
                            put("believed", JSONArray(ing.votes.believed))
                            put("lieGuessed", JSONArray(ing.votes.lieGuessed))
                            put("best", JSONArray(ing.votes.best))
                        },
                    )
                },
            )
        }
        obj.put("ingredients", ingArr)

        val deltaArr = JSONArray()
        r.scoreDeltas.forEach { d ->
            deltaArr.put(
                JSONObject().apply {
                    put("playerId", d.playerId)
                    put("believedPoints", d.believedPoints)
                    put("lieCatchPoints", d.lieCatchPoints)
                    put("bestPoints", d.bestPoints)
                    put("saboteurBonusOrPenalty", d.saboteurBonusOrPenalty)
                    put("speedBonus", d.speedBonus)
                },
            )
        }
        obj.put("scoreDeltas", deltaArr)
        return obj
    }

    private fun decodeRound(obj: JSONObject): Round {
        val cId = obj.optString("constraintId", "")
        val matched = ConstraintsData.allConstraints.find { it.id == cId }
        val constraint = matched ?: Constraint(
            id = cId.ifEmpty { "max_6_words" },
            type = runCatching { ConstraintType.valueOf(obj.optString("constraintType")) }
                .getOrDefault(ConstraintType.MAX_SIX_WORDS),
            title = obj.optString("constraintTitle", ConstraintsData.allConstraints.first().title),
            hint = obj.optString("constraintHint", ConstraintsData.allConstraints.first().hint),
            difficulty = obj.optInt("constraintDifficulty", 1),
        )
        val sugArr = obj.optJSONArray("suggestedSpices") ?: JSONArray()
        val suggested = (0 until sugArr.length()).map { sugArr.getString(it) }

        val ingArr = obj.optJSONArray("ingredients") ?: JSONArray()
        val ingredients = mutableListOf<Ingredient>()
        for (i in 0 until ingArr.length()) {
            val io = ingArr.getJSONObject(i)
            val vo = io.optJSONObject("votes") ?: JSONObject()
            ingredients.add(
                Ingredient(
                    id = io.getString("id"),
                    authorId = io.getString("authorId"),
                    text = io.getString("text"),
                    isLie = io.optBoolean("isLie", false),
                    responseMs = io.optLong("responseMs", 0L),
                    votes = IngredientVotes(
                        believed = jsonStringList(vo.optJSONArray("believed")),
                        lieGuessed = jsonStringList(vo.optJSONArray("lieGuessed")),
                        best = jsonStringList(vo.optJSONArray("best")),
                    ),
                ),
            )
        }

        val dArr = obj.optJSONArray("scoreDeltas") ?: JSONArray()
        val deltas = mutableListOf<RoundScoreDelta>()
        for (i in 0 until dArr.length()) {
            val dob = dArr.getJSONObject(i)
            deltas.add(
                RoundScoreDelta(
                    playerId = dob.getString("playerId"),
                    believedPoints = dob.optInt("believedPoints", 0),
                    lieCatchPoints = dob.optInt("lieCatchPoints", 0),
                    bestPoints = dob.optInt("bestPoints", 0),
                    saboteurBonusOrPenalty = dob.optInt("saboteurBonusOrPenalty", 0),
                    speedBonus = dob.optInt("speedBonus", 0),
                ),
            )
        }

        val menuObj = obj.optJSONObject("menu")
        val menu = DishMenu(
            dishName = menuObj?.optString("dishName", "").orEmpty(),
            price = menuObj?.optString("price", "").orEmpty(),
            servedAtPersian = menuObj?.optString("servedAtPersian", "").orEmpty(),
        )

        return Round(
            index = obj.optInt("index", 1),
            seed = obj.optLong("seed", 0L),
            baseRumor = obj.optString("baseRumor", ""),
            constraint = constraint,
            secretSaboteurId = if (obj.isNull("secretSaboteurId")) null else obj.optString("secretSaboteurId"),
            secretWitnessId = if (obj.isNull("secretWitnessId")) null else obj.optString("secretWitnessId"),
            dealIndex = obj.optInt("dealIndex", 0),
            dealRoleVisible = obj.optBoolean("dealRoleVisible", false),
            cookIndex = obj.optInt("cookIndex", 0),
            votePhase = runCatching { VotePhase.valueOf(obj.optString("votePhase", "BELIEVED")) }
                .getOrDefault(VotePhase.BELIEVED),
            currentVoterIndex = obj.optInt("currentVoterIndex", 0),
            suggestedSpices = suggested,
            ingredients = ingredients,
            scoreDeltas = deltas,
            fastestPlayerId = if (obj.isNull("fastestPlayerId")) null else obj.optString("fastestPlayerId"),
            saboteurCaught = obj.optBoolean("saboteurCaught", false),
            menu = menu,
            revealed = obj.optBoolean("revealed", false),
        )
    }

    private fun jsonStringList(arr: JSONArray?): List<String> {
        if (arr == null) return emptyList()
        return (0 until arr.length()).map { arr.getString(it) }
    }
}

class GameStorage(context: Context) {
    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun saveGame(state: GameState) {
        if (state.players.isEmpty() || state.round == null) {
            clearGame()
            return
        }
        val encoded = GameStateCodec.encode(state)
        prefs.edit().putString(KEY_STATE, encoded).apply()
    }

    fun loadGame(): GameState? {
        val raw = prefs.getString(KEY_STATE, null) ?: return null
        return GameStateCodec.decode(raw)
    }

    fun clearGame() {
        prefs.edit().remove(KEY_STATE).apply()
    }

    fun isSoundEnabled(): Boolean = prefs.getBoolean(KEY_SOUND, true)

    fun setSoundEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_SOUND, enabled).apply()
    }

    companion object {
        const val PREFS_NAME = "rumour_kitchen_prefs"
        const val KEY_STATE = "aks_v1"
        const val KEY_SOUND = "aks_v1_sound"
    }
}
