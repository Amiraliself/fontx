package com.fontx.textstyles

class StyleDef(val fa: String, val en: String, val f: (String) -> String)

class Header(val fa: String, val en: String)

private val AZ = ('A'..'Z').toList()
private val AL = ('a'..'z').toList()
private val D09 = ('0'..'9').toList()

private val H_SCRIPT = mapOf(
    'B' to 0x212C, 'E' to 0x2130, 'F' to 0x2131, 'H' to 0x210B, 'I' to 0x2110,
    'L' to 0x2112, 'M' to 0x2133, 'R' to 0x211B, 'e' to 0x212F, 'g' to 0x210A, 'o' to 0x2134
)
private val H_ITALIC = mapOf('h' to 0x210E)
private val H_FRAKTUR = mapOf('C' to 0x212D, 'H' to 0x210C, 'I' to 0x2111, 'R' to 0x211C, 'Z' to 0x2128)
private val H_DOUBLE = mapOf(
    'C' to 0x2102, 'H' to 0x210D, 'N' to 0x2115, 'P' to 0x2119,
    'Q' to 0x211A, 'R' to 0x211D, 'Z' to 0x2124
)

private const val SMALL_CAPS_LOWER = "ᴀʙᴄᴅᴇꜰɢʜɪᴊᴋʟᴍɴᴏᴘǫʀꜱᴛᴜᴠᴡxʏᴢ"

private val SMALL_CAPS: Map<Char, Char> =
    AL.zip(SMALL_CAPS_LOWER.toList()).toMap() + AZ.zip(SMALL_CAPS_LOWER.toList()).toMap()

private val SUP: Map<Char, Char> =
    AL.zip("ᵃᵇᶜᵈᵉᶠᵍʰⁱʲᵏˡᵐⁿᵒᵖqʳˢᵗᵘᵛʷˣʸᶻ".toList()).toMap() +
        AZ.zip("ᴬᴮᶜᴰᴱᶠᴳᴴᴵᴶᴷᴸᴹᴺᴼᴾQᴿˢᵀᵁⱽᵂˣʸᶻ".toList()).toMap() +
        D09.zip("⁰¹²³⁴⁵⁶⁷⁸⁹".toList()).toMap()

private val SUB: Map<Char, Char> =
    AL.zip("ₐbcdₑfgₕᵢⱼₖₗₘₙₒₚqᵣₛₜᵤᵥwₓyz".toList()).toMap() +
        D09.zip("₀₁₂₃₄₅₆₇₈₉".toList()).toMap()

private val UPSIDE: Map<Char, Char> =
    AL.zip("ɐqɔpǝɟƃɥᴉɾʞlɯuodbɹsʇnʌʍxʎz".toList()).toMap() +
        AZ.zip("∀ᗺƆᗡƎℲ⅁HIſ⋊⅂WNOԀΌᴚS⊥∩ΛMX⅄Z".toList()).toMap() +
        D09.zip("0ƖᄅƐㄣϛ9ㄥ86".toList()).toMap() +
        mapOf(
            '.' to '˙', ',' to '\'', '?' to '¿', '!' to '¡', '(' to ')', ')' to '(',
            '[' to ']', ']' to '[', '<' to '>', '>' to '<', '&' to '⅋', '_' to '‾'
        )

private val ZUP = charArrayOf(
    '\u030D', '\u030E', '\u0304', '\u0305', '\u033F', '\u0311', '\u0306', '\u0310', '\u0352',
    '\u0357', '\u0351', '\u0307', '\u0308', '\u030A', '\u0342', '\u0343', '\u0344', '\u034A',
    '\u034B', '\u034C', '\u0303', '\u0302', '\u030C', '\u0350', '\u0300', '\u0301', '\u030B',
    '\u030F', '\u0312', '\u0313', '\u0314', '\u033D', '\u0309', '\u0363'
)
private val ZDN = charArrayOf(
    '\u0316', '\u0317', '\u0318', '\u0319', '\u031C', '\u031D', '\u031E', '\u031F', '\u0320',
    '\u0324', '\u0325', '\u0326', '\u0329', '\u032A', '\u032B', '\u032C', '\u032D', '\u032E',
    '\u032F', '\u0330', '\u0331', '\u0332', '\u0333', '\u0339', '\u033A', '\u033B', '\u033C',
    '\u0345', '\u0347', '\u0348', '\u0349', '\u034D', '\u034E', '\u0353', '\u0354', '\u0355',
    '\u0356', '\u0359', '\u035A', '\u0323'
)

