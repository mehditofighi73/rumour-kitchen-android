package com.example.lib

import android.content.ClipData
import android.content.ClipboardManager
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.DashPathEffect
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import androidx.core.content.FileProvider
import androidx.core.content.res.ResourcesCompat
import com.example.R
import com.example.model.GameState
import com.example.model.Round
import java.io.File
import java.io.FileOutputStream

object MenuExport {

    fun buildShareText(state: GameState, round: Round): String {
        val playersById = state.players.associateBy { it.id }
        val sb = StringBuilder()
        sb.appendLine("🍲 منوی امشب — آشپزخانهٔ شایعات (دور ${FaUtils.toFaNumber(round.index)})")
        sb.appendLine("🍽 ${round.menu.dishName}")
        sb.appendLine("💰 قیمت: ${round.menu.price}")
        sb.appendLine("📅 تاریخ سرو: ${round.menu.servedAtPersian}")
        sb.appendLine()
        sb.appendLine("📜 شایعهٔ اصلی:")
        sb.appendLine(round.baseRumor)
        sb.appendLine()
        sb.appendLine("📝 جمله‌هایی که به شایعه اضافه شد:")
        round.ingredients.forEachIndexed { idx, ing ->
            val name = playersById[ing.authorId]?.name ?: "ناشناس"
            val tag = if (ing.isLie) " [دروغِ خرابکار]" else ""
            sb.appendLine("${FaUtils.toFaNumber(idx + 1)}. $name$tag: ${ing.text}")
        }
        sb.appendLine()
        val chefs = state.players.joinToString("، ") { it.name }
        sb.appendLine("👨‍🍳 سرآشپزها: $chefs")
        val saboteurName = playersById[round.secretSaboteurId]?.name
        if (saboteurName != null) {
            sb.appendLine("🕵️ خرابکار: $saboteurName")
        }
        val bestWinner = round.ingredients.maxByOrNull { it.votes.best.size }
        if (bestWinner != null && bestWinner.votes.best.isNotEmpty()) {
            sb.appendLine("⭐ بهترین جمله: ${playersById[bestWinner.authorId]?.name ?: ""}")
        }
        return sb.toString().trim()
    }

    fun copyMenuText(context: Context, state: GameState, round: Round) {
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        val text = buildShareText(state, round)
        clipboard.setPrimaryClip(ClipData.newPlainText("منوی آشپزخانهٔ شایعات", text))
    }

