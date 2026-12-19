package com.example.lib

import com.example.data.ConstraintsData
import com.example.data.RolesData
import com.example.data.RumorsData
import com.example.model.Constraint
import com.example.model.ConstraintType
import com.example.model.DishMenu

object Generator {

    fun generateBaseRumor(rng: SeededRng): String {
        return rng.pick(RumorsData.baseRumors)
    }

    fun generateConstraint(rng: SeededRng, maxDifficulty: Int = 3): Constraint {
        val pool = ConstraintsData.allConstraints.filter { it.difficulty <= maxDifficulty }
        return if (pool.isNotEmpty()) rng.pick(pool) else ConstraintsData.allConstraints.first()
    }

    fun generateDishName(rng: SeededRng): String {
        val type = rng.pick(RumorsData.dishTypes)
        val adj = rng.pick(RumorsData.dishAdjectives)
        val sauce = rng.pick(RumorsData.dishSauces)
        return "$type $adj با $sauce"
    }

    fun generatePrice(rng: SeededRng): String {
        val base = (25 + rng.nextInt(90)) * 1000 + (rng.pick(listOf(0, 500, 900)))
        val discount = rng.pick(RumorsData.funnyPriceDiscounts)
        return "${FaUtils.formatFaPrice(base)} تومان ($discount)"
    }

    fun generateDishMenu(rng: SeededRng, dateMillis: Long = System.currentTimeMillis()): DishMenu {
        return DishMenu(
            dishName = generateDishName(rng),
            price = generatePrice(rng),
            servedAtPersian = FaUtils.currentPersianDateString(dateMillis),
        )
    }

    fun generateSuggestedIngredients(
        rng: SeededRng,
        constraintType: ConstraintType,
        count: Int = 6,
    ): List<String> {
        val suggestions = RumorsData.suggestedIngredientsByConstraint[constraintType]
            ?: error("No suggestions configured for constraint: $constraintType")
        return rng.pickDistinct(suggestions, count)
    }

    fun generateDefaultPlayerNames(count: Int, seed: Long): List<String> {
        val rng = SeededRng(seed)
        return rng.pickDistinct(RolesData.defaultPlayerNames, count)
    }

    fun deriveRoundSeed(masterSeed: Long, roundIndex: Int): Long {
        return masterSeed xor ((roundIndex.toLong() + 1L) * 0x9E3779B9L)
    }
}
