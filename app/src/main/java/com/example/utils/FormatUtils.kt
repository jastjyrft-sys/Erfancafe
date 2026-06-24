package com.example.utils

import java.text.DecimalFormat

object FormatUtils {
    private val formatter = DecimalFormat("#,###")

    fun formatAmount(amount: Long): String {
        return formatter.format(amount)
    }

    private val yekan = arrayOf("صفر", "یک", "دو", "سه", "چهار", "پنج", "شش", "هفت", "هشت", "نه")
    private val dahgan = arrayOf("", "ده", "بیست", "سی", "چهل", "پنجاه", "شصت", "هفتاد", "هشتاد", "نود")
    private val dahha = arrayOf("ده", "یازده", "دوازده", "سیزده", "چهارده", "پانزده", "شانزده", "هفده", "هجده", "نوزده")
    private val sadgan = arrayOf("", "صد", "دویست", "سیصد", "چهارصد", "پانصد", "ششصد", "هفتصد", "هشتصد", "نهصد")
    private val hezar = arrayOf("", "هزار", "میلیون", "میلیارد", "تریلیون")

    fun toPersianWords(number: Long): String {
        if (number == 0L) return "صفر تومان"
        var num = number
        var i = 0
        var words = ""
        while (num > 0) {
            val part = (num % 1000).toInt()
            if (part > 0) {
                val partWord = convertThreeDigit(part)
                val suffix = hezar[i]
                words = if (words.isEmpty()) {
                    "$partWord $suffix".trim()
                } else {
                    "$partWord $suffix و $words".trim()
                }
            }
            num /= 1000
            i++
        }
        return "$words تومان"
    }

    private fun convertThreeDigit(number: Int): String {
        var num = number
        var word = ""
        val s = num / 100
        if (s > 0) {
            word += sadgan[s]
            num %= 100
        }
        if (num > 0) {
            if (word.isNotEmpty()) word += " و "
            if (num < 10) {
                word += yekan[num]
            } else if (num < 20) {
                word += dahha[num - 10]
            } else {
                val d = num / 10
                val y = num % 10
                word += dahgan[d]
                if (y > 0) {
                    word += " و " + yekan[y]
                }
            }
        }
        return word
    }
}
