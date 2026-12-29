package com.garminwidget.widget

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.GlanceTheme
import androidx.glance.Image
import androidx.glance.ImageProvider
import androidx.glance.LocalSize
import androidx.glance.action.ActionParameters
import androidx.glance.action.actionStartActivity
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.SizeMode
import androidx.glance.appwidget.action.ActionCallback
import androidx.glance.appwidget.action.actionRunCallback
import androidx.glance.appwidget.provideContent
import androidx.glance.appwidget.updateAll
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Column
import androidx.glance.layout.ColumnScope
import androidx.glance.layout.ContentScale
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxHeight
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.layout.width
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import com.garminwidget.R
import com.garminwidget.data.GarminRepository
import com.garminwidget.data.model.DashboardSnapshot
import com.garminwidget.ui.MainActivity
import java.text.NumberFormat
import java.util.Locale

class GarminDashboardWidget : GlanceAppWidget() {

    companion object {
        private val COVER_COMPACT = DpSize(240.dp, 200.dp)
        private val COVER_MEDIUM = DpSize(240.dp, 260.dp)
        private val UNFOLDED_WIDE = DpSize(480.dp, 190.dp)
        private val UNFOLDED_LARGE = DpSize(520.dp, 260.dp)

        private val TextPrimary = Color(0xFFFFFFFF)
        private val TextMuted = Color(0xCCFFFFFF)
        private val AccentBlue = Color(0xFF38BDF8)
        private val AccentGreen = Color(0xFF10B981)
        private val AccentRose = Color(0xFFFB7185)
        private val AccentAmber = Color(0xFFFBBF24)
    }

    override val sizeMode: SizeMode = SizeMode.Responsive(
        setOf(COVER_COMPACT, COVER_MEDIUM, UNFOLDED_WIDE, UNFOLDED_LARGE),
    )

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val repo = GarminRepository(context)
        val settings = repo.getSettings()
        val cachedSnapshot = repo.getCachedSnapshot()
        val needsSetup = settings.apiKey.isBlank() && cachedSnapshot == null

