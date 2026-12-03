package com.fontx.textstyles

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items as gridItems
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// ---------- زبان ----------

val LocalLang = compositionLocalOf { "fa" }

@Composable
fun tr(fa: String, en: String): String = if (LocalLang.current == "en") en else fa

// ---------- رنگ‌ها ----------

private val Bg = Color(0xFFF4FAF8)
private val Ink = Color(0xFF14313A)
private val Sub = Color(0xFF5F7A82)
private val Line = Color(0xFFDCEAE5)
private val Teal = Color(0xFF14B8A6)
private val Coral = Color(0xFFFF6B57)
private val Amber = Color(0xFFFFB020)
private val Sky = Color(0xFF3B9EFF)
private val Rose = Color(0xFFF43F5E)
private val Accents = listOf(Teal, Coral, Amber, Sky, Rose)

private fun Color.deep(): Color = Color(red * 0.78f, green * 0.78f, blue * 0.78f, alpha)

// ---------- کمکی‌ها ----------

private fun toast(ctx: Context, msg: String) {
    Toast.makeText(ctx, msg, Toast.LENGTH_SHORT).show()
}

private fun copyText(ctx: Context, text: String, msg: String) {
    val cm = ctx.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    cm.setPrimaryClip(ClipData.newPlainText("text", text))
    toast(ctx, msg)
}

private fun pasteText(ctx: Context): String {
    val cm = ctx.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    val clip = cm.primaryClip
    if (clip == null || clip.itemCount == 0) return ""
    return clip.getItemAt(0).coerceToText(ctx).toString()
}

private fun shareText(ctx: Context, s: String) {
    val i = Intent(Intent.ACTION_SEND)
    i.type = "text/plain"
    i.putExtra(Intent.EXTRA_TEXT, s)
    try {
        ctx.startActivity(Intent.createChooser(i, null))
    } catch (e: Exception) {
    }
}

private fun openIntent(ctx: Context, i: Intent, fail: String) {
    try {
        ctx.startActivity(i)
    } catch (e: Exception) {
        toast(ctx, fail)
    }
}

private fun openBazaar(ctx: Context, action: String, uri: String, fail: String) {
    openIntent(ctx, Intent(action, Uri.parse(uri)).setPackage("com.farsitel.bazaar"), fail)
}

// ---------- اکتیویتی ----------

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(0, 0),
            navigationBarStyle = SystemBarStyle.light(0, 0)
        )
        val prefs = Prefs(this)
        setContent {
            var lang by remember { mutableStateOf(prefs.lang) }
            CompositionLocalProvider(
                LocalLang provides lang,
                LocalLayoutDirection provides
                    (if (lang == "en") LayoutDirection.Ltr else LayoutDirection.Rtl)
            ) {
                MaterialTheme(colorScheme = lightColorScheme(primary = Teal, surface = Color.White)) {
                    App(prefs) { l ->
                        lang = l
                        prefs.lang = l
                    }
                }
            }
        }
    }
}

// ---------- قالب کلی ----------

@Composable
fun App(prefs: Prefs, onLang: (String) -> Unit) {
    val ctx = LocalContext.current
    var tab by remember { mutableIntStateOf(0) }
    var text by remember { mutableStateOf("") }
    var saved by remember { mutableStateOf(prefs.saved()) }
    var history by remember { mutableStateOf(prefs.history()) }
    val okMsg = tr("کپی شد ✓", "Copied ✓")
    val savedMsg = tr("ذخیره شد ♥", "Saved ♥")

    val doCopy: (String) -> Unit = { s ->
        if (s.isNotEmpty()) {
            copyText(ctx, s, okMsg)
            history = prefs.addHistory(s)
        }
    }
    val doSave: (String) -> Unit = { s ->
        if (s.isNotBlank()) {
            saved = prefs.addSaved(s)
            toast(ctx, savedMsg)
        }
    }
    val doShare: (String) -> Unit = { s -> shareText(ctx, s) }

    Column(Modifier.fillMaxSize().background(Bg).systemBarsPadding().imePadding()) {
        TopBar(onLang)
        Box(Modifier.weight(1f)) {
            when (tab) {
                0 -> StylesTab(text, { text = it }, doCopy, doSave, doShare)
                1 -> SymbolsTab(text, { text = it }, doCopy, doSave)
                2 -> SavedTab(saved, history, doCopy, { saved = prefs.removeSaved(it) }, { history = prefs.clearHistory() })
                else -> SupportTab()
            }
        }
        BottomBar(tab) { tab = it }
    }
}

