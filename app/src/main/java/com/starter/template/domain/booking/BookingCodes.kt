package com.starter.template.domain.booking

import kotlin.random.Random

object BookingCodes {
    private const val ALPHABET = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789"
    private const val LENGTH = 6

    fun next(existing: Set<String>, random: Random = Random.Default): String {
        repeat(32) {
            val suffix = buildString(LENGTH) {
                repeat(LENGTH) { append(ALPHABET[random.nextInt(ALPHABET.length)]) }
            }
            val code = "LUP-$suffix"
            if (code !in existing) return code
        }
        error("Could not allocate a unique booking code")
    }
}
