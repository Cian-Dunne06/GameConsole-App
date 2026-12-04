package model

import java.time.Year

/** `true` if [amount] is a real number that is zero or more; negatives, infinity and NaN are rejected. */
fun isValidAmount(amount: Double): Boolean = amount.isFinite() && amount >= 0.0

/** The years from [minYear] up to next year, both included. */
fun yearRange(minYear: Int): IntRange = minYear..Year.now().value + 1
