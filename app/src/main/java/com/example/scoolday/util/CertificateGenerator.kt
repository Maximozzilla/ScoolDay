package com.example.scoolday.util

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.DashPathEffect
import android.graphics.Paint
import android.graphics.Path
import android.graphics.Typeface
import com.example.scoolday.data.GraduationTier
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Draws a single-page graduation certificate as a Bitmap (a PNG covers "downloadable, has
 * the student's name" just as well as a PDF would and needs no extra library -- everything
 * here is plain android.graphics, already part of the platform). Called from
 * AchievementsScreen's "Download Certificate" button once a GraduationProgress is unlocked;
 * the caller is responsible for writing the returned bitmap out via a Storage Access
 * Framework document the student/parent chooses.
 *
 * Visual design mirrors a reference "torn notebook page" certificate mockup the student
 * provided (warm paper, ink/gold double frame, a scalloped torn edge along the left, a
 * wax-seal-style medal with a circular "SCOOLDAY" ribbon of text, and a hand-written-feel
 * italic serif headline) -- reproduced here with plain Canvas/Paint drawing since the app
 * has no WebView/HTML-rendering pipeline to reuse the original HTML/CSS directly.
 */
object CertificateGenerator {
    private const val WIDTH = 1760
    private const val HEIGHT = 1360

    // Same palette as the reference design.
    private val INK = Color.parseColor("#1F2E52")
    private val PAPER = Color.parseColor("#FBF6EC")
    private val PAPER_EDGE = Color.parseColor("#F3ECDC")
    private val GOLD = Color.parseColor("#C79A3E")
    private val GOLD_SOFT = Color.parseColor("#E4CE96")
    private val SAGE = Color.parseColor("#5C7A5E")
    private val BRICK = Color.parseColor("#A8452F")
    private val BRICK_DARK = Color.parseColor("#8C3A28")
    private val CITATION_COLOR = Color.parseColor("#3A3F57")
    private val PRESENTED_COLOR = Color.parseColor("#5C6B8A")
    private val MUTED = Color.parseColor("#8A8065")
    private val ID_COLOR = Color.parseColor("#9A8F6F")