private const val DUAL = "بپتثجچحخسشصضطظعغفقکگلمنهیئكيى"
private const val FA_LETTERS = "آأؤإئابةتثجحخدذرزسشصضطظعغفقكلمنهوىيپچژکگی"

private fun mathMap(
    text: String, upper: Int, lower: Int, digit: Int, holes: Map<Char, Int> = emptyMap()
): String {
    val sb = StringBuilder()
    for (ch in text) {
        val h = holes[ch]
        if (h != null) {
            sb.appendCodePoint(h)
        } else if (ch in 'A'..'Z' && upper > 0) {
            sb.appendCodePoint(upper + (ch - 'A'))
        } else if (ch in 'a'..'z' && lower > 0) {
            sb.appendCodePoint(lower + (ch - 'a'))
        } else if (ch in '0'..'9' && digit > 0) {
            sb.appendCodePoint(digit + (ch - '0'))
        } else {
            sb.append(ch)
        }
    }
    return sb.toString()
}

private fun mapChars(text: String, m: Map<Char, Char>): String {
    val sb = StringBuilder()
    for (ch in text) sb.append(m[ch] ?: ch)
    return sb.toString()
}

private fun circled(text: String): String {
    val sb = StringBuilder()
    for (c in text) {
        when (c) {
            in 'A'..'Z' -> sb.appendCodePoint(0x24B6 + (c - 'A'))
            in 'a'..'z' -> sb.appendCodePoint(0x24D0 + (c - 'a'))
            '0' -> sb.appendCodePoint(0x24EA)
            in '1'..'9' -> sb.appendCodePoint(0x2460 + (c - '1'))
            else -> sb.append(c)
        }
    }
    return sb.toString()
}

private fun lettersTo(text: String, base: Int, digitBase: Int = 0, zero: Int = 0): String {
    val sb = StringBuilder()
    for (c in text) {
        if (c in 'A'..'Z') {
            sb.appendCodePoint(base + (c - 'A'))
        } else if (c in 'a'..'z') {
            sb.appendCodePoint(base + (c - 'a'))
        } else if (c in '1'..'9' && digitBase > 0) {
            sb.appendCodePoint(digitBase + (c - '1'))
        } else if (c == '0' && zero > 0) {
            sb.appendCodePoint(zero)
        } else {
            sb.append(c)
        }
    }
    return sb.toString()
}

private fun fullwidth(text: String): String {
    val sb = StringBuilder()
    for (c in text) {
        if (c == ' ') {
            sb.append('\u3000')
        } else if (c in '!'..'~') {
            sb.append((0xFF01 + (c - '!')).toChar())
        } else {
            sb.append(c)
        }
    }
    return sb.toString()
}

private fun reverseText(text: String): String = StringBuilder(text).reverse().toString()

private fun upsideDown(text: String): String = reverseText(mapChars(text, UPSIDE))

private fun combining(text: String, mark: String): String {
    val sb = StringBuilder()
    for (c in text) {
        sb.append(c)
        if (c.isWhitespace() || c.isHighSurrogate()) continue
        sb.append(mark)
    }
    return sb.toString()
}

private fun zalgo(text: String, level: Int): String {
    val sb = StringBuilder()
    var seed = 7
    for (c in text) {
        sb.append(c)
        if (c.isWhitespace() || c.isHighSurrogate()) continue
        for (k in 0 until level) {
            seed = (seed * 31 + 17) % 9973
            sb.append(ZUP[seed % ZUP.size])
            seed = (seed * 31 + 17) % 9973
            sb.append(ZDN[seed % ZDN.size])
        }
    }
    return sb.toString()
}

private fun separate(text: String, sep: String): String {
    val parts = ArrayList<String>()
    var i = 0
    while (i < text.length) {
        val n = Character.charCount(text.codePointAt(i))
        parts.add(text.substring(i, i + n))
        i += n
    }
    val sb = StringBuilder()
    for (k in parts.indices) {
        sb.append(parts[k])
        if (k + 1 < parts.size && parts[k].isNotBlank() && parts[k + 1].isNotBlank()) {
            sb.append(sep)
        }
    }
    return sb.toString()
}

