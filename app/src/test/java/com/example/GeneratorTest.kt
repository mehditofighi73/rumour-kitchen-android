package com.example

import com.example.data.ConstraintsData
import com.example.data.RumorsData
import com.example.lib.Generator
import com.example.lib.SeededRng
import com.example.lib.Validator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class GeneratorTest {

    @Test
    fun `base rumor has no unresolved placeholders and ends with dot`() {
        val rng = SeededRng(42L)
        repeat(20) {
            val rumor = Generator.generateBaseRumor(rng)
            assertTrue("Rumor should be non-blank", rumor.isNotBlank())
            assertFalse("Unresolved placeholder in: $rumor", rumor.contains("{") || rumor.contains("}"))
            assertTrue("Rumor should come from the readable story bank: $rumor", rumor in RumorsData.baseRumors)
            assertTrue("Rumor should end with period: $rumor", rumor.endsWith("."))
        }
    }

    @Test
    fun `same seed produces identical rumor and dish`() {
        val r1 = Generator.generateBaseRumor(SeededRng(1370L))
        val r2 = Generator.generateBaseRumor(SeededRng(1370L))
        assertEquals(r1, r2)

        val d1 = Generator.generateDishName(SeededRng(1370L))
        val d2 = Generator.generateDishName(SeededRng(1370L))
        assertEquals(d1, d2)
    }

    @Test
    fun `20 consecutive games with different seeds produce varied rumors`() {
        val rumors = (1..20).map { i ->
            Generator.generateBaseRumor(SeededRng(i * 7919L))
        }.toSet()
        assertTrue("Expected varied rumors across 20 games, got ${rumors.size}", rumors.size >= 10)
    }

    @Test
    fun `suggested sentences satisfy the rule for the round`() {
        ConstraintsData.allConstraints.forEach { constraint ->
            val suggestions = Generator.generateSuggestedIngredients(
                rng = SeededRng(constraint.id.hashCode().toLong()),
                constraintType = constraint.type,
            )
            assertEquals(6, suggestions.size)
            assertTrue(
                "Suggestions should satisfy ${constraint.type}",
                suggestions.all { Validator.validate(it, constraint).isValid },
            )
        }
    }

    @Test
    fun `dish price contains persian digits and toman`() {
        val price = Generator.generatePrice(SeededRng(99L))
        assertTrue("Expected تومان in price: $price", price.contains("تومان"))
        assertTrue("Expected Persian thousands separator in price: $price", price.contains("٬"))
    }
}
