package com.example.lib

import com.example.model.Player

object Titles {
    fun titleForRank(rankIndex: Int, score: Int): String {
        return when {
            score >= 18 -> "خیالِ میلیونی"
            rankIndex == 0 && score >= 10 -> "معمارِ افسانه"
            rankIndex == 0 -> "استادِ ریاضیِ دروغ"
            rankIndex == 1 && score >= 8 -> "معمارِ افسانه"
            rankIndex == 1 -> "استادِ ریاضیِ دروغ"
            rankIndex == 2 -> "نویسندهٔ کوچک"
            else -> "ساقهٔ شایعه"
        }
    }

    fun assignTitles(players: List<Player>): List<Player> {
        val sortedIds = players.sortedByDescending { it.score }.map { it.id }
        return players.map { p ->
            val rank = sortedIds.indexOf(p.id).coerceAtLeast(0)
            val title = titleForRank(rank, p.score)
            p.copy(titles = listOf(title))
        }
    }
}