    fun renderMenuBitmap(context: Context, state: GameState, round: Round): Bitmap {
        val width = 1080
        val pad = 76
        val cardLeft = 48f
        val cardRight = width - 48f
        val contentWidth = (cardRight - cardLeft - pad * 2).toInt()
        val typeface = ResourcesCompat.getFont(context, R.font.vazirmatn) ?: Typeface.DEFAULT
        val boldTypeface = Typeface.create(typeface, Typeface.BOLD)

        val playersById = state.players.associateBy { it.id }

        val titlePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFF2B1E14.toInt()
            textSize = 54f
            this.typeface = boldTypeface
            textAlign = Paint.Align.CENTER
        }
        val subtitlePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFF9E6208.toInt()
            textSize = 30f
            this.typeface = boldTypeface
            textAlign = Paint.Align.CENTER
        }
        val dishPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFFB63229.toInt()
            textSize = 40f
            this.typeface = boldTypeface
        }
        val bodyPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFF2B1E14.toInt()
            textSize = 31f
            this.typeface = typeface
        }
        val mutedPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFF6E5743.toInt()
            textSize = 27f
            this.typeface = typeface
        }
        val labelPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFF2B7A4B.toInt()
            textSize = 28f
            this.typeface = boldTypeface
        }

        fun makeLayout(text: String, paint: TextPaint, align: Layout.Alignment = Layout.Alignment.ALIGN_CENTER): StaticLayout {
            return StaticLayout.Builder.obtain(text, 0, text.length, paint, contentWidth)
                .setAlignment(align)
                .setLineSpacing(10f, 1.0f)
                .setIncludePad(true)
                .build()
        }

        val dishLayout = makeLayout(round.menu.dishName, dishPaint, Layout.Alignment.ALIGN_CENTER)
        val priceLayout = makeLayout(round.menu.price, mutedPaint, Layout.Alignment.ALIGN_CENTER)
        val rumorLayout = makeLayout(round.baseRumor, bodyPaint, Layout.Alignment.ALIGN_NORMAL)
        val ingredientLayouts = round.ingredients.mapIndexed { idx, ing ->
            val author = playersById[ing.authorId]?.name ?: "سرآشپز"
            val mark = if (ing.isLie) " (دروغِ خرابکار)" else ""
            makeLayout(
                "${FaUtils.toFaNumber(idx + 1)}. $author$mark: ${ing.text}",
                bodyPaint,
                Layout.Alignment.ALIGN_NORMAL,
            )
        }
        val chefsLine = "سرآشپزها: " + state.players.joinToString("، ") { it.name }
        val chefsLayout = makeLayout(chefsLine, mutedPaint, Layout.Alignment.ALIGN_CENTER)
        val saboteurName = playersById[round.secretSaboteurId]?.name ?: "نامشخص"
        val footerLayout = makeLayout(
            "خرابکار این دور: $saboteurName  •  ${round.menu.servedAtPersian}",
            labelPaint,
            Layout.Alignment.ALIGN_CENTER,
        )

        var totalHeight = 250 + dishLayout.height + 24 + priceLayout.height + 64 +
            rumorLayout.height + 80 + ingredientLayouts.sumOf { it.height + 22 } +
            80 + chefsLayout.height + 36 + footerLayout.height + 150
        totalHeight = totalHeight.coerceAtLeast(1350)

        val bitmap = Bitmap.createBitmap(width, totalHeight, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        // Charcoal dark outer background
        canvas.drawColor(0xFF1D1713.toInt())

        // Parchment card
        val cardRect = RectF(cardLeft, 48f, cardRight, totalHeight - 48f)
        val paperPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFFF8EFDC.toInt() }
        canvas.drawRoundRect(cardRect, 36f, 36f, paperPaint)

        // Outer amber border
        val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFFD3BA8E.toInt()
            style = Paint.Style.STROKE
            strokeWidth = 5f
        }
        canvas.drawRoundRect(cardRect, 36f, 36f, borderPaint)

        // Dashed inner recipe border
        val innerRect = RectF(cardLeft + 24f, 72f, cardRight - 24f, totalHeight - 72f)
        val dashPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFFCBB288.toInt()
            style = Paint.Style.STROKE
            strokeWidth = 3f
            pathEffect = DashPathEffect(floatArrayOf(16f, 12f), 0f)
        }
        canvas.drawRoundRect(innerRect, 24f, 24f, dashPaint)

        var y = 135f
        val centerX = width / 2f
        val textStartX = cardLeft + pad

        canvas.drawText("آشپزخانهٔ شایعات  •  منوی امشب", centerX, y, subtitlePaint)
        y += 66f
        canvas.drawText("دورِ ${FaUtils.toFaNumber(round.index)}", centerX, y, titlePaint)
        y += 40f

        // Divider line
        canvas.drawLine(textStartX, y, cardRight - pad, y, borderPaint)
        y += 38f

        canvas.save()
        canvas.translate(textStartX, y)
        dishLayout.draw(canvas)
        canvas.restore()
        y += dishLayout.height + 16f

        canvas.save()
        canvas.translate(textStartX, y)
        priceLayout.draw(canvas)
        canvas.restore()
        y += priceLayout.height + 36f

        canvas.drawLine(textStartX, y, cardRight - pad, y, dashPaint)
        y += 42f

        val secPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFF9E6208.toInt()
            textSize = 28f
            this.typeface = boldTypeface
            textAlign = Paint.Align.RIGHT
        }
        canvas.drawText("شایعهٔ پایه:", cardRight - pad, y, secPaint)
        y += 22f

        canvas.save()
        canvas.translate(textStartX, y)
        rumorLayout.draw(canvas)
        canvas.restore()
        y += rumorLayout.height + 46f

        canvas.drawText("جمله‌های اضافه‌شده:", cardRight - pad, y, secPaint)
        y += 26f

        ingredientLayouts.forEach { layout ->
            canvas.save()
            canvas.translate(textStartX, y)
            layout.draw(canvas)
            canvas.restore()
            y += layout.height + 20f
        }

        y += 28f
        canvas.drawLine(textStartX, y, cardRight - pad, y, borderPaint)
        y += 36f

        canvas.save()
        canvas.translate(textStartX, y)
        chefsLayout.draw(canvas)
        canvas.restore()
        y += chefsLayout.height + 28f

        canvas.save()
        canvas.translate(textStartX, y)
        footerLayout.draw(canvas)
        canvas.restore()

        return bitmap
    }

    fun saveAndShareMenuPng(context: Context, state: GameState, round: Round): Result<Uri> {
        return runCatching {
            val bitmap = renderMenuBitmap(context, state, round)
            val fileName = "rumour_kitchen_round_${round.index}_${System.currentTimeMillis()}.png"

            // Save to gallery zero-permission via MediaStore on API 29+
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val values = ContentValues().apply {
                    put(MediaStore.Images.Media.DISPLAY_NAME, fileName)
                    put(MediaStore.Images.Media.MIME_TYPE, "image/png")
                    put(MediaStore.Images.Media.RELATIVE_PATH, "${Environment.DIRECTORY_PICTURES}/RumourKitchen")
                    put(MediaStore.Images.Media.IS_PENDING, 1)
                }
                val resolver = context.contentResolver
                val uri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
                if (uri != null) {
                    resolver.openOutputStream(uri)?.use { out ->
                        bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
                    }
                    values.clear()
                    values.put(MediaStore.Images.Media.IS_PENDING, 0)
                    resolver.update(uri, values, null, null)
                }
            }

            // Also write to cache for FileProvider Share Sheet
            val cacheDir = File(context.cacheDir, "menus").apply { mkdirs() }
            val file = File(cacheDir, fileName)
            FileOutputStream(file).use { out ->
                bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
            }
            bitmap.recycle()

            val shareUri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                file,
            )
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "image/png"
                putExtra(Intent.EXTRA_STREAM, shareUri)
                putExtra(Intent.EXTRA_TEXT, buildShareText(state, round))
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            val chooser = Intent.createChooser(intent, context.getString(R.string.share_menu_title))
                .apply { addFlags(Intent.FLAG_ACTIVITY_NEW_TASK) }
            context.startActivity(chooser)
            shareUri
        }
    }
}