@Composable
fun TopBar(onLang: (String) -> Unit) {
    val lang = LocalLang.current
    Row(
        Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically) {
            Text(tr("فونت ", "Font"), color = Ink, fontSize = 26.sp, fontWeight = FontWeight.ExtraBold)
            Text("X", color = Coral, fontSize = 30.sp, fontWeight = FontWeight.ExtraBold)
        }
        val pill = RoundedCornerShape(50)
        Row(Modifier.clip(pill).background(Color.White).border(1.dp, Line, pill).padding(3.dp)) {
            listOf("fa" to "فارسی", "en" to "EN").forEach { (code, label) ->
                val sel = lang == code
                Box(
                    Modifier
                        .clip(pill)
                        .background(if (sel) Teal else Color.Transparent)
                        .clickable { onLang(code) }
                        .padding(horizontal = 12.dp, vertical = 5.dp)
                ) {
                    Text(label, color = if (sel) Color.White else Sub, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun BottomBar(sel: Int, onSel: (Int) -> Unit) {
    val items = listOf(
        Triple("✨", tr("استایل", "Styles"), Teal),
        Triple("🔣", tr("نمادها", "Symbols"), Coral),
        Triple("♡", tr("ذخیره‌ها", "Saved"), Amber),
        Triple("💬", tr("پشتیبانی", "Support"), Sky)
    )
    Column(Modifier.fillMaxWidth().background(Color.White)) {
        Box(Modifier.fillMaxWidth().height(1.dp).background(Line))
        Row(Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 6.dp)) {
            items.forEachIndexed { i, item ->
                val on = i == sel
                Column(
                    Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(16.dp))
                        .background(if (on) item.third.copy(alpha = 0.13f) else Color.Transparent)
                        .clickable { onSel(i) }
                        .padding(vertical = 6.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(item.first, fontSize = 20.sp)
                    Text(
                        item.second,
                        color = if (on) item.third.deep() else Sub,
                        fontSize = 12.sp,
                        fontWeight = if (on) FontWeight.Bold else FontWeight.Normal
                    )
                }
            }
        }
    }
}

// ---------- اجزای مشترک ----------

@Composable
fun Panel(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val shape = RoundedCornerShape(20.dp)
    var m = modifier.fillMaxWidth().shadow(2.dp, shape).clip(shape).background(Color.White).border(1.dp, Line, shape)
    if (onClick != null) m = m.clickable { onClick() }
    Column(m, content = content)
}

@Composable
fun SoftBtn(text: String, c: Color, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Box(
        modifier
            .clip(RoundedCornerShape(14.dp))
            .background(c.copy(alpha = 0.13f))
            .clickable { onClick() }
            .padding(horizontal = 10.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(text, color = c.deep(), fontWeight = FontWeight.Bold, fontSize = 14.sp, textAlign = TextAlign.Center)
    }
}

@Composable
fun SolidBtn(text: String, c: Color, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Box(
        modifier
            .clip(RoundedCornerShape(14.dp))
            .background(c)
            .clickable { onClick() }
            .padding(horizontal = 14.dp, vertical = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(text, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 15.sp, textAlign = TextAlign.Center)
    }
}

@Composable
fun Chip(text: String, selected: Boolean, c: Color, onClick: () -> Unit) {
    val shape = RoundedCornerShape(50)
    Box(
        Modifier
            .clip(shape)
            .background(if (selected) c else Color.White)
            .border(1.dp, if (selected) c else Line, shape)
            .clickable { onClick() }
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        Text(
            text,
            color = if (selected) Color.White else Ink,
            fontWeight = FontWeight.SemiBold,
            fontSize = 14.sp
        )
    }
}

@Composable
fun InputBox(text: String, onText: (String) -> Unit, doCopy: (String) -> Unit, doSave: (String) -> Unit) {
    val ctx = LocalContext.current
    Panel(Modifier.padding(horizontal = 16.dp, vertical = 6.dp)) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            BasicTextField(
                value = text,
                onValueChange = onText,
                textStyle = TextStyle(fontSize = 20.sp, color = Ink),
                cursorBrush = SolidColor(Teal),
                modifier = Modifier.fillMaxWidth().heightIn(min = 40.dp, max = 110.dp),
                decorationBox = { inner ->
                    Box {
                        if (text.isEmpty()) {
                            Text(tr("متنت را اینجا بنویس…", "Type your text here…"), color = Sub, fontSize = 18.sp)
                        }
                        inner()
                    }
                }
            )
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                SoftBtn(tr("چسباندن", "Paste"), Sky, Modifier.weight(1f)) { onText(pasteText(ctx)) }
                SoftBtn(tr("کپی", "Copy"), Teal, Modifier.weight(1f)) { doCopy(text) }
                SoftBtn(tr("ذخیره", "Save"), Amber, Modifier.weight(1f)) { doSave(text) }
                SoftBtn(tr("پاک", "Clear"), Coral, Modifier.weight(1f)) { onText("") }
            }
        }
    }
}

// ---------- تب استایل ----------

@Composable
fun StylesTab(
    text: String,
    onText: (String) -> Unit,
    doCopy: (String) -> Unit,
    doSave: (String) -> Unit,
    doShare: (String) -> Unit
) {
    var group by remember { mutableIntStateOf(0) }
    val en = LocalLang.current == "en"
    val hasLatin = text.any { it in 'A'..'Z' || it in 'a'..'z' || it in '0'..'9' }
    val hasFa = text.any { it in '\u0600'..'\u06FF' }
    val sample = when (group) {
        0 -> if (hasLatin) text else "Hello World 123"
        1 -> if (hasFa) text else "سلام به فونت ایکس"
        else -> if (text.isBlank()) tr("متن شما", "Your text") else text
    }
    val list: List<Any> = when (group) {
        0 -> FontData.english
        1 -> FontData.persian
        else -> FontData.frames
    }
    val showHint = text.isNotBlank() && ((group == 0 && !hasLatin) || (group == 1 && !hasFa))

    Column(Modifier.fillMaxSize()) {
        InputBox(text, onText, doCopy, doSave)
        Row(
            Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Chip(tr("انگلیسی", "English"), group == 0, Teal) { group = 0 }
            Chip(tr("فارسی", "Persian"), group == 1, Coral) { group = 1 }
            Chip(tr("قاب‌ها", "Frames"), group == 2, Amber) { group = 2 }
        }
        if (showHint) {
            Text(
                if (group == 0) tr("این استایل‌ها فقط روی حروف انگلیسی اثر دارن؛ نمونه نشان داده شد.", "These styles only affect Latin letters; a sample is shown.")
                else tr("این استایل‌ها روی متن فارسی اثر دارن؛ نمونه نشان داده شد.", "These styles are for Persian text; a sample is shown."),
                color = Sub,
                fontSize = 13.sp,
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 2.dp)
            )
        }
        LazyColumn(
            Modifier.weight(1f).fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            itemsIndexed(list) { idx, item ->
                if (item is Header) {
                    Text(
                        if (en) item.en else item.fa,
                        color = Sub,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        modifier = Modifier.padding(top = 8.dp)
                    )
                } else if (item is StyleDef) {
                    val out = remember(item, sample) { item.f(sample) }
                    StyleCard(
                        if (en) item.en else item.fa,
                        out,
                        Accents[idx % Accents.size],
                        { doCopy(out) },
                        { doSave(out) },
                        { doShare(out) }
                    )
                }
            }
        }
    }
}

@Composable
fun StyleCard(
    name: String,
    out: String,
    c: Color,
    onCopy: () -> Unit,
    onSave: () -> Unit,
    onShare: () -> Unit
) {
    Panel(onClick = onCopy) {
        Row(Modifier.height(IntrinsicSize.Min)) {
            Box(Modifier.width(5.dp).fillMaxHeight().background(c))
            Column(Modifier.weight(1f).padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        Modifier
                            .clip(RoundedCornerShape(50))
                            .background(c.copy(alpha = 0.14f))
                            .padding(horizontal = 10.dp, vertical = 3.dp)
                    ) {
                        Text(name, color = c.deep(), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                    Spacer(Modifier.weight(1f))
                    Text("♡", color = Sub, fontSize = 22.sp, modifier = Modifier.clickable { onSave() }.padding(horizontal = 8.dp))
                    Text("↗", color = Sub, fontSize = 20.sp, modifier = Modifier.clickable { onShare() }.padding(horizontal = 8.dp))
                }
                Text(out, color = Ink, fontSize = 22.sp, lineHeight = 30.sp)
            }
        }
    }
}

// ---------- تب نمادها ----------

@Composable
fun SymbolsTab(text: String, onText: (String) -> Unit, doCopy: (String) -> Unit, doSave: (String) -> Unit) {
    val en = LocalLang.current == "en"
    var q by remember { mutableStateOf("") }
    var catId by remember { mutableStateOf("stars") }
    val cats = SymbolData.categories.filter { c ->
        val s = q.trim().lowercase()
        s.isEmpty() || c.fa.contains(s) || c.en.lowercase().contains(s) || c.kw.lowercase().contains(s)
    }
    val cur = cats.firstOrNull { it.id == catId } ?: cats.firstOrNull()
    val syms = remember(cur?.id) { if (cur == null) emptyList<Sym>() else SymbolData.load(cur) }

    Column(Modifier.fillMaxSize()) {
        InputBox(text, onText, doCopy, doSave)
        Panel(Modifier.padding(horizontal = 16.dp, vertical = 4.dp)) {
            BasicTextField(
                value = q,
                onValueChange = { q = it },
                singleLine = true,
                textStyle = TextStyle(fontSize = 16.sp, color = Ink),
                cursorBrush = SolidColor(Teal),
                modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp),
                decorationBox = { inner ->
                    Box {
                        if (q.isEmpty()) {
                            Text(
                                "🔍 " + tr("جستجوی دسته (قلب، فلش، موسیقی…)", "Search categories (heart, arrow…)"),
                                color = Sub,
                                fontSize = 15.sp
                            )
                        }
                        inner()
                    }
                }
            )
        }
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            itemsIndexed(cats) { i, c ->
                Chip(
                    c.emoji + " " + (if (en) c.en else c.fa),
                    cur?.id == c.id,
                    Accents[i % Accents.size]
                ) { catId = c.id }
            }
        }
        Text(
            tr("لمس: افزودن به متن بالا — نگه‌داشتن: کپی همان نماد", "Tap: add to the text above — Long-press: copy the symbol"),
            color = Sub,
            fontSize = 12.sp,
            modifier = Modifier.padding(horizontal = 20.dp)
        )
        if (cur != null) {
            LazyVerticalGrid(
                columns = if (cur.wide) GridCells.Adaptive(150.dp) else GridCells.Adaptive(56.dp),
                modifier = Modifier.weight(1f).fillMaxWidth(),
                contentPadding = PaddingValues(16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                gridItems(syms) { s ->
                    SymCell(s, cur.wide, { onText(text + s.value) }, { doCopy(s.value) })
                }
            }
        }
    }
}

@Composable
fun SymCell(s: Sym, wide: Boolean, onTap: () -> Unit, onLong: () -> Unit) {
    val tapNow by rememberUpdatedState(onTap)
    val longNow by rememberUpdatedState(onLong)
    val shape = RoundedCornerShape(14.dp)
    Box(
        Modifier
            .height(if (wide) 56.dp else 52.dp)
            .clip(shape)
            .background(Color.White)
            .border(1.dp, Line, shape)
            .pointerInput(Unit) {
                detectTapGestures(onTap = { tapNow() }, onLongPress = { longNow() })
            }
            .padding(4.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            s.show,
            color = Ink,
            fontSize = if (wide) 15.sp else 22.sp,
            maxLines = 2,
            textAlign = TextAlign.Center
        )
    }
}

// ---------- تب ذخیره‌ها ----------

@Composable
fun SavedTab(
    saved: List<String>,
    history: List<String>,
    doCopy: (String) -> Unit,
    onDelete: (String) -> Unit,
    onClearHistory: () -> Unit
) {
    LazyColumn(
        Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Text(tr("ذخیره‌شده‌ها", "Saved"), color = Ink, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold)
        }
        if (saved.isEmpty()) {
            item {
                Text(
                    tr("هنوز چیزی ذخیره نکردی. روی ♡ یا «ذخیره» بزن.", "Nothing saved yet. Tap ♡ or Save."),
                    color = Sub, fontSize = 15.sp
                )
            }
        }
        items(saved) { s -> RowCard(s, { doCopy(s) }, { onDelete(s) }) }
        item {
            Row(Modifier.fillMaxWidth().padding(top = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(
                    tr("اخیراً کپی‌شده", "Recently copied"),
                    color = Ink, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold,
                    modifier = Modifier.weight(1f)
                )
                if (history.isNotEmpty()) {
                    SoftBtn(tr("پاک کردن", "Clear"), Coral) { onClearHistory() }
                }
            }
        }
        if (history.isEmpty()) {
            item {
                Text(tr("هنوز چیزی کپی نکردی.", "Nothing copied yet."), color = Sub, fontSize = 15.sp)
            }
        }
        items(history) { s -> RowCard(s, { doCopy(s) }, null) }
    }
}

@Composable
fun RowCard(s: String, onCopy: () -> Unit, onDelete: (() -> Unit)?) {
    Panel(onClick = onCopy) {
        Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(s, color = Ink, fontSize = 20.sp, lineHeight = 28.sp, modifier = Modifier.weight(1f))
            if (onDelete != null) {
                Text("✕", color = Sub, fontSize = 18.sp, modifier = Modifier.clickable { onDelete() }.padding(8.dp))
            }
        }
    }
}

