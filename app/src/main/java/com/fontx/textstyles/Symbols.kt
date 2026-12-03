package com.fontx.textstyles

import android.graphics.Paint

class Sym(val show: String, val value: String)

class SymCat(
    val id: String,
    val emoji: String,
    val fa: String,
    val en: String,
    val kw: String,
    val ranges: List<IntRange>,
    val extra: String,
    val delim: String = " ",
    val wide: Boolean = false
)

object SymbolData {
    private val paint = Paint()
    private val cache = HashMap<String, List<Sym>>()

    val categories: List<SymCat> = listOf(
        SymCat(
            "stars", "⭐", "ستاره و قلب", "Stars & hearts", "ستاره قلب گل star heart flower",
            emptyList(),
            "★ ☆ ✦ ✧ ✩ ✪ ✫ ✬ ✭ ✮ ✯ ✰ ⚝ ✡ ✴ ✵ ✶ ✷ ✸ ✹ ✺ ❂ ❄ ❅ ❆ ✢ ✣ ✤ ✥ ✱ ✲ ✳ ❊ ❉ ❋ " +
                "♥ ♡ ❤ ❥ ❣ ❦ ❧ ღ ☘ ❀ ✿ ❁ ❃ ✽ ✾ ✻ ✼ ☀ ☼ ☾ ☽ ☄ ⚡ ✨ ♛ ♚ ♕ ♔ ☠ ☮ ☯ ☪ ☢ ☣ ♠ ♣ ♦ ♧ ♤ ♢"
        ),
        SymCat(
            "brackets", "🔖", "پرانتز و قاب", "Brackets & quotes", "پرانتز قاب نقل قول bracket quote frame",
            emptyList(),
            "﴾ ﴿ 【 】 『 』 「 」 《 》 〈 〉 〔 〕 〖 〗 〘 〙 〚 〛 ⟦ ⟧ ⟨ ⟩ ⟪ ⟫ ⦅ ⦆ ❨ ❩ ❪ ❫ ❬ ❭ ❮ ❯ ❰ ❱ ❲ ❳ ❴ ❵ " +
                "⌈ ⌉ ⌊ ⌋ ⎡ ⎤ ⎣ ⎦ « » ‹ › ❝ ❞ ❛ ❜ ‘ ’ “ ” „ ‟ ⸨ ⸩ ⁅ ⁆ ༺ ༻ ༼ ༽ ꧁ ꧂"
        ),
        SymCat(
            "arrows", "➡️", "فلش‌ها", "Arrows", "فلش پیکان جهت arrow",
            listOf(0x2190..0x21FF, 0x27F0..0x27FF, 0x2900..0x297F, 0x2B00..0x2BFF),
            "➤ ➔ ➜ ➝ ➞ ➟ ➡ ➢ ➣ ➥ ➦ ➧ ➨ ➩ ➪ ➫ ➬ ➭ ➮ ➯ ➱ ➲ ➳ ➴ ➵ ➶ ➷ ➸ ➹ ➺ ➻ ➼ ➽ ➾"
        ),
        SymCat(
            "persian", "🕌", "فارسی و عربی", "Persian & Arabic", "فارسی عربی علامت ارقام persian arabic digits",
            listOf(0xFDF0..0xFDFF),
            "﴾ ﴿ ﷽ ﷲ ﷺ ﷻ ؟ ؛ ، ٪ ٭ ۔ ۞ ۩ ـ ٫ ٬ ۝ ﹏ ﹎ ؋ « » ۰ ۱ ۲ ۳ ۴ ۵ ۶ ۷ ۸ ۹ ٠ ١ ٢ ٣ ٤ ٥ ٦ ٧ ٨ ٩"
        ),
        SymCat(
            "separators", "➖", "جداکننده و خط", "Separators & lines", "جداکننده خط بیو separator line bio divider",
            emptyList(),
            "━━━━━━━━━━ ═══════════ ───────── ┈┈┈┈┈┈┈ ┅┅┅┅┅┅┅ ╌╌╌╌╌╌╌ ▬▬▬▬▬▬▬ ▁▁▁▁▁▁▁ ▂▂▂▂▂▂▂ " +
                "⋯⋯⋯⋯⋯ ┄┄┄┄┄┄ ◦•◦•◦•◦•◦ ☆★☆★☆★☆ ❥❥❥❥❥❥ ·:·:·:·:· ✦✧✦✧✦✧✦ ⟡⟡⟡⟡⟡ ┏━━━━━━━┓ ┗━━━━━━━┛ " +
                "╔═══════╗ ╚═══════╝ ╭───────╮ ╰───────╯ ⸻⸻⸻ ~~~~~~~~ ⁂⁂⁂ ꕥꕥꕥꕥ ▰▱▰▱▰▱ ▓▒░░▒▓ ░▒▓███▓▒░ " +
                "◈◈◈ ✧･ﾟ:*✧･ﾟ:* ⋆｡°✩｡⋆ ┈┈➤ ╰┈➤ ➳➳➳ ↝↝↝ ⊱⋅──────────⋅⊰",
            " ", true
        ),
        SymCat(
            "kaomoji", "😊", "ایموتیکون متنی", "Text faces", "ایموتیکون چهره خنده kaomoji emoticon face",
            emptyList(),
            "(｡♥‿♥｡)|(づ｡◕‿‿◕｡)づ|ʕ•ᴥ•ʔ|(◕‿◕✿)|٩(◕‿◕｡)۶|( ͡° ͜ʖ ͡°)|(╯°□°）╯︵ ┻━┻|¯\\_(ツ)_/¯|(ノಠ益ಠ)ノ|" +
                "(｡•́︿•̀｡)|♪(´▽｀)|☆*:.｡.o(≧▽≦)o.｡.:*☆|(≧◡≦)|(¬‿¬)|ヽ(´▽`)/|(ᵔᴥᵔ)|ᕕ( ᐛ )ᕗ|(っ◔◡◔)っ ♥|" +
                "(◍•ᴗ•◍)❤|(*^‿^*)|ʕ•́ᴥ•̀ʔっ♡|(⌐■_■)|(￣▽￣)ノ|(´;ω;`)|(T_T)|(^_^)|(≖ᴗ≖)|(◠‿◠)|" +
                "(ﾉ◕ヮ◕)ﾉ*:･ﾟ✧|(づ￣ ³￣)づ|୧(๑•̀⌄•́๑)૭|(✿◠‿◠)",
            "|", true
        ),
        SymCat(
            "music", "🎵", "موسیقی", "Music", "موسیقی آهنگ نت music note",
            listOf(0x266A..0x266F),
            "♩ ♪ ♫ ♬ ♭ ♮ ♯ 𝄞 𝄢"
        ),
        SymCat(
            "dingbats", "✂️", "نمادهای تزئینی", "Dingbats", "تزئینی دینگبت dingbat",
            listOf(0x2700..0x27BF), ""
        ),
        SymCat(
            "misc", "☀️", "نمادهای متفرقه", "Misc symbols", "متفرقه آب و هوا misc symbol weather",
            listOf(0x2600..0x26FF), ""
        ),
        SymCat(
            "math", "➗", "ریاضی", "Math", "ریاضی عدد جمع math number",
            listOf(0x2200..0x22FF, 0x2070..0x209F),
            "± × ÷ √ ∞ ≈ ≠ ≤ ≥ ² ³ ½ ¼ ¾ ‰ π Σ Δ Ω µ ° ¹ º ª"
        ),
        SymCat(
            "shapes", "🔷", "اشکال", "Shapes", "شکل مربع دایره مثلث shape square circle",
            listOf(0x25A0..0x25FF), ""
        ),
        SymCat(
            "lines", "📏", "خط و بلوک", "Box & blocks", "خط جدول بلوک box line block",
            listOf(0x2500..0x259F), ""
        ),
        SymCat(
            "currency", "💰", "ارز", "Currency", "ارز پول دلار currency money",
            listOf(0x20A0..0x20CF),
            "\$ £ ¥ € ¢ ﷼"
        ),
        SymCat(
            "letters", "🔤", "حروف و اعداد ویژه", "Special letters", "حرف عدد دایره letter number circled",
            listOf(0x2100..0x214F, 0x2150..0x218F, 0x2460..0x24FF), ""
        ),
        SymCat(
            "punct", "❗", "علائم نگارشی", "Punctuation", "علامت نگارشی punctuation",
            listOf(0x2010..0x2027, 0x2030..0x205E, 0x3001..0x303F),
            "§ ¶ † ‡ • ‣ ※ ¿ ¡ ‼ ‽ ⁂"
        ),
        SymCat(
            "games", "🎲", "بازی و فال", "Games & zodiac", "بازی شطرنج فال ورق game chess zodiac cards dice",
            listOf(0x2648..0x2653, 0x2654..0x265F, 0x2660..0x2667, 0x2680..0x2685), ""
        ),
        SymCat(
            "nature", "🍃", "طبیعت و اشیا", "Nature & objects", "طبیعت اشیا هوا nature object weather",
            emptyList(),
            "☀ ☁ ☂ ☃ ☄ ☔ ⛅ ⛄ ❄ ❅ ❆ ☘ ♨ ⚡ ☾ ☽ ☼ ⛈ ⛱ ⛰ ⛲ ⛺ ⛵ ✈ ⚓ ☎ ✉ ✂ ✏ ✒ ✎ ♻ ⚑ ⚙ ⚖ ⚔ ✝ ☪ ☸ ✡ ☦"
        ),
        SymCat(
            "braille", "⠿", "بریل", "Braille", "بریل braille",
            listOf(0x2800..0x28FF), ""
        ),
        SymCat(
            "invisible", "👻", "فاصله‌های نامرئی", "Invisible spaces", "نامرئی فاصله خالی invisible empty blank space",
            emptyList(), "", " ", true
        )
    )

