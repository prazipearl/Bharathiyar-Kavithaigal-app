package com.bulkpe.bharathi.services.sharing

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Typeface
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import androidx.core.content.FileProvider
import java.io.File
import java.io.FileOutputStream

object ImageShareManager {

    private const val IMAGE_WIDTH = 800
    private const val PADDING = 48
    private const val CONTENT_WIDTH = IMAGE_WIDTH - PADDING * 2

    fun shareAsImage(context: Context, tamilTitle: String, tamilPoem: String, category: String) {
        val bitmap = generatePoemBitmap(tamilTitle, tamilPoem, category)
        val file = saveBitmap(context, bitmap)
        shareBitmap(context, file)
        bitmap.recycle()
    }

    private fun generatePoemBitmap(tamilTitle: String, tamilPoem: String, category: String): Bitmap {
        val titlePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFF713D32.toInt()
            textSize = 48f
            typeface = Typeface.DEFAULT_BOLD
        }

        val poemPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFF263B32.toInt()
            textSize = 36f
            typeface = Typeface.DEFAULT
        }

        val attributionPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFFB58A43.toInt()
            textSize = 32f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.ITALIC)
        }

        val brandPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFF713D32.toInt()
            textSize = 24f
            typeface = Typeface.DEFAULT
        }

        val categoryPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFFB58A43.toInt()
            textSize = 28f
            typeface = Typeface.DEFAULT
        }

        val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFFB58A43.toInt()
            style = Paint.Style.STROKE
            strokeWidth = 3f
        }

        val titleLayout = StaticLayout.Builder
            .obtain(tamilTitle, 0, tamilTitle.length, titlePaint, CONTENT_WIDTH)
            .setAlignment(Layout.Alignment.ALIGN_CENTER)
            .setLineSpacing(8f, 1f)
            .build()

        val poemLayout = StaticLayout.Builder
            .obtain(tamilPoem, 0, tamilPoem.length, poemPaint, CONTENT_WIDTH)
            .setAlignment(Layout.Alignment.ALIGN_NORMAL)
            .setLineSpacing(12f, 1.2f)
            .build()

        val attribution = "— மகாகவி சுப்பிரமணிய பாரதியார்"
        val attributionLayout = StaticLayout.Builder
            .obtain(attribution, 0, attribution.length, attributionPaint, CONTENT_WIDTH)
            .setAlignment(Layout.Alignment.ALIGN_OPPOSITE)
            .build()

        val brandText = "📜 பாரதியார் கவிதைகள் — தினம் ஒரு கவிதை"
        val brandLayout = StaticLayout.Builder
            .obtain(brandText, 0, brandText.length, brandPaint, CONTENT_WIDTH)
            .setAlignment(Layout.Alignment.ALIGN_CENTER)
            .build()

        val categoryLayout = StaticLayout.Builder
            .obtain(category, 0, category.length, categoryPaint, CONTENT_WIDTH)
            .setAlignment(Layout.Alignment.ALIGN_CENTER)
            .build()

        val totalHeight = PADDING +
            categoryLayout.height + 16 +
            titleLayout.height + 24 +
            4 + 24 +
            poemLayout.height + 24 +
            4 + 16 +
            attributionLayout.height + 32 +
            brandLayout.height +
            PADDING

        val bitmap = Bitmap.createBitmap(IMAGE_WIDTH, totalHeight, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        canvas.drawColor(0xFFF3E9D5.toInt())

        canvas.drawRect(
            16f, 16f,
            (IMAGE_WIDTH - 16).toFloat(), (totalHeight - 16).toFloat(),
            borderPaint
        )
        canvas.drawRect(
            22f, 22f,
            (IMAGE_WIDTH - 22).toFloat(), (totalHeight - 22).toFloat(),
            borderPaint
        )

        var yOffset = PADDING.toFloat()

        canvas.save()
        canvas.translate(PADDING.toFloat(), yOffset)
        categoryLayout.draw(canvas)
        canvas.restore()
        yOffset += categoryLayout.height + 16

        canvas.save()
        canvas.translate(PADDING.toFloat(), yOffset)
        titleLayout.draw(canvas)
        canvas.restore()
        yOffset += titleLayout.height + 24

        val linePaint = Paint().apply {
            color = 0xFFB58A43.toInt()
            strokeWidth = 2f
        }
        canvas.drawLine(
            PADDING + 80f, yOffset,
            (IMAGE_WIDTH - PADDING - 80).toFloat(), yOffset,
            linePaint
        )
        yOffset += 24f

        canvas.save()
        canvas.translate(PADDING.toFloat(), yOffset)
        poemLayout.draw(canvas)
        canvas.restore()
        yOffset += poemLayout.height + 24

        canvas.drawLine(
            PADDING + 80f, yOffset,
            (IMAGE_WIDTH - PADDING - 80).toFloat(), yOffset,
            linePaint
        )
        yOffset += 16f

        canvas.save()
        canvas.translate(PADDING.toFloat(), yOffset)
        attributionLayout.draw(canvas)
        canvas.restore()
        yOffset += attributionLayout.height + 32

        canvas.save()
        canvas.translate(PADDING.toFloat(), yOffset)
        brandLayout.draw(canvas)
        canvas.restore()

        return bitmap
    }

    private fun saveBitmap(context: Context, bitmap: Bitmap): File {
        val dir = File(context.cacheDir, "shared_images")
        dir.mkdirs()
        val file = File(dir, "bharathi_poem.png")
        FileOutputStream(file).use { out ->
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
        }
        return file
    }

    private fun shareBitmap(context: Context, file: File) {
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )

        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "image/png"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_TEXT, "📜 பாரதியார் கவிதைகள் — Bharathiyar Kavithaigal App")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }

        val chooser = Intent.createChooser(intent, "கவிதைப் படத்தைப் பகிரவும் — Share Poem Image")
        context.startActivity(chooser)
    }
}