private fun wordsSep(text: String, sep: String): String {
    val words = text.trim().split(Regex("\\s+"))
    return words.joinToString(" " + sep + " ")
}

private fun perWord(text: String, pre: String, post: String): String {
    return text.split(" ").joinToString(" ") { if (it.isEmpty()) it else pre + it + post }
}

private fun kashida(text: String, n: Int): String {
    val sb = StringBuilder()
    for (i in text.indices) {
        val c = text[i]
        sb.append(c)
        if (i + 1 < text.length && DUAL.indexOf(c) >= 0 && FA_LETTERS.indexOf(text[i + 1]) >= 0) {
            for (k in 0 until n) sb.append('\u0640')
        }
    }
    return sb.toString()
}

private fun digitsTo(text: String, target: Int): String {
    val sb = StringBuilder()
    for (c in text) {
        val idx = when (c) {
            in '0'..'9' -> c - '0'
            in '\u06F0'..'\u06F9' -> c - '\u06F0'
            in '\u0660'..'\u0669' -> c - '\u0660'
            else -> -1
        }
        if (idx < 0) {
            sb.append(c)
        } else {
            val base = when (target) {
                0 -> '\u06F0'
                1 -> '\u0660'
                else -> '0'
            }
            sb.append(base + idx)
        }
    }
    return sb.toString()
}

private val FRAMES: List<Pair<String, String>> = listOf(
    "꧁" to "꧂", "【" to "】", "『" to "』", "「" to "」", "《" to "》", "〔" to "〕",
    "﴾" to "﴿", "❝" to "❞", "«" to "»", "✦ " to " ✦", "★ " to " ★", "☆ " to " ☆",
    "♡ " to " ♡", "♥ " to " ♥", "❀ " to " ❀", "✿ " to " ✿", "❁ " to " ❁", "✧ " to " ✧",
    "•°•✿ " to " ✿•°•", "⋆｡°✩ " to " ✩°｡⋆", "ʚ " to " ɞ", "𓆩 " to " 𓆪", "☾ " to " ☽",
    "♪ " to " ♪", "♫ " to " ♫", "┈┈➤ " to " ◄┈┈", "◥ " to " ◤", "╰┈➤ " to "",
    "─ ─ " to " ─ ─", "━━ " to " ━━", "▁▂▃ " to " ▃▂▁", "• " to " •", "· " to " ·",
    "彡 " to " 彡", "ღ " to " ღ", "❤ " to " ❤", "☪ " to " ☪", "✪ " to " ✪", "❖ " to " ❖",
    "⚝ " to " ⚝", "✯ " to " ✯", "☁ " to " ☁", "⚡ " to " ⚡", "♛ " to " ♛", "☠ " to " ☠",
    "⌘ " to " ⌘", "➳ " to " ➳", "↝ " to " ↜", "⊱ " to " ⊰", "▸ " to " ◂", "❮ " to " ❯",
    "‹ " to " ›", "☼ " to " ☼", "✺ " to " ✺", "❃ " to " ❃", "༺ " to " ༻", "☬ " to " ☬",
    "﷽ " to ""
)

object FontData {

