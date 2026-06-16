package com.moneytracker.app.ui.component

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.unit.dp
import com.moneytracker.app.data.dao.DailySum
import com.moneytracker.app.util.DateUtils

// ===== 可爱小蜥蜴柱状图 =====
// 圆角柱子、柔和配色、动画渐入
@Composable
fun BarChart(
    data: List<DailySum>,
    barColor: Color,
    modifier: Modifier = Modifier
) {
    var animationProgress by remember { mutableStateOf(0f) }
    val animatedProgress by animateFloatAsState(
        targetValue = animationProgress,
        animationSpec = tween(durationMillis = 800),
        label = "bar_animation"
    )

    LaunchedEffect(data) {
        animationProgress = 0f
        animationProgress = 1f
    }

    if (data.isEmpty()) {
        Box(modifier = modifier) {
            Text("\u6682\u65e0\u6570\u636e", style = MaterialTheme.typography.bodyMedium)
        }
        return
    }

    val maxValue = data.maxOf { it.total }.coerceAtLeast(1.0)
    val barWidth = 32.dp
    val barSpacing = 12.dp
    val totalWidth = (barWidth + barSpacing) * data.size
    val chartHeight = 200.dp

    Column(
        modifier = modifier
            .horizontalScroll(rememberScrollState())
    ) {
        Canvas(
            modifier = Modifier
                .width(totalWidth)
                .height(chartHeight)
                .padding(start = 8.dp, end = 8.dp)
        ) {
            val canvasHeight = size.height
            val bottomPadding = 40f
            val chartAreaHeight = canvasHeight - bottomPadding

            data.forEachIndexed { index, dailySum ->
                val barHeight = (dailySum.total / maxValue * chartAreaHeight * animatedProgress).toFloat()
                val x = index * (barWidth.toPx() + barSpacing.toPx())
                val y = chartAreaHeight - barHeight

                // 圆角柱子
                drawRoundRect(
                    color = barColor,
                    topLeft = Offset(x, y),
                    size = Size(barWidth.toPx(), barHeight.coerceAtLeast(0f)),
                    cornerRadius = CornerRadius(8.dp.toPx(), 8.dp.toPx())
                )

                // 日期标签
                drawContext.canvas.nativeCanvas.apply {
                    val dateStr = DateUtils.formatDisplayDate(dailySum.dayMillis)
                    val paint = android.graphics.Paint().apply {
                        textAlign = android.graphics.Paint.Align.CENTER
                        textSize = 24f
                        color = android.graphics.Color.parseColor("#888888")
                    }
                    drawText(
                        dateStr,
                        x + barWidth.toPx() / 2,
                        canvasHeight - 4f,
                        paint
                    )
                }
            }
        }
    }
}
