package com.example

import com.example.data.ConstraintsData
import com.example.lib.Validator
import com.example.model.ConstraintType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ValidatorTest {

    private fun constraint(type: ConstraintType) =
        ConstraintsData.allConstraints.first { it.type == type }

    @Test
    fun `empty text fails validation`() {
        val res = Validator.validate("   ", constraint(ConstraintType.MAX_SIX_WORDS))
        assertFalse(res.isValid)
        assertEquals(0, res.wordCount)
    }

    @Test
    fun `max six words allows 6 and rejects 7 with exact Persian message`() {
        val ok = Validator.validate("گربه سیاه پشت در ایستاده بود", constraint(ConstraintType.MAX_SIX_WORDS))
        assertTrue(ok.isValid)

        val fail = Validator.validate("یک دو سه چهار پنج شش هفت", constraint(ConstraintType.MAX_SIX_WORDS))
        assertFalse(fail.isValid)
        assertTrue("Got: ${fail.message}", fail.message.contains("۷ کلمه، حداکثر ۶"))
    }

    @Test
    fun `max four words enforces hardest limit`() {
        assertTrue(Validator.validate("سایه خیس پشت پنجره", constraint(ConstraintType.MAX_FOUR_WORDS)).isValid)
        assertFalse(Validator.validate("یک سایه خیس پشت پنجره", constraint(ConstraintType.MAX_FOUR_WORDS)).isValid)
    }

    @Test
    fun `has color detects Persian colors`() {
        assertTrue(Validator.validate("دستکش آبی روی پله افتاد", constraint(ConstraintType.HAS_COLOR)).isValid)
        assertFalse(Validator.validate("دستکش خیس روی پله افتاد", constraint(ConstraintType.HAS_COLOR)).isValid)
    }

    @Test
    fun `has number detects both digits and Persian words`() {
        assertTrue(Validator.validate("ساعت ۳ در زد", constraint(ConstraintType.HAS_NUMBER)).isValid)
        assertTrue(Validator.validate("سه نفر آرام رفتند", constraint(ConstraintType.HAS_NUMBER)).isValid)
        assertFalse(Validator.validate("یکم بعد کسی رد شد", constraint(ConstraintType.HAS_NUMBER)).isValid)
    }

    @Test
    fun `has animal detects animal nouns`() {
        assertTrue(Validator.validate("گربه سه‌پا آنجا بود", constraint(ConstraintType.HAS_ANIMAL)).isValid)
        assertFalse(Validator.validate("چراغ راهرو روشن ماند", constraint(ConstraintType.HAS_ANIMAL)).isValid)
    }

    @Test
    fun `starts with vabaad validates opening phrase`() {
        assertTrue(Validator.validate("و بعد چراغ خاموش شد", constraint(ConstraintType.STARTS_WITH_VABAAD)).isValid)
        assertFalse(Validator.validate("بعد چراغ خاموش شد", constraint(ConstraintType.STARTS_WITH_VABAAD)).isValid)
    }

    @Test
    fun `no verb rejects common Persian verbs and passes noun phrase`() {
        assertTrue(Validator.validate("بوی نعناع تازه، کفش‌های خیس، سکوتِ سنگین", constraint(ConstraintType.NO_VERB)).isValid)
        assertFalse(Validator.validate("کفش‌هایش خیس بود", constraint(ConstraintType.NO_VERB)).isValid)
    }

    @Test
    fun `scientific tone detects reasoning keywords`() {
        assertTrue(Validator.validate("به دلیل فشار هوا، بو بالا رفت", constraint(ConstraintType.SCIENTIFIC_TONE)).isValid)
        assertFalse(Validator.validate("همسایه فقط آرام خندید", constraint(ConstraintType.SCIENTIFIC_TONE)).isValid)
    }

    @Test
    fun `color or sound accepts either cue`() {
        assertTrue(Validator.validate("صدای زنگ سه بار پیچید", constraint(ConstraintType.COLOR_OR_SOUND)).isValid)
        assertTrue(Validator.validate("لکه قرمز روی دیوار", constraint(ConstraintType.COLOR_OR_SOUND)).isValid)
        assertFalse(Validator.validate("مردی آرام در رفت", constraint(ConstraintType.COLOR_OR_SOUND)).isValid)
    }
}