// ---------- تب پشتیبانی ----------

@Composable
fun SupportTab() {
    val ctx = LocalContext.current
    val copied = tr("کپی شد ✓", "Copied ✓")
    val fail = tr("باز نشد", "Could not open")
    val noBazaar = tr("بازار روی گوشی نصب نیست", "Bazaar is not installed")
    val subject = tr("پیام درباره‌ی فونت ایکس", "About FontX")
    val copyLabel = tr("کپی", "Copy")
    val openLabel = tr("باز کردن", "Open")

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text(tr("پشتیبانی", "Support"), color = Ink, fontSize = 26.sp, fontWeight = FontWeight.ExtraBold)
        Text(
            tr(
                "نظر، پیشنهاد یا مشکلی داری؟ از روبیکا یا ایمیل پیام بده.",
                "Have feedback, ideas or a problem? Message us on Rubika or by email."
            ),
            color = Sub, fontSize = 15.sp, lineHeight = 24.sp
        )
        ContactCard("💬", "Rubika", "@Amirali_asli_1", Teal, copyLabel, openLabel,
            { copyText(ctx, "@Amirali_asli_1", copied) },
            { openIntent(ctx, Intent(Intent.ACTION_VIEW, Uri.parse("https://rubika.ir/Amirali_asli_1")), fail) })
        ContactCard("💬", "Rubika", "@BaLe_KaBiR", Coral, copyLabel, openLabel,
            { copyText(ctx, "@BaLe_KaBiR", copied) },
            { openIntent(ctx, Intent(Intent.ACTION_VIEW, Uri.parse("https://rubika.ir/BaLe_KaBiR")), fail) })
        ContactCard("✉️", tr("ایمیل", "Email"), "ameraliking2@gmail.com", Sky, copyLabel,
            tr("ارسال ایمیل", "Send email"),
            { copyText(ctx, "ameraliking2@gmail.com", copied) },
            {
                openIntent(
                    ctx,
                    Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:ameraliking2@gmail.com"))
                        .putExtra(Intent.EXTRA_SUBJECT, subject),
                    fail
                )
            })

        Panel {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("⭐ " + tr("بازار", "Bazaar"), color = Ink, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                Text(
                    tr(
                        "اگر از برنامه راضی بودی، در بازار امتیاز و نظر بده.",
                        "If you like the app, rate it and leave a comment on Bazaar."
                    ),
                    color = Sub, fontSize = 14.sp, lineHeight = 22.sp
                )
                SolidBtn(tr("⭐ امتیاز و نظر در بازار", "⭐ Rate & comment on Bazaar"), Teal, Modifier.fillMaxWidth()) {
                    openBazaar(ctx, Intent.ACTION_EDIT, "bazaar://details?id=" + ctx.packageName, noBazaar)
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    SoftBtn(tr("📱 صفحه‌ی برنامه", "📱 App page"), Sky, Modifier.weight(1f)) {
                        openBazaar(ctx, Intent.ACTION_VIEW, "bazaar://details?id=" + ctx.packageName, noBazaar)
                    }
                    SoftBtn(tr("🧩 برنامه‌های دیگر", "🧩 More apps"), Coral, Modifier.weight(1f)) {
                        openBazaar(
                            ctx, Intent.ACTION_VIEW,
                            "bazaar://collection?slug=by_author&aid=931622196156", noBazaar
                        )
                    }
                }
            }
        }

        Panel {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("💡 " + tr("راهنما", "Guide"), color = Ink, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                Text(
                    tr(
                        "۱) متنت را بنویس یا بچسبان.\n" +
                            "۲) روی کارت هر استایل بزن تا کپی شود.\n" +
                            "۳) در اینستاگرام، تلگرام، روبیکا یا هر جای دیگر بچسبان.\n\n" +
                            "• نمادها: لمس = افزودن به متن، نگه‌داشتن = کپی همان نماد.\n" +
                            "• اگر نمادی روی گوشی دیگران مربع دیده شد، آن گوشی فونتش را ندارد.\n" +
                            "• برای فارسی فونت واقعی نداریم؛ کشیده‌نویسی، قاب و جداکننده داریم.\n" +
                            "• برنامه هیچ مجوزی نمی‌خواهد و هیچ اطلاعاتی ارسال یا ذخیره نمی‌کند.",
                        "1) Type or paste your text.\n" +
                            "2) Tap a style card to copy it.\n" +
                            "3) Paste it into Instagram, Telegram, Rubika or anywhere else.\n\n" +
                            "• Symbols: tap = add to text, long-press = copy that symbol.\n" +
                            "• If a symbol shows as a box on someone else's phone, their phone lacks that font.\n" +
                            "• Persian has no real fonts here; we offer kashida, frames and separators.\n" +
                            "• The app needs no permissions and never sends or stores your data."
                    ),
                    color = Sub, fontSize = 14.sp, lineHeight = 24.sp
                )
            }
        }
        Text(
            tr("فونت ایکس — نسخه‌ی ۱٫۰", "FontX — version 1.0"),
            color = Sub, fontSize = 12.sp
        )
        Spacer(Modifier.height(8.dp))
    }
}

@Composable
fun ContactCard(
    emoji: String,
    label: String,
    value: String,
    c: Color,
    copyLabel: String,
    openLabel: String,
    onCopy: () -> Unit,
    onOpen: () -> Unit
) {
    Panel {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Box(
                    Modifier.size(44.dp).clip(CircleShape).background(c.copy(alpha = 0.14f)),
                    contentAlignment = Alignment.Center
                ) { Text(emoji, fontSize = 20.sp) }
                Column {
                    Text(label, color = Sub, fontSize = 12.sp)
                    Text(value, color = Ink, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                }
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                SoftBtn(copyLabel, c, Modifier.weight(1f)) { onCopy() }
                SolidBtn(openLabel, c, Modifier.weight(1f)) { onOpen() }
            }
        }
    }
}
