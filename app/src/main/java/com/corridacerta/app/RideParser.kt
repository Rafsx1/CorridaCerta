package com.corridacerta.app

import android.view.accessibility.AccessibilityNodeInfo

data class RideOffer(
    val price: Double,
    val totalKm: Double,
    val totalMinutes: Double,
    val rating: Double?
)

object RideParser {

    private val priceRegex = Regex("""R\$\s*(\d+(?:[.,]\d{1,2})?)""")
    private val kmRegex = Regex("""(\d+(?:[.,]\d+)?)\s*km""", RegexOption.IGNORE_CASE)
    private val minRegex = Regex("""(\d+)\s*min""", RegexOption.IGNORE_CASE)
    private val ratingRegex = Regex("""\b([1-5][.,]\d{1,2})\b""")

    fun collectText(node: AccessibilityNodeInfo?, out: MutableList<String>) {
        if (node == null) return
        node.text?.toString()?.let { if (it.isNotBlank()) out.add(it) }
        node.contentDescription?.toString()?.let { if (it.isNotBlank()) out.add(it) }
        for (i in 0 until node.childCount) {
            collectText(node.getChild(i), out)
        }
    }

    private fun num(s: String) = s.replace(",", ".").toDouble()

    fun parse(texts: List<String>): RideOffer? {
        val all = texts.joinToString(" | ")

        val price = priceRegex.find(all)?.groupValues?.get(1)?.let { num(it) } ?: return null

        val kms = kmRegex.findAll(all).map { num(it.groupValues[1]) }.toList()
        if (kms.isEmpty()) return null
        val totalKm = kms.sum()

        val mins = minRegex.findAll(all).map { it.groupValues[1].toDouble() }.toList()
        if (mins.isEmpty()) return null
        val totalMin = mins.sum()

        val rating = texts
            .firstNotNullOfOrNull { t ->
                if (t.contains("R$") || t.contains("km", true) || t.contains("min", true)) null
                else ratingRegex.find(t)?.groupValues?.get(1)?.let { num(it) }
            }

        return RideOffer(price, totalKm, totalMin, rating)
    }
}
