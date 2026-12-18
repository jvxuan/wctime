package com.yizhizuo.weather

import android.view.MotionEvent
import android.view.View

/**
 * 底部抽屉下拉关闭手势：拖动拉柄（[handle]）时内容区 [content] 跟随平移；
 * 松手位移超过阈值则关闭，否则回弹归位。
 */
object SheetDrag {

    fun attach(handle: View, content: View, onDismiss: () -> Unit) {
        val density = handle.resources.displayMetrics.density
        val threshold = 110f * density
        var startY = 0f
        var offset = 0f

        handle.setOnTouchListener { _, e ->
            when (e.action) {
                MotionEvent.ACTION_DOWN -> {
                    startY = e.rawY
                    offset = 0f
                    content.parent?.requestDisallowInterceptTouchEvent(true)
                    true
                }
                MotionEvent.ACTION_MOVE -> {
                    val d = e.rawY - startY
                    if (d > 0f) {
                        offset = d
                        content.translationY = d
                    }
                    true
                }
                MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                    content.parent?.requestDisallowInterceptTouchEvent(false)
                    if (offset > threshold) onDismiss()
                    else content.animate().translationY(0f).setDuration(180).start()
                    true
                }
                else -> false
            }
        }
    }
}
