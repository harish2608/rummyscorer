package com.hmodugu.rummyscorer

data class Round(
    val scores: MutableMap<String, Int>,
    val scoreTypes: MutableMap<String, String> = mutableMapOf() // To store "Drop", "M Drop", "Full", etc.
)