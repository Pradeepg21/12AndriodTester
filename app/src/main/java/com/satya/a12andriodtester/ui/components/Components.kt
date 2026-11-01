package com.satya.a12andriodtester.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CurrencyRupee
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.satya.a12andriodtester.data.RequestStatus
import com.satya.a12andriodtester.ui.theme.BrandGradient
import com.satya.a12andriodtester.ui.theme.Emerald
import com.satya.a12andriodtester.ui.theme.Rose
import com.satya.a12andriodtester.ui.theme.statusColor
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val dateFmt = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault())
fun Date?.pretty(): String = this?.let { dateFmt.format(it) } ?: "—"

/** Gradient top bar used across screens. */
@Composable
fun GradientHeader(
    title: String,
    subtitle: String? = null,
    brush: Brush = BrandGradient,
    onBack: (() -> Unit)? = null,
    actions: @Composable RowScope.() -> Unit = {},
    content: @Composable ColumnScope.() -> Unit = {},
) {
    Column(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp))
            .background(brush)
            .statusBarsPadding()
            .padding(horizontal = 8.dp, vertical = 8.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (onBack != null) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back", tint = Color.White)
                }
            } else {
                Spacer(Modifier.width(12.dp))
            }
            Column(Modifier.weight(1f).padding(vertical = 8.dp)) {
                Text(title, style = MaterialTheme.typography.titleLarge, color = Color.White, maxLines = 1)
                if (subtitle != null) {
                    Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = Color.White.copy(alpha = 0.85f), maxLines = 2)
                }
            }
            actions()
        }
        Column(Modifier.padding(horizontal = 12.dp)) { content() }
    }
}

@Composable
fun StatusChip(status: RequestStatus, modifier: Modifier = Modifier) {
    val c = statusColor(status)
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(50),
        color = c.copy(alpha = 0.15f),
        contentColor = c,
    ) {
        Text(
            status.label,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold,
        )
    }
}

/** Compact progress for cards. */
@Composable
fun StepProgress(step: Int, color: Color, modifier: Modifier = Modifier) {
    val total = RequestStatus.mainFlow.size
    LinearProgressIndicator(
        progress = { step / total.toFloat() },
        modifier = modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(50)),
        color = color,
        trackColor = color.copy(alpha = 0.15f),
        strokeCap = StrokeCap.Round,
        drawStopIndicator = {},
    )
}

private enum class StepState { DONE, ACTIVE, PENDING, SKIPPED }

/** Bar position for cards: closed requests (completed or stopped) show a full bar. */
fun progressStep(step: Int, status: RequestStatus) =
    if (status.isStopped) RequestStatus.mainFlow.size else step

/**
 * Vertical workflow stepper — SPEC.md §4.
 * Stopped requests (cancelled / refunded / rejected) cross out the steps never reached in red
 * and show the outcome as a final row; paused requests tag the active step with the side state.
 */
@Composable
fun WorkflowStepper(currentStep: Int, currentStatus: RequestStatus, modifier: Modifier = Modifier) {
    val stopped = currentStatus.isStopped
    val paused = !currentStatus.isMainFlow && !stopped
    Column(modifier) {
        RequestStatus.mainFlow.forEachIndexed { index, s ->
            val state = when {
                stopped -> if (s.step <= currentStep) StepState.DONE else StepState.SKIPPED
                currentStatus == RequestStatus.COMPLETED || s.step < currentStep -> StepState.DONE
                s.step == currentStep -> StepState.ACTIVE
                else -> StepState.PENDING
            }
            val color = when (state) {
                StepState.DONE -> Emerald
                StepState.ACTIVE -> if (paused) statusColor(currentStatus) else statusColor(s)
                StepState.PENDING -> MaterialTheme.colorScheme.outlineVariant
                StepState.SKIPPED -> Rose
            }
            val nextSkipped = stopped && s.step + 1 > currentStep
            StepRow(
                showConnector = index < RequestStatus.mainFlow.lastIndex || stopped,
                connectorColor = when {
                    nextSkipped -> Rose.copy(alpha = 0.35f)
                    state == StepState.DONE -> Emerald
                    else -> MaterialTheme.colorScheme.outlineVariant
                },
                bullet = {
                    Box(
                        Modifier
                            .size(28.dp)
                            .clip(CircleShape)
                            .background(
                                when (state) {
                                    StepState.DONE, StepState.ACTIVE -> color
                                    StepState.SKIPPED -> Rose.copy(alpha = 0.08f)
                                    StepState.PENDING -> Color.Transparent
                                }
                            )
                            .border(if (state == StepState.SKIPPED) 1.5.dp else 2.dp, color, CircleShape),
                        contentAlignment = Alignment.Center,
                    ) {
                        when (state) {
                            StepState.DONE -> Icon(Icons.Default.Check, null, tint = Color.White, modifier = Modifier.size(16.dp))
                            StepState.SKIPPED -> Icon(Icons.Default.Close, null, tint = Rose, modifier = Modifier.size(15.dp))
                            else -> Text(
                                "${s.step}",
                                style = MaterialTheme.typography.labelMedium,
                                color = if (state == StepState.ACTIVE) Color.White else color,
                            )
                        }
                    }
                },
            ) {
                Text(
                    s.label,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = if (state == StepState.ACTIVE) FontWeight.Bold else FontWeight.Normal,
                    textDecoration = if (state == StepState.SKIPPED) TextDecoration.LineThrough else null,
                    color = when (state) {
                        StepState.DONE, StepState.ACTIVE -> MaterialTheme.colorScheme.onSurface
                        StepState.SKIPPED -> Rose.copy(alpha = 0.75f)
                        StepState.PENDING -> MaterialTheme.colorScheme.onSurfaceVariant
                    },
                )
                if (state == StepState.ACTIVE && paused) StatusChip(currentStatus, Modifier.padding(top = 4.dp))
            }
        }
        if (stopped) {
            val c = statusColor(currentStatus)
            StepRow(
                showConnector = false,
                connectorColor = Color.Transparent,
                bullet = {
                    Box(
                        Modifier.size(28.dp).clip(CircleShape).background(c),
                        contentAlignment = Alignment.Center,
                    ) { Icon(outcomeIcon(currentStatus), null, tint = Color.White, modifier = Modifier.size(16.dp)) }
                },
            ) {
                Text(currentStatus.label, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold, color = c)
            }
        }
    }
}