    private val core: List<StyleDef> = listOf(
        StyleDef("ضخیم", "Bold") { mathMap(it, 0x1D400, 0x1D41A, 0x1D7CE) },
        StyleDef("کج", "Italic") { mathMap(it, 0x1D434, 0x1D44E, 0, H_ITALIC) },
        StyleDef("ضخیم کج", "Bold Italic") { mathMap(it, 0x1D468, 0x1D482, 0) },
        StyleDef("دست‌نویس", "Script") { mathMap(it, 0x1D49C, 0x1D4B6, 0, H_SCRIPT) },
        StyleDef("دست‌نویس ضخیم", "Bold Script") { mathMap(it, 0x1D4D0, 0x1D4EA, 0) },
        StyleDef("گوتیک", "Fraktur") { mathMap(it, 0x1D504, 0x1D51E, 0, H_FRAKTUR) },
        StyleDef("گوتیک ضخیم", "Bold Fraktur") { mathMap(it, 0x1D56C, 0x1D586, 0) },
        StyleDef("توخالی", "Double-struck") { mathMap(it, 0x1D538, 0x1D552, 0x1D7D8, H_DOUBLE) },
        StyleDef("بی‌سریف", "Sans") { mathMap(it, 0x1D5A0, 0x1D5BA, 0x1D7E2) },
        StyleDef("بی‌سریف ضخیم", "Sans Bold") { mathMap(it, 0x1D5D4, 0x1D5EE, 0x1D7EC) },
        StyleDef("بی‌سریف کج", "Sans Italic") { mathMap(it, 0x1D608, 0x1D622, 0) },
        StyleDef("بی‌سریف ضخیم کج", "Sans Bold Italic") { mathMap(it, 0x1D63C, 0x1D656, 0) },
        StyleDef("تک‌فاصله", "Monospace") { mathMap(it, 0x1D670, 0x1D68A, 0x1D7F6) },
        StyleDef("حباب", "Circled") { circled(it) },
        StyleDef("حباب سیاه", "Black Circled") { lettersTo(it, 0x1F150, 0x2776, 0x24FF) },
        StyleDef("مربع", "Squared") { lettersTo(it, 0x1F130) },
        StyleDef("مربع سیاه", "Black Squared") { lettersTo(it, 0x1F170) },
        StyleDef("پرانتزی", "Parenthesized") { lettersTo(it, 0x249C, 0x2474) },
        StyleDef("تمام‌عرض", "Fullwidth") { fullwidth(it) },
        StyleDef("حروف کوچک بزرگ‌نما", "Small Caps") { mapChars(it, SMALL_CAPS) },
        StyleDef("بالانویس", "Superscript") { mapChars(it, SUP) },
        StyleDef("زیرنویس", "Subscript") { mapChars(it, SUB) },
        StyleDef("وارونه", "Upside Down") { upsideDown(it) },
        StyleDef("آینه‌ای", "Reversed") { reverseText(it) }
    )

    private val comboIdx = listOf(0, 1, 3, 4, 5, 7, 12, 9, 19, 18)

    private val decos = listOf(
        Triple("خط زیر", "Underline", "\u0332"),
        Triple("خط‌خورده", "Strikethrough", "\u0336"),
        Triple("خط مایل", "Slash", "\u0338"),
        Triple("نقطه زیر", "Dot below", "\u0323"),
        Triple("خط بالا", "Overline", "\u0305"),
        Triple("موج زیر", "Wavy below", "\u0330")
    )

    private val marks: List<StyleDef> = listOf(
        StyleDef("خط زیر", "Underline") { combining(it, "\u0332") },
        StyleDef("خط زیر دوتایی", "Double underline") { combining(it, "\u0333") },
        StyleDef("خط‌خورده", "Strikethrough") { combining(it, "\u0336") },
        StyleDef("خط‌خورده کوتاه", "Short strike") { combining(it, "\u0335") },
        StyleDef("خط مایل", "Slash") { combining(it, "\u0338") },
        StyleDef("موج روی حروف", "Tilde") { combining(it, "\u0334") },
        StyleDef("نقطه زیر حروف", "Dot below") { combining(it, "\u0323") },
        StyleDef("خط بالا", "Overline") { combining(it, "\u0305") },
        StyleDef("خط بالای دوتایی", "Double overline") { combining(it, "\u033F") },
        StyleDef("ضربدر بالا", "Cross above") { combining(it, "\u033D") },
        StyleDef("موج زیر حروف", "Wavy below") { combining(it, "\u0330") },
        StyleDef("گلیچ", "Glitch") { zalgo(it, 1) },
        StyleDef("گلیچ شدید", "Heavy glitch") { zalgo(it, 3) }
    )

    private val seps: List<StyleDef> = listOf(
        StyleDef("فاصله بین حروف", "Spaced") { separate(it, " ") },
        StyleDef("نقطه بین حروف", "Dotted") { separate(it, "·") },
        StyleDef("ستاره بین حروف", "Stars") { separate(it, "✦") },
        StyleDef("قلب بین حروف", "Hearts") { separate(it, "♡") },
        StyleDef("فلش بین حروف", "Arrows") { separate(it, "➤") },
        StyleDef("خط‌تیره بین حروف", "Dashes") { separate(it, "-") },
        StyleDef("ستاره بین کلمات", "Star words") { wordsSep(it, "✦") },
        StyleDef("قلب بین کلمات", "Heart words") { wordsSep(it, "♡") },
        StyleDef("فلش بین کلمات", "Arrow words") { wordsSep(it, "➤") }
    )