        provideContent {
            GlanceTheme {
                if (needsSetup) {
                    SetupWidget()
                } else {
                    val snapshot = cachedSnapshot ?: DashboardSnapshot(stepGoal = settings.stepGoal)
                    val size = LocalSize.current
                    if (size.width >= 440.dp) {
                        GlassGridDashboard(snapshot, columns = 3)
                    } else {
                        GlassGridDashboard(snapshot, columns = 2)
                    }
                }
            }
        }
    }

    @Composable
    private fun SetupWidget() {
        Column(
            modifier = GlanceModifier
                .fillMaxSize()
                .background(ImageProvider(R.drawable.glass_outer))
                .padding(16.dp)
                .clickable(actionStartActivity<MainActivity>()),
            verticalAlignment = Alignment.CenterVertically,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = "GARMIN CONNECT",
                style = TextStyle(color = ColorProvider(AccentBlue), fontSize = 11.sp, fontWeight = FontWeight.Bold),
            )
            Spacer(GlanceModifier.height(6.dp))
            Text(
                text = "Tap to add your Garmin Personal API Key",
                style = TextStyle(color = ColorProvider(TextPrimary), fontSize = 14.sp, fontWeight = FontWeight.Bold),
            )
        }
    }

    @Composable
    private fun GlassGridDashboard(s: DashboardSnapshot, columns: Int) {
        val fmt = NumberFormat.getIntegerInstance(Locale.getDefault())
        val gap = 6.dp

        Column(
            modifier = GlanceModifier
                .fillMaxSize()
                .background(ImageProvider(R.drawable.glass_outer))
                .padding(10.dp),
        ) {
            Row(
                modifier = GlanceModifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = if (s.isDemoData) "● GARMIN DEMO" else "● GARMIN CONNECT",
                    style = TextStyle(color = ColorProvider(AccentGreen), fontSize = 10.sp, fontWeight = FontWeight.Bold),
                    maxLines = 1,
                    modifier = GlanceModifier.defaultWeight(),
                )
                Text(
                    text = "${formatUpdatedAge(s.lastUpdatedEpochMs)} ↻",
                    style = TextStyle(color = ColorProvider(TextMuted), fontSize = 10.sp),
                    maxLines = 1,
                    modifier = GlanceModifier.clickable(actionRunCallback<RefreshWidgetAction>()),
                )
            }

            Spacer(GlanceModifier.height(gap))

            if (columns == 3) {
                Row(modifier = GlanceModifier.fillMaxWidth().defaultWeight()) {
                    BodyBatteryCard(s, GlanceModifier.defaultWeight().fillMaxHeight())
                    Spacer(GlanceModifier.width(gap))
                    StepsCard(s, fmt, GlanceModifier.defaultWeight().fillMaxHeight())
                    Spacer(GlanceModifier.width(gap))
                    SleepCard(s, GlanceModifier.defaultWeight().fillMaxHeight())
                }
                Spacer(GlanceModifier.height(gap))
                Row(modifier = GlanceModifier.fillMaxWidth().defaultWeight()) {
                    HeartRateCard(s, GlanceModifier.defaultWeight().fillMaxHeight())
                    Spacer(GlanceModifier.width(gap))
                    StressCard(s, GlanceModifier.defaultWeight().fillMaxHeight())
                    Spacer(GlanceModifier.width(gap))
                    CaloriesCard(s, fmt, GlanceModifier.defaultWeight().fillMaxHeight())
                }
            } else {
                Row(modifier = GlanceModifier.fillMaxWidth().defaultWeight()) {
                    BodyBatteryCard(s, GlanceModifier.defaultWeight().fillMaxHeight())
                    Spacer(GlanceModifier.width(gap))
                    StepsCard(s, fmt, GlanceModifier.defaultWeight().fillMaxHeight())
                }
                Spacer(GlanceModifier.height(gap))
                Row(modifier = GlanceModifier.fillMaxWidth().defaultWeight()) {
                    SleepCard(s, GlanceModifier.defaultWeight().fillMaxHeight())
                    Spacer(GlanceModifier.width(gap))
                    HeartRateCard(s, GlanceModifier.defaultWeight().fillMaxHeight())
                }
                Spacer(GlanceModifier.height(gap))
                Row(modifier = GlanceModifier.fillMaxWidth().defaultWeight()) {
                    StressCard(s, GlanceModifier.defaultWeight().fillMaxHeight())
                    Spacer(GlanceModifier.width(gap))
                    CaloriesCard(s, fmt, GlanceModifier.defaultWeight().fillMaxHeight())
                }
            }
        }
    }

    @Composable
    private fun GlassCard(
        modifier: GlanceModifier,
        content: @Composable ColumnScope.() -> Unit,
    ) {
        Column(
            modifier = modifier
                .background(ImageProvider(R.drawable.glass_tile))
                .padding(horizontal = 9.dp, vertical = 7.dp)
                .clickable(actionStartActivity<MainActivity>()),
            verticalAlignment = Alignment.CenterVertically,
            content = content,
        )
    }

    @Composable
    private fun BodyBatteryCard(s: DashboardSnapshot, modifier: GlanceModifier) {
        val bb = (s.bodyBatteryCurrent ?: 0)
        val pct = (bb / 100f).coerceIn(0f, 1f)
        val barColor = if (bb >= 70) 0xFF38BDF8.toInt() else if (bb >= 40) 0xFFFBBF24.toInt() else 0xFFFB7185.toInt()
        GlassCard(modifier) {
            Row(modifier = GlanceModifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text("BODY BATTERY", style = labelStyle(), maxLines = 1, modifier = GlanceModifier.defaultWeight())
                Text("+${s.bodyBatteryCharged ?: 0}/-${s.bodyBatteryDrained ?: 0}", style = subStyle(), maxLines = 1)
            }
            Spacer(GlanceModifier.height(2.dp))
            Row(verticalAlignment = Alignment.Bottom) {
                Text(s.bodyBatteryCurrent?.toString() ?: "--", style = valueStyle(TextPrimary), maxLines = 1)
                Text(" /100", style = subStyle(), maxLines = 1)
            }
            Spacer(GlanceModifier.height(4.dp))
            Image(
                provider = ImageProvider(WidgetChartRenderer.renderProgressBar(pct, barColor)),
                contentDescription = "Body Battery",
                contentScale = ContentScale.FillBounds,
                modifier = GlanceModifier.fillMaxWidth().height(5.dp),
            )
            Spacer(GlanceModifier.height(3.dp))
            Text("Pk ${s.bodyBatteryPeak ?: "--"} · Lo ${s.bodyBatteryLow ?: "--"}", style = subStyle(), maxLines = 1)
        }
    }

    @Composable
    private fun StepsCard(s: DashboardSnapshot, fmt: NumberFormat, modifier: GlanceModifier) {
        val steps = s.steps ?: 0
        val goal = s.stepGoal.coerceAtLeast(1)
        val pct = (steps.toFloat() / goal).coerceIn(0f, 1f)
        val pctText = "${(pct * 100).toInt()}%"
        val miles = s.distanceMeters?.let { String.format(Locale.US, "%.1f mi", it / 1609.34) } ?: "--"
        GlassCard(modifier) {
            Row(modifier = GlanceModifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text("STEPS", style = labelStyle(), maxLines = 1, modifier = GlanceModifier.defaultWeight())
                Text(pctText, style = TextStyle(color = ColorProvider(AccentGreen), fontSize = 10.sp, fontWeight = FontWeight.Bold), maxLines = 1)
            }
            Spacer(GlanceModifier.height(2.dp))
            Text(s.steps?.let { fmt.format(it) } ?: "--", style = valueStyle(TextPrimary), maxLines = 1)
            Spacer(GlanceModifier.height(4.dp))
            Image(
                provider = ImageProvider(WidgetChartRenderer.renderProgressBar(pct, 0xFF10B981.toInt())),
                contentDescription = "Steps",
                contentScale = ContentScale.FillBounds,
                modifier = GlanceModifier.fillMaxWidth().height(5.dp),
            )
            Spacer(GlanceModifier.height(3.dp))
            Text("$miles · ${s.intensityMinutes ?: 0}m int", style = subStyle(), maxLines = 1)
        }
    }

    @Composable
    private fun SleepCard(s: DashboardSnapshot, modifier: GlanceModifier) {
        val score = s.sleepScore ?: 0
        val pct = (score / 100f).coerceIn(0f, 1f)
        val dur = s.sleepDurationSeconds?.let { "${it / 3600}h ${(it % 3600) / 60}m" } ?: "--"
        val deepH = String.format(Locale.US, "%.1f", s.deepSleepSeconds / 3600.0)
        val remH = String.format(Locale.US, "%.1f", s.remSleepSeconds / 3600.0)
        GlassCard(modifier) {
            Row(modifier = GlanceModifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text("SLEEP", style = labelStyle(), maxLines = 1, modifier = GlanceModifier.defaultWeight())
                Text(dur, style = subStyle(), maxLines = 1)
            }
            Spacer(GlanceModifier.height(2.dp))
            Row(verticalAlignment = Alignment.Bottom) {
                Text(s.sleepScore?.toString() ?: "--", style = valueStyle(TextPrimary), maxLines = 1)
                Text(" score", style = subStyle(), maxLines = 1)
            }
            Spacer(GlanceModifier.height(4.dp))
            Image(
                provider = ImageProvider(WidgetChartRenderer.renderProgressBar(pct, 0xFF818CF8.toInt())),
                contentDescription = "Sleep",
                contentScale = ContentScale.FillBounds,
                modifier = GlanceModifier.fillMaxWidth().height(5.dp),
            )
            Spacer(GlanceModifier.height(3.dp))
            Text("Deep ${deepH}h · REM ${remH}h", style = subStyle(), maxLines = 1)
        }
    }

    @Composable
    private fun HeartRateCard(s: DashboardSnapshot, modifier: GlanceModifier) {
        GlassCard(modifier) {
            Text("HEART RATE", style = labelStyle(), maxLines = 1)
            Spacer(GlanceModifier.height(2.dp))
            Row(verticalAlignment = Alignment.Bottom) {
                Text(s.restingHeartRate?.toString() ?: "--", style = valueStyle(AccentRose), maxLines = 1)
                Text(" bpm", style = subStyle(), maxLines = 1)
            }
            Spacer(GlanceModifier.height(4.dp))
            Text("Resting HR", style = subStyle(), maxLines = 1)
        }
    }

    @Composable
    private fun StressCard(s: DashboardSnapshot, modifier: GlanceModifier) {
        val avg = s.stressAvg ?: 0
        val pct = (avg / 100f).coerceIn(0f, 1f)
        val barColor = when {
            avg <= 25 -> 0xFF38BDF8.toInt()
            avg <= 50 -> 0xFF10B981.toInt()
            avg <= 75 -> 0xFFFBBF24.toInt()
            else -> 0xFFFB7185.toInt()
        }
        GlassCard(modifier) {
            Row(modifier = GlanceModifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text("STRESS", style = labelStyle(), maxLines = 1, modifier = GlanceModifier.defaultWeight())
                Text(s.stressLabel, style = TextStyle(color = ColorProvider(AccentAmber), fontSize = 10.sp, fontWeight = FontWeight.Bold), maxLines = 1)
            }
            Spacer(GlanceModifier.height(2.dp))
            Row(verticalAlignment = Alignment.Bottom) {
                Text(s.stressAvg?.toString() ?: "--", style = valueStyle(TextPrimary), maxLines = 1)
                Text(" /100", style = subStyle(), maxLines = 1)
            }
            Spacer(GlanceModifier.height(4.dp))
            Image(
                provider = ImageProvider(WidgetChartRenderer.renderProgressBar(pct, barColor)),
                contentDescription = "Stress",
                contentScale = ContentScale.FillBounds,
                modifier = GlanceModifier.fillMaxWidth().height(5.dp),
            )
            Spacer(GlanceModifier.height(3.dp))
            Text("Daily Avg", style = subStyle(), maxLines = 1)
        }
    }

    @Composable
    private fun CaloriesCard(s: DashboardSnapshot, fmt: NumberFormat, modifier: GlanceModifier) {
        val cal = s.activeCalories ?: 0
        val pct = (cal / 800f).coerceIn(0f, 1f)
        GlassCard(modifier) {
            Text("CALORIES", style = labelStyle(), maxLines = 1)
            Spacer(GlanceModifier.height(2.dp))
            Row(verticalAlignment = Alignment.Bottom) {
                Text(s.activeCalories?.let { fmt.format(it) } ?: "--", style = valueStyle(AccentAmber), maxLines = 1)
                Text(" kcal", style = subStyle(), maxLines = 1)
            }
            Spacer(GlanceModifier.height(4.dp))
            Image(
                provider = ImageProvider(WidgetChartRenderer.renderProgressBar(pct, 0xFFFBBF24.toInt())),
                contentDescription = "Calories",
                contentScale = ContentScale.FillBounds,
                modifier = GlanceModifier.fillMaxWidth().height(5.dp),
            )
            Spacer(GlanceModifier.height(3.dp))
            Text("Active today", style = subStyle(), maxLines = 1)
        }
    }

    private fun labelStyle() = TextStyle(
        color = ColorProvider(TextMuted),
        fontSize = 9.sp,
        fontWeight = FontWeight.Bold,
    )

    private fun subStyle() = TextStyle(
        color = ColorProvider(TextMuted),
        fontSize = 10.sp,
    )

    private fun valueStyle(color: Color) = TextStyle(
        color = ColorProvider(color),
        fontSize = 20.sp,
        fontWeight = FontWeight.Bold,
    )

    private fun formatUpdatedAge(epochMs: Long): String {
        if (epochMs <= 0L) return "Tap to sync"
        val mins = ((System.currentTimeMillis() - epochMs) / 60_000L).coerceAtLeast(0L)
        return when {
            mins < 1L -> "Just now"
            mins < 60L -> "${mins}m ago"
            else -> "${mins / 60L}h ago"
        }
    }
}

class RefreshWidgetAction : ActionCallback {
    override suspend fun onAction(
        context: Context,
        glanceId: GlanceId,
        parameters: ActionParameters,
    ) {
        GarminRepository(context).refreshDashboard()
        GarminDashboardWidget().updateAll(context)
    }
}
