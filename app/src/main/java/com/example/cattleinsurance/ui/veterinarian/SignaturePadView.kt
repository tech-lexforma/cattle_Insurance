package com.example.cattleinsurance.ui.veterinarian

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.util.AttributeSet
import android.view.MotionEvent
import android.view.View

/** Lightweight, local signature surface. The caller writes the resulting PNG as case evidence. */
class SignaturePadView @JvmOverloads constructor(context: Context, attrs: AttributeSet? = null) : View(context, attrs) {
    private val path = Path()
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.rgb(0, 42, 84); style = Paint.Style.STROKE; strokeWidth = 5f; strokeCap = Paint.Cap.ROUND; strokeJoin = Paint.Join.ROUND }
    private var signed = false
    override fun onDraw(canvas: Canvas) { super.onDraw(canvas); canvas.drawColor(Color.WHITE); canvas.drawPath(path, paint) }
    override fun onTouchEvent(event: MotionEvent): Boolean {
        when (event.actionMasked) { MotionEvent.ACTION_DOWN -> { path.moveTo(event.x, event.y); signed = true }; MotionEvent.ACTION_MOVE -> path.lineTo(event.x, event.y); MotionEvent.ACTION_UP -> path.lineTo(event.x, event.y) }
        invalidate(); return true
    }
    fun clear() { path.reset(); signed = false; invalidate() }
    fun hasSignature() = signed
    fun bitmap(): Bitmap = Bitmap.createBitmap(width.coerceAtLeast(1), height.coerceAtLeast(1), Bitmap.Config.ARGB_8888).also { Canvas(it).also { c -> draw(c) } }
}