    private fun paintFor(
        size: Float,
        color: Int,
        style: Int = Typeface.NORMAL,
        family: Typeface = Typeface.SERIF,
        align: Paint.Align = Paint.Align.CENTER,
        letterSpacingEm: Float = 0f
    ) = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        this.color = color
        textSize = size
        textAlign = align
        typeface = Typeface.create(family, style)
        letterSpacing = letterSpacingEm
    }

    /** Greedy word-wrap: splits [text] into lines that each fit within [maxWidth] under [paint]. */
    private fun wrapText(paint: Paint, text: String, maxWidth: Float): List<String> {
        val words = text.split(" ")
        val lines = mutableListOf<String>()
        var current = StringBuilder()
        for (word in words) {
            val candidate = if (current.isEmpty()) word else "$current $word"
            if (paint.measureText(candidate) > maxWidth && current.isNotEmpty()) {
                lines.add(current.toString())
                current = StringBuilder(word)
            } else {
                current = StringBuilder(candidate)
            }
        }
        if (current.isNotEmpty()) lines.add(current.toString())
        return lines
    }

    fun generate(studentName: String, tier: GraduationTier): Bitmap {
        val bitmap = Bitmap.createBitmap(WIDTH, HEIGHT, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val centerX = WIDTH / 2f

        canvas.drawColor(PAPER)

        // ---------- torn notebook edge along the left ----------
        val tornBandRight = 74f
        canvas.drawRect(0f, 0f, tornBandRight, HEIGHT.toFloat(), Paint().apply { color = PAPER_EDGE })
        val scallopPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = PAPER }
        var scallopY = 0f
        while (scallopY < HEIGHT) {
            canvas.drawCircle(tornBandRight - 2f, scallopY, 11f, scallopPaint)
            scallopY += 28f
        }
        val stitchPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = BRICK
            alpha = 140
            strokeWidth = 3f
        }
        var stitchY = 4f
        while (stitchY < HEIGHT) {
            canvas.drawLine(tornBandRight + 16f, stitchY, tornBandRight + 16f, stitchY + 9f, stitchPaint)
            stitchY += 18f
        }

        // ---------- double frame ----------
        val outerFrame = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = INK
            style = Paint.Style.STROKE
            strokeWidth = 3f
        }
        canvas.drawRect(104f, 52f, WIDTH - 52f, HEIGHT - 52f, outerFrame)
        val innerFrame = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = GOLD
            style = Paint.Style.STROKE
            strokeWidth = 1.6f
        }
        canvas.drawRect(116f, 64f, WIDTH - 64f, HEIGHT - 64f, innerFrame)

        val contentLeft = 154f
        val contentRight = WIDTH - 100f
        val contentWidth = contentRight - contentLeft

        // ---------- brand row ----------
        canvas.drawText(
            "sCoolDay",
            contentLeft,
            150f,
            paintFor(24f, SAGE, Typeface.BOLD, Typeface.MONOSPACE, Paint.Align.LEFT, 0.20f)
        )
        canvas.drawText(
            "every school day, remembered",
            contentRight,
            148f,
            paintFor(19f, MUTED, Typeface.NORMAL, Typeface.MONOSPACE, Paint.Align.RIGHT, 0.06f)
        )

        // ---------- headline block ----------
        canvas.drawText(
            "EST. IN EVERY BACKPACK",
            centerX,
            210f,
            paintFor(19f, BRICK, Typeface.NORMAL, Typeface.MONOSPACE, Paint.Align.CENTER, 0.30f)
        )
        canvas.drawText(
            "Certificate of Graduation",
            centerX,
            292f,
            paintFor(60f, INK, Typeface.BOLD_ITALIC)
        )
        val flourishHalfWidth = 170f
        val flourishY = 330f
        val flourishLinePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = GOLD; strokeWidth = 2f }
        canvas.drawLine(centerX - flourishHalfWidth, flourishY, centerX - 14f, flourishY, flourishLinePaint)
        canvas.drawLine(centerX + 14f, flourishY, centerX + flourishHalfWidth, flourishY, flourishLinePaint)
        canvas.drawCircle(centerX, flourishY, 4f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = GOLD })

        // ---------- body block ----------
        canvas.drawText(
            "This certifies that",
            centerX,
            430f,
            paintFor(26f, PRESENTED_COLOR, Typeface.ITALIC)
        )

        val displayName = studentName.ifBlank { "Explorer" }
        val namePaint = paintFor(66f, BRICK, Typeface.BOLD)
        val nameY = 545f
        canvas.drawText(displayName, centerX, nameY, namePaint)
        val nameWidth = namePaint.measureText(displayName)
        val nameUnderline = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = GOLD; strokeWidth = 3f }
        canvas.drawLine(centerX - nameWidth / 2f - 30f, nameY + 22f, centerX + nameWidth / 2f + 30f, nameY + 22f, nameUnderline)

        val citation = "has completed ${tier.label} at sCoolDay, and moves on with a backpack full of " +
            "good habits, brave questions, and days well spent — every single one of them logged, " +
            "celebrated, and remembered on sCoolDay."
        val citationPaint = paintFor(27f, CITATION_COLOR)
        val citationLines = wrapText(citationPaint, citation, contentWidth * 0.66f)
        var citationY = nameY + 90f
        for (line in citationLines) {
            canvas.drawText(line, centerX, citationY, citationPaint)
            citationY += 42f
        }

        // ---------- footer: seal + date ----------
        val footerY = HEIGHT - 210f
        drawSeal(canvas, centerX, footerY)

        val signRight = contentRight
        val signValuePaint = paintFor(24f, INK, Typeface.ITALIC, Typeface.SERIF, Paint.Align.RIGHT)
        val dateStr = SimpleDateFormat("MMMM d, yyyy", Locale.getDefault()).format(Date())
        canvas.drawText(dateStr, signRight, HEIGHT - 268f, signValuePaint)
        canvas.drawLine(signRight - 220f, HEIGHT - 248f, signRight, HEIGHT - 248f, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = INK
            strokeWidth = 1.6f
        })
        canvas.drawText(
            "DATE",
            signRight,
            HEIGHT - 222f,
            paintFor(15f, MUTED, Typeface.NORMAL, Typeface.MONOSPACE, Paint.Align.RIGHT, 0.14f)
        )

        // ---------- certificate id, bottom-left ----------
        val certNumber = (((studentName.trim().lowercase() + tier.name).hashCode()) and 0x7FFFFFFF) % 9000 + 1000
        val year = SimpleDateFormat("yyyy", Locale.getDefault()).format(Date())
        canvas.drawText(
            "No. SD-$year-$certNumber",
            contentLeft,
            HEIGHT - 60f,
            paintFor(18f, ID_COLOR, Typeface.NORMAL, Typeface.MONOSPACE, Paint.Align.LEFT, 0.05f)
        )

        return bitmap
    }

    /** The circular medal/seal, with "SCOOLDAY · CLASS OF <year> ·" running around the ring. */
    private fun drawSeal(canvas: Canvas, cx: Float, cy: Float) {
        val outerR = 84f
        val innerR = outerR - 27f

        // Ribbon tails first, so the medal circle overlaps and "tucks in" their top ends.
        val ribbonPaintLeft = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = BRICK }
        val ribbonPaintRight = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = BRICK_DARK }
        val ribbonTop = cy + outerR - 8f
        val leftTail = Path().apply {
            moveTo(cx - 26f, ribbonTop)
            lineTo(cx - 4f, ribbonTop + 14f)
            lineTo(cx - 14f, ribbonTop + 66f)
            lineTo(cx - 30f, ribbonTop + 28f)
            close()
        }
        val rightTail = Path().apply {
            moveTo(cx + 26f, ribbonTop)
            lineTo(cx + 4f, ribbonTop + 14f)
            lineTo(cx + 18f, ribbonTop + 66f)
            lineTo(cx + 34f, ribbonTop + 28f)
            close()
        }
        canvas.drawPath(leftTail, ribbonPaintLeft)
        canvas.drawPath(rightTail, ribbonPaintRight)

        canvas.drawCircle(cx, cy, outerR, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = BRICK })
        canvas.drawCircle(cx, cy, outerR, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = GOLD
            style = Paint.Style.STROKE
            strokeWidth = 2.5f
        })
        canvas.drawCircle(cx, cy, outerR - 11f, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = GOLD_SOFT
            style = Paint.Style.STROKE
            strokeWidth = 1.4f
            pathEffect = DashPathEffect(floatArrayOf(3f, 6f), 0f)
        })
        canvas.drawCircle(cx, cy, innerR, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = PAPER })

        val year = SimpleDateFormat("yyyy", Locale.getDefault()).format(Date())
        val ringPath = Path().apply { addCircle(cx, cy, outerR - 5f, Path.Direction.CW) }
        val ringTextPaint = paintFor(11.5f, BRICK, Typeface.NORMAL, Typeface.MONOSPACE, Paint.Align.LEFT, 0.10f)
        canvas.drawTextOnPath("SCOOLDAY  ·  CLASS OF $year  ·", ringPath, 6f, 4f, ringTextPaint)

        // A simple 5-point star at the medal's center.
        val starPath = Path()
        val starR = 22f
        val starInnerR = starR * 0.42f
        for (i in 0 until 10) {
            val angle = Math.toRadians((-90 + i * 36).toDouble())
            val r = if (i % 2 == 0) starR else starInnerR
            val x = cx + (r * Math.cos(angle)).toFloat()
            val y = cy + (r * Math.sin(angle)).toFloat()
            if (i == 0) starPath.moveTo(x, y) else starPath.lineTo(x, y)
        }
        starPath.close()
        canvas.drawPath(starPath, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = GOLD })
    }
}