private fun outcomeIcon(status: RequestStatus): ImageVector = when (status) {
    RequestStatus.REFUNDED -> Icons.Default.CurrencyRupee
    RequestStatus.REJECTED -> Icons.Default.Block
    else -> Icons.Default.Close
}

@Composable
private fun StepRow(
    showConnector: Boolean,
    connectorColor: Color,
    bullet: @Composable () -> Unit,
    label: @Composable ColumnScope.() -> Unit,
) {
    Row(Modifier.height(IntrinsicSize.Min), verticalAlignment = Alignment.Top) {
        Column(Modifier.fillMaxHeight(), horizontalAlignment = Alignment.CenterHorizontally) {
            bullet()
            if (showConnector) Box(Modifier.width(2.dp).weight(1f).heightIn(min = 18.dp).background(connectorColor))
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.padding(top = 4.dp, bottom = if (showConnector) 8.dp else 0.dp), content = label)
    }
}

@Composable
fun SectionCard(
    modifier: Modifier = Modifier,
    title: String? = null,
    icon: ImageVector? = null,
    accent: Color = MaterialTheme.colorScheme.primary,
    content: @Composable ColumnScope.() -> Unit,
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
    ) {
        Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            if (title != null) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (icon != null) {
                        Box(
                            Modifier.size(34.dp).clip(RoundedCornerShape(10.dp)).background(accent.copy(alpha = 0.15f)),
                            contentAlignment = Alignment.Center,
                        ) { Icon(icon, null, tint = accent, modifier = Modifier.size(20.dp)) }
                        Spacer(Modifier.width(10.dp))
                    }
                    Text(title, style = MaterialTheme.typography.titleMedium)
                }
            }
            content()
        }
    }
}

@Composable
fun InfoRow(label: String, value: String) {
    if (value.isBlank()) return
    Column {
        Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = MaterialTheme.typography.bodyLarge)
    }
}

@Composable
fun ReplyBanner(hours: Long) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.secondaryContainer,
        contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.AccessTime, null)
            Spacer(Modifier.width(10.dp))
            Text("You will receive a reply within $hours hours.", style = MaterialTheme.typography.bodyMedium)
        }
    }
}

@Composable
fun Loading() {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
}

@Composable
fun EmptyState(icon: ImageVector, title: String, message: String) {
    Column(
        Modifier.fillMaxWidth().padding(40.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            Modifier.size(80.dp).clip(CircleShape).background(BrandGradient),
            contentAlignment = Alignment.Center,
        ) { Icon(icon, null, tint = Color.White, modifier = Modifier.size(40.dp)) }
        Spacer(Modifier.height(16.dp))
        Text(title, style = MaterialTheme.typography.titleMedium, textAlign = TextAlign.Center)
        Spacer(Modifier.height(6.dp))
        Text(
            message, style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center,
        )
    }
}

/** Dialog asking for a reason / reference text. */
@Composable
fun TextInputDialog(
    title: String,
    label: String,
    confirmText: String,
    message: String? = null,
    required: Boolean = true,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit,
) {
    var text by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                if (message != null) Text(message, style = MaterialTheme.typography.bodyMedium)
                OutlinedTextField(text, { text = it }, label = { Text(label) }, minLines = 2, modifier = Modifier.fillMaxWidth())
            }
        },
        confirmButton = {
            TextButton(onClick = { onConfirm(text) }, enabled = !required || text.isNotBlank()) { Text(confirmText) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
    )
}

@Composable
fun ConfirmDialog(title: String, message: String, confirmText: String, onDismiss: () -> Unit, onConfirm: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = { Text(message) },
        confirmButton = { TextButton(onClick = onConfirm) { Text(confirmText) } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
    )
}
