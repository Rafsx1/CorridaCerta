package com.corridacerta.app

enum class Verdict { GOOD, MEDIUM, BAD }

data class RideResult(
    val perKm: Double,
    val perHour: Double,
    val rating: Double?,
    val verdict: Verdict
)

object RideEvaluator {
    fun evaluate(offer: RideOffer, s: Settings): RideResult {
        val perKm = offer.price / offer.totalKm
        val perHour = offer.price / (offer.totalMinutes / 60.0)

        var score = 0
        if (perKm >= s.minPerKm) score++
        if (perHour >= s.minPerHour) score++
        if (offer.rating == null || offer.rating >= s.minRating) score++

        val verdict = when (score) {
            3 -> Verdict.GOOD
            2 -> Verdict.MEDIUM
            else -> Verdict.BAD
        }
        return RideResult(perKm, perHour, offer.rating, verdict)
    }
}
