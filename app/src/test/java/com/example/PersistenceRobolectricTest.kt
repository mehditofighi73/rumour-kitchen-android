package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.lib.GameStateCodec
import com.example.lib.GameStorage
import com.example.model.GameState
import com.example.model.Screen
import com.example.store.GameAction
import com.example.store.GameReducer
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class PersistenceRobolectricTest {

    @Test
    fun `game state persists and restores cleanly under aks_v1`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val storage = GameStorage(context)
        storage.clearGame()

        var state = GameReducer.reduce(
            GameState(),
            GameAction.ConfirmSetup(names = listOf("ساقهٔ طلایی", "خانمِ سیاه", "آقای بی‌نام"), nowMs = 5000L, seed = 77L),
        )
        state = GameReducer.reduce(state, GameAction.HideRoleAndNext)
        state = GameReducer.reduce(state, GameAction.HideRoleAndNext)
        state = GameReducer.reduce(state, GameAction.HideRoleAndNext)
        state = GameReducer.reduce(state, GameAction.StartCooking)
        state = GameReducer.reduce(state, GameAction.SubmitIngredient("گربه سیاه پشت در", 3200L))

        storage.saveGame(state)
        val restored = storage.loadGame()
        assertNotNull(restored)
        assertEquals(Screen.COOK, restored!!.screen)
        assertEquals(3, restored.players.size)
        assertEquals(1, restored.round!!.ingredients.size)
        assertEquals("گربه سیاه پشت در", restored.round!!.ingredients.first().text)
        assertEquals(state.round!!.seed, restored.round!!.seed)

        val legacyJson = JSONObject(GameStateCodec.encode(state))
        legacyJson.getJSONObject("round").put("secretWitnessId", "p_2")
        val restoredLegacy = GameStateCodec.decode(legacyJson.toString())
        assertNotNull(restoredLegacy)
        assertEquals(state.round!!.baseRumor, restoredLegacy!!.round!!.baseRumor)

        // Sound toggle persistence
        assertTrue(storage.isSoundEnabled())
        storage.setSoundEnabled(false)
        assertFalse(storage.isSoundEnabled())

        storage.clearGame()
        assertNull(storage.loadGame())
    }
}