    private val combos: List<StyleDef> by lazy {
        val l = ArrayList<StyleDef>()
        for (bi in comboIdx) {
            val b = core[bi]
            for (d in decos) {
                l.add(StyleDef(b.fa + " + " + d.first, b.en + " + " + d.second) {
                    combining(b.f(it), d.third)
                })
            }
        }
        l
    }

    private val framed: List<StyleDef> by lazy {
        val l = ArrayList<StyleDef>()
        for (bi in listOf(0, 3, 4, 5, 7, 19)) {
            val b = core[bi]
            for (k in 0 until 10) {
                val pre = FRAMES[k].first
                val post = FRAMES[k].second
                val tag = pre.trim() + " … " + post.trim()
                l.add(StyleDef(b.fa + "  " + tag, b.en + "  " + tag) { pre + b.f(it) + post })
            }
        }
        l
    }

    val english: List<Any> by lazy {
        val l = ArrayList<Any>()
        l.add(Header("استایل‌های اصلی", "Main styles"))
        l.addAll(core)
        l.add(Header("با خط و علامت", "Lines & marks"))
        l.addAll(marks)
        l.add(Header("جداکننده", "Separators"))
        l.addAll(seps)
        l.add(Header("ترکیبی", "Combined"))
        l.addAll(combos)
        l.add(Header("قاب‌دار", "Framed"))
        l.addAll(framed)
        l
    }

    private val wordFrames = listOf(
        "﴾" to "﴿", "【" to "】", "❝" to "❞", "✦" to "✦", "♡" to "♡",
        "『" to "』", "《" to "》", "꧁" to "꧂", "☾" to "☽", "❀" to "❀"
    )

    val persian: List<Any> by lazy {
        val l = ArrayList<Any>()
        l.add(Header("کشیده‌نویسی", "Kashida"))
        l.add(StyleDef("کشیده ۱", "Kashida 1") { kashida(it, 1) })
        l.add(StyleDef("کشیده ۲", "Kashida 2") { kashida(it, 2) })
        l.add(StyleDef("کشیده ۳", "Kashida 3") { kashida(it, 3) })
        l.add(StyleDef("کشیده و ستاره", "Kashida + star") { "✦ " + kashida(it, 2) + " ✦" })
        l.add(Header("جداکننده‌ها", "Separators"))
        l.add(StyleDef("فاصله بین حروف", "Spaced letters") { separate(it, " ") })
        l.add(StyleDef("نقطه بین حروف", "Dotted letters") { separate(it, "·") })
        l.add(StyleDef("ستاره بین حروف", "Star letters") { separate(it, "✦") })
        l.add(StyleDef("ستاره بین کلمات", "Star words") { wordsSep(it, "✦") })
        l.add(StyleDef("قلب بین کلمات", "Heart words") { wordsSep(it, "♡") })
        l.add(StyleDef("فلش بین کلمات", "Arrow words") { wordsSep(it, "➤") })
        l.add(StyleDef("خط بین کلمات", "Dash words") { wordsSep(it, "─") })
        l.add(Header("هر کلمه در قاب", "Each word framed"))
        for ((pre, post) in wordFrames) {
            l.add(StyleDef(pre + "کلمه" + post, pre + "word" + post) { perWord(it, pre, post) })
        }
        l.add(Header("ارقام", "Digits"))
        l.add(StyleDef("ارقام فارسی ۱۲۳", "Persian digits ۱۲۳") { digitsTo(it, 0) })
        l.add(StyleDef("ارقام عربی ١٢٣", "Arabic digits ١٢٣") { digitsTo(it, 1) })
        l.add(StyleDef("ارقام انگلیسی 123", "English digits 123") { digitsTo(it, 2) })
        l.add(StyleDef("ارقام دایره‌ای ①②③", "Circled digits") { circled(digitsTo(it, 2)) })
        l.add(StyleDef("ارقام سیاه ❶❷❸", "Black circled digits") {
            lettersTo(digitsTo(it, 2), 0x1F150, 0x2776, 0x24FF)
        })
        l
    }

    val frames: List<Any> by lazy {
        val l = ArrayList<Any>()
        l.add(Header("قاب دور کل متن", "Frame around the text"))
        for ((pre, post) in FRAMES) {
            val name = if (post.isEmpty()) pre.trim() + " …" else pre.trim() + " … " + post.trim()
            l.add(StyleDef(name, name) { pre + it + post })
        }
        l
    }
}
