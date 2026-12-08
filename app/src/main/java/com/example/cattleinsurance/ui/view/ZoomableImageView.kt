package com.example.cattleinsurance.ui.view

import android.content.Context
import android.graphics.Matrix
import android.graphics.PointF
import android.graphics.RectF
import android.util.AttributeSet
import android.view.GestureDetector
import android.view.MotionEvent
import android.view.ScaleGestureDetector
import androidx.appcompat.widget.AppCompatImageView

class ZoomableImageView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : AppCompatImageView(context, attrs, defStyleAttr) {

    private var imageMatrixState = Matrix()
    private var mode = NONE

    private var lastPoint = PointF()
    private var startPoint = PointF()
    private var minScale = 1f
    private var maxScale = 5f
    private var currentScale = 1f

    private var viewWidth = 0f
    private var viewHeight = 0f
    private var origWidth = 0f
    private var origHeight = 0f

    private var scaleDetector: ScaleGestureDetector
    private var gestureDetector: GestureDetector

    companion object {
        private const val NONE = 0
        private const val DRAG = 1
        private const val ZOOM = 2
    }

    init {
        scaleType = ScaleType.MATRIX
        scaleDetector = ScaleGestureDetector(context, ScaleListener())
        gestureDetector = GestureDetector(context, GestureListener())

        setOnTouchListener { v, event ->
            scaleDetector.onTouchEvent(event)
            gestureDetector.onTouchEvent(event)

            val currentPoint = PointF(event.x, event.y)

            when (event.action and MotionEvent.ACTION_MASK) {
                MotionEvent.ACTION_DOWN -> {
                    lastPoint.set(currentPoint)
                    startPoint.set(lastPoint)
                    mode = DRAG
                }
                MotionEvent.ACTION_MOVE -> {
                    if (mode == DRAG) {
                        val deltaX = currentPoint.x - lastPoint.x
                        val deltaY = currentPoint.y - lastPoint.y
                        val fixTransX = getFixDragTrans(deltaX, viewWidth, origWidth * currentScale)
                        val fixTransY = getFixDragTrans(deltaY, viewHeight, origHeight * currentScale)
                        imageMatrixState.postTranslate(fixTransX, fixTransY)
                        checkMatrixBounds()
                        lastPoint.set(currentPoint.x, currentPoint.y)

                        if (currentScale > minScale) {
                            parent?.requestDisallowInterceptTouchEvent(true)
                        }
                    }
                }
                MotionEvent.ACTION_UP, MotionEvent.ACTION_POINTER_UP -> {
                    mode = NONE
                    parent?.requestDisallowInterceptTouchEvent(false)
                }
            }

            imageMatrix = imageMatrixState
            invalidate()
            true
        }
    }

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        super.onMeasure(widthMeasureSpec, heightMeasureSpec)
        viewWidth = MeasureSpec.getSize(widthMeasureSpec).toFloat()
        viewHeight = MeasureSpec.getSize(heightMeasureSpec).toFloat()

        if (drawable != null && drawable.intrinsicWidth > 0 && drawable.intrinsicHeight > 0) {
            val drawableWidth = drawable.intrinsicWidth.toFloat()
            val drawableHeight = drawable.intrinsicHeight.toFloat()

            if (origWidth != drawableWidth || origHeight != drawableHeight) {
                origWidth = drawableWidth
                origHeight = drawableHeight

                fitImageToView()
            }
        }
    }

    private fun fitImageToView() {
        if (viewWidth == 0f || viewHeight == 0f || origWidth == 0f || origHeight == 0f) return

        val scaleX = viewWidth / origWidth
        val scaleY = viewHeight / origHeight
        val scale = minOf(scaleX, scaleY)

        imageMatrixState.reset()
        currentScale = 1f

        val redundantYSpace = viewHeight - (scale * origHeight)
        val redundantXSpace = viewWidth - (scale * origWidth)

        imageMatrixState.postScale(scale, scale)
        imageMatrixState.postTranslate(redundantXSpace / 2f, redundantYSpace / 2f)

        imageMatrix = imageMatrixState
    }

    private fun checkMatrixBounds() {
        val rect = RectF(0f, 0f, origWidth, origHeight)
        imageMatrixState.mapRect(rect)

        var transX = 0f
        var transY = 0f

        if (rect.width() < viewWidth) {
            transX = (viewWidth - rect.width()) / 2f - rect.left
        } else if (rect.left > 0) {
            transX = -rect.left
        } else if (rect.right < viewWidth) {
            transX = viewWidth - rect.right
        }

        if (rect.height() < viewHeight) {
            transY = (viewHeight - rect.height()) / 2f - rect.top
        } else if (rect.top > 0) {
            transY = -rect.top
        } else if (rect.bottom < viewHeight) {
            transY = viewHeight - rect.bottom
        }

        imageMatrixState.postTranslate(transX, transY)
    }

    private fun getFixDragTrans(delta: Float, viewSize: Float, contentSize: Float): Float {
        if (contentSize <= viewSize) {
            return 0f
        }
        return delta
    }

    private inner class ScaleListener : ScaleGestureDetector.SimpleOnScaleGestureListener() {
        override fun onScaleBegin(detector: ScaleGestureDetector): Boolean {
            mode = ZOOM
            return true
        }

        override fun onScale(detector: ScaleGestureDetector): Boolean {
            var mScaleFactor = detector.scaleFactor
            val prevScale = currentScale
            currentScale *= mScaleFactor

            if (currentScale > maxScale) {
                currentScale = maxScale
                mScaleFactor = maxScale / prevScale
            } else if (currentScale < minScale) {
                currentScale = minScale
                mScaleFactor = minScale / prevScale
            }

            if (origWidth * currentScale <= viewWidth || origHeight * currentScale <= viewHeight) {
                imageMatrixState.postScale(mScaleFactor, mScaleFactor, viewWidth / 2f, viewHeight / 2f)
            } else {
                imageMatrixState.postScale(mScaleFactor, mScaleFactor, detector.focusX, detector.focusY)
            }

            checkMatrixBounds()
            parent?.requestDisallowInterceptTouchEvent(currentScale > minScale)
            return true
        }
    }

    private inner class GestureListener : GestureDetector.SimpleOnGestureListener() {
        override fun onDoubleTap(e: MotionEvent): Boolean {
            if (currentScale > minScale) {
                fitImageToView()
            } else {
                val targetScale = 2.5f
                val scaleFactor = targetScale / currentScale
                currentScale = targetScale
                imageMatrixState.postScale(scaleFactor, scaleFactor, e.x, e.y)
                checkMatrixBounds()
            }
            imageMatrix = imageMatrixState
            invalidate()
            return true
        }
    }
}
