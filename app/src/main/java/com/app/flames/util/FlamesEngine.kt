package com.app.flames.util

import kotlin.math.abs

enum class FlamesResultType(
    val letter: Char,
    val title: String,
    val emoji: String,
    val description: String,
    val colorHex: String
) {
    FRIENDS('F', "Friends", "🤝", "A bond built on trust, laughter, and unbreakable support!", "#3A86EF"),
    LOVERS('L', "Lovers", "❤️", "Sparks fly whenever you two are together. True romance!", "#FF006E"),
    AFFECTION('A', "Affection", "🥰", "A deep, gentle warmth and care that holds you close.", "#FF5400"),
    MARRIAGE('M', "Marriage", "💍", "Destined for a lifetime of shared dreams and happiness!", "#7000FF"),
    ENEMY('E', "Enemy", "⚡", "Fiery friction! Intense arguments or playful rivalry.", "#D62828"),
    SIBLINGS('S', "Siblings", "🫂", "Protective, caring, and inseparable like family.", "#38B000")
}

data class FlamesCalculation(
    val yourName: String,
    val partnerName: String,
    val result: FlamesResultType,
    val matchPercentage: Int,
    val remainingLetterCount: Int,
    val eliminationSteps: List<String>
)

object FlamesEngine {

    fun calculate(yourName: String, partnerName: String): FlamesCalculation {
        val clean1 = yourName.trim().lowercase().replace(Regex("[^a-z]"), "")
        val clean2 = partnerName.trim().lowercase().replace(Regex("[^a-z]"), "")

        val list1 = clean1.toMutableList()
        val list2 = clean2.toMutableList()

        // Strike common letters
        val i1 = list1.iterator()
        while (i1.hasNext()) {
            val char = i1.next()
            if (list2.contains(char)) {
                i1.remove()
                list2.remove(char)
            }
        }

        val totalRemaining = list1.size + list2.size
        val count = if (totalRemaining == 0) 1 else totalRemaining

        // FLAMES elimination algorithm
        val flamesList = mutableListOf('F', 'L', 'A', 'M', 'E', 'S')
        val eliminationSteps = mutableListOf<String>()

        var index = 0
        while (flamesList.size > 1) {
            index = (index + count - 1) % flamesList.size
            val removed = flamesList.removeAt(index)
            eliminationSteps.add(removed.toString())
        }

        val finalChar = flamesList.first()
        val resultType = FlamesResultType.values().firstOrNull { it.letter == finalChar } ?: FlamesResultType.LOVERS

        // Calculate love percentage score based on name harmony
        val hashValue = abs((clean1 + clean2).hashCode())
        val baseScore = 60 + (hashValue % 39) // 60% to 98%
        val matchPercentage = when (resultType) {
            FlamesResultType.MARRIAGE -> baseScore.coerceAtLeast(88)
            FlamesResultType.LOVERS -> baseScore.coerceAtLeast(82)
            FlamesResultType.AFFECTION -> baseScore.coerceAtLeast(75)
            FlamesResultType.FRIENDS -> baseScore.coerceIn(65, 85)
            FlamesResultType.SIBLINGS -> baseScore.coerceIn(60, 80)
            FlamesResultType.ENEMY -> (35 + (hashValue % 30)).coerceAtMost(65)
        }

        return FlamesCalculation(
            yourName = yourName.trim(),
            partnerName = partnerName.trim(),
            result = resultType,
            matchPercentage = matchPercentage,
            remainingLetterCount = totalRemaining,
            eliminationSteps = eliminationSteps
        )
    }
}