    fun load(c: SymCat): List<Sym> {
        val cached = cache[c.id]
        if (cached != null) return cached
        val out = ArrayList<Sym>()
        if (c.id == "invisible") {
            out.add(Sym("Braille blank", "\u2800"))
            out.add(Sym("Hangul filler", "\u3164"))
            out.add(Sym("ZWNJ", "\u200C"))
            out.add(Sym("ZWSP", "\u200B"))
            out.add(Sym("Em space", "\u2003"))
            out.add(Sym("Thin space", "\u2009"))
            out.add(Sym("No-break space", "\u00A0"))
            out.add(Sym("Word joiner", "\u2060"))
        } else {
            val seen = HashSet<String>()
            for (tok in c.extra.split(c.delim)) {
                if (tok.isEmpty() || !seen.add(tok)) continue
                if (c.wide || paint.hasGlyph(tok)) out.add(Sym(tok, tok))
            }
            for (r in c.ranges) {
                for (cp in r) {
                    if (Character.getType(cp) == Character.UNASSIGNED.toInt()) continue
                    if (Character.isISOControl(cp)) continue
                    val s = String(Character.toChars(cp))
                    if (seen.add(s) && paint.hasGlyph(s)) out.add(Sym(s, s))
                }
            }
        }
        cache[c.id] = out
        return out
    }
}
