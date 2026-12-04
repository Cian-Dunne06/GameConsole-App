package model

import java.time.Year

fun isValidAmount(amount: Double): Boolean = amount.isFinite() && amount >= 0.0

fun yearRange(minYear: Int): IntRange = minYear..Year.now().value + 1
