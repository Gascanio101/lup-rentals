package com.starter.template.feature.booking

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.starter.template.R
import com.starter.template.domain.booking.PickupSelection
import com.starter.template.domain.model.PickupPoint
import com.starter.template.styles.theme.AppTheme
import com.starter.template.ui.labelRes
import kotlin.math.roundToInt

private data class StorePin(
    val point: PickupPoint,
    val x: Float,
    val y: Float,
    val labelAbove: Boolean,
)

private val storePins = listOf(
    StorePin(PickupPoint.LA_SAVINA, x = 0.20f, y = 0.43f, labelAbove = false),
    StorePin(PickupPoint.ES_PUJOLS, x = 0.55f, y = 0.39f, labelAbove = true),
    StorePin(PickupPoint.MIGJORN, x = 0.40f, y = 0.66f, labelAbove = false),
    StorePin(PickupPoint.ES_CALO, x = 0.78f, y = 0.47f, labelAbove = false),
)

private val islandPoints = listOf(
    0.24f to 0.30f, 0.29f to 0.25f, 0.34f to 0.18f, 0.38f to 0.12f,
    0.41f to 0.13f, 0.41f to 0.22f, 0.43f to 0.29f, 0.50f to 0.32f,
    0.58f to 0.35f, 0.65f to 0.40f, 0.71f to 0.43f, 0.77f to 0.41f,
    0.84f to 0.36f, 0.92f to 0.36f, 0.96f to 0.42f, 0.95f to 0.51f,
    0.90f to 0.57f, 0.82f to 0.58f, 0.75f to 0.55f, 0.68f to 0.54f,
    0.61f to 0.57f, 0.53f to 0.64f, 0.43f to 0.70f, 0.33f to 0.75f,
    0.25f to 0.78f, 0.18f to 0.74f, 0.13f to 0.65f, 0.12f to 0.54f,
    0.15f to 0.44f, 0.19f to 0.36f,
)

private val PinDiameter = 12.dp
private val PinTouchSize = 36.dp
private val LabelGap = 5.dp
private val MapEdgeMargin = 4.dp

@Composable
fun PickupMapCard(
    selected: PickupPoint,
    onStore: (PickupPoint) -> Unit,
    onHotelDelivery: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val hotelSelected = PickupSelection.isHotelDelivery(selected)
    CompactCard(modifier = modifier) {
        Text(
            stringResource(R.string.booking_pickup_label),
            style = AppTheme.typography.caption,
            color = AppTheme.color.onSurfaceVariant,
        )
        FormenteraMap(
            selected = selected,
            onStore = onStore,
        )
        Text(
            pickupSummary(selected),
            style = AppTheme.typography.caption.copy(fontSize = 12.sp),
            color = AppTheme.color.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        HotelDeliveryButton(
            selected = hotelSelected,
            onClick = onHotelDelivery,
        )
    }
}

@Composable
private fun pickupSummary(selected: PickupPoint): String {
    if (PickupSelection.isHotelDelivery(selected)) {
        return stringResource(selected.labelRes())
    }
    val name = stringResource(selected.labelRes())
    val clue = stringResource(selected.clueRes())
    return stringResource(R.string.pickup_selected_summary, name, clue)
}

@Composable
fun PickupPoint.clueRes(): Int = when (this) {
    PickupPoint.LA_SAVINA -> R.string.pickup_la_savina_clue
    PickupPoint.ES_PUJOLS -> R.string.pickup_es_pujols_clue
    PickupPoint.MIGJORN -> R.string.pickup_migjorn_clue
    PickupPoint.ES_CALO -> R.string.pickup_es_calo_clue
    PickupPoint.HOTEL_DELIVERY -> R.string.pickup_hotel_subtitle
}

@Composable
private fun CompactCard(
    modifier: Modifier = Modifier,
    content: ColumnScopeContent,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = AppTheme.shape.card,
        color = AppTheme.color.surface,
        border = BorderStroke(1.dp, AppTheme.color.outline),
        tonalElevation = 0.dp,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            content()
        }
    }
}

private typealias ColumnScopeContent = @Composable () -> Unit

@Composable
private fun FormenteraMap(
    selected: PickupPoint,
    onStore: (PickupPoint) -> Unit,
) {
    val surfaceColor = AppTheme.color.surface
    val outlineColor = AppTheme.color.onSurfaceVariant

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(200.dp)
            .clip(AppTheme.shape.card)
            .background(AppTheme.color.surfaceVariant.copy(alpha = 0.55f)),
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            fun pt(index: Int): Offset {
                val (nx, ny) = islandPoints[index]
                return Offset(nx * w, ny * h)
            }

            fun midpoint(a: Int, b: Int): Offset {
                val pa = pt(a)
                val pb = pt(b)
                return Offset((pa.x + pb.x) / 2f, (pa.y + pb.y) / 2f)
            }

            val count = islandPoints.size
            val island = Path().apply {
                val start = midpoint(count - 1, 0)
                moveTo(start.x, start.y)
                for (i in 0 until count) {
                    val control = pt(i)
                    val end = midpoint(i, (i + 1) % count)
                    quadraticTo(control.x, control.y, end.x, end.y)
                }
                close()
            }
            drawPath(island, color = surfaceColor)
            drawPath(
                path = island,
                color = outlineColor.copy(alpha = 0.65f),
                style = Stroke(
                    width = 1.25.dp.toPx(),
                    join = StrokeJoin.Round,
                    cap = androidx.compose.ui.graphics.StrokeCap.Round,
                ),
            )
        }

        StorePinLayer(
            selected = selected,
            onStore = onStore,
        )
    }
}

@Composable
private fun StorePinLayer(
    selected: PickupPoint,
    onStore: (PickupPoint) -> Unit,
) {
    val density = LocalDensity.current
    val touchPx = with(density) { PinTouchSize.toPx() }
    val pinPx = with(density) { PinDiameter.toPx() }
    val gapPx = with(density) { LabelGap.toPx() }
    val marginPx = with(density) { MapEdgeMargin.toPx() }

    Layout(
        modifier = Modifier.fillMaxSize(),
        content = {
            storePins.forEach { pin ->
                PinTouchArea(
                    pin = pin,
                    selected = selected == pin.point,
                    onClick = { onStore(pin.point) },
                )
                PinLabel(
                    pin = pin,
                    selected = selected == pin.point,
                    onClick = { onStore(pin.point) },
                )
            }
        },
    ) { measurables, constraints ->
        val width = constraints.maxWidth
        val height = constraints.maxHeight
        val pinPlaceables = storePins.mapIndexed { index, _ ->
            measurables[index * 2].measure(
                androidx.compose.ui.unit.Constraints.fixed(
                    width = touchPx.roundToInt(),
                    height = touchPx.roundToInt(),
                ),
            )
        }
        val labelConstraints = constraints.copy(
            minWidth = 0,
            minHeight = 0,
            maxWidth = (width - marginPx * 2f).roundToInt().coerceAtLeast(0),
        )
        val labelPlaceables = storePins.mapIndexed { index, _ ->
            measurables[index * 2 + 1].measure(labelConstraints)
        }

        layout(width, height) {
            storePins.forEachIndexed { index, pin ->
                val pinPlaceable = pinPlaceables[index]
                val labelPlaceable = labelPlaceables[index]
                val cx = (pin.x * width).roundToInt()
                val cy = (pin.y * height).roundToInt()
                pinPlaceable.place(
                    x = cx - pinPlaceable.width / 2,
                    y = cy - pinPlaceable.height / 2,
                )
                val margin = marginPx.roundToInt()
                val maxLeft = (width - margin - labelPlaceable.width).coerceAtLeast(margin)
                val left = (cx - labelPlaceable.width / 2).coerceIn(margin, maxLeft)
                val top = if (pin.labelAbove) {
                    cy - (pinPx / 2f).roundToInt() - gapPx.roundToInt() - labelPlaceable.height
                } else {
                    cy + (pinPx / 2f).roundToInt() + gapPx.roundToInt()
                }
                labelPlaceable.place(left, top.coerceAtLeast(0))
            }
        }
    }
}

@Composable
private fun PinTouchArea(
    pin: StorePin,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val name = stringResource(pin.point.labelRes())
    Box(
        modifier = Modifier
            .size(PinTouchSize)
            .selectableStore(selected = selected, onClick = onClick, name = name),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .size(PinDiameter)
                .clip(CircleShape)
                .background(
                    if (selected) AppTheme.color.primary else AppTheme.color.surface,
                )
                .then(
                    if (selected) {
                        Modifier.border(1.5.dp, AppTheme.color.onPrimary, CircleShape)
                    } else {
                        Modifier.border(1.5.dp, AppTheme.color.onSurfaceVariant, CircleShape)
                    },
                ),
            contentAlignment = Alignment.Center,
        ) {
            if (selected) {
                Box(
                    modifier = Modifier
                        .size(4.dp)
                        .clip(CircleShape)
                        .background(AppTheme.color.onPrimary),
                )
            }
        }
    }
}

@Composable
private fun Modifier.selectableStore(
    selected: Boolean,
    onClick: () -> Unit,
    name: String,
): Modifier = this
    .semantics(mergeDescendants = true) {
        this.selected = selected
        contentDescription = name
    }
    .clickable(
        role = Role.RadioButton,
        onClick = onClick,
    )

@Composable
private fun PinLabel(
    pin: StorePin,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val text = if (pin.point == PickupPoint.LA_SAVINA) {
        stringResource(R.string.map_label_la_savina)
    } else {
        stringResource(pin.point.labelRes())
    }
    Text(
        text = text,
        style = AppTheme.typography.caption.copy(fontSize = 11.sp),
        color = if (selected) AppTheme.color.onPrimary else AppTheme.color.onSurface,
        maxLines = 1,
        overflow = TextOverflow.Clip,
        textAlign = TextAlign.Center,
        softWrap = false,
        modifier = Modifier
            .clip(RoundedCornerShape(percent = 50))
            .background(
                if (selected) AppTheme.color.primary else AppTheme.color.surface,
                RoundedCornerShape(percent = 50),
            )
            .then(
                if (selected) {
                    Modifier
                } else {
                    Modifier.border(1.dp, AppTheme.color.outline, RoundedCornerShape(percent = 50))
                },
            )
            .clickable(onClick = onClick)
            .clearAndSetSemantics { }
            .padding(horizontal = 7.dp, vertical = 3.dp),
    )
}

@Composable
private fun HotelDeliveryButton(
    selected: Boolean,
    onClick: () -> Unit,
) {
    val background = if (selected) AppTheme.color.primary else AppTheme.color.surface
    val border = if (selected) AppTheme.color.primary else AppTheme.color.outline
    val titleColor = if (selected) AppTheme.color.onPrimary else AppTheme.color.onSurface
    val subtitleColor = if (selected) AppTheme.color.onPrimary else AppTheme.color.onSurfaceVariant
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 52.dp)
            .clip(AppTheme.shape.button)
            .background(background)
            .border(BorderStroke(1.dp, border), AppTheme.shape.button)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.Center,
    ) {
        Text(
            stringResource(R.string.pickup_hotel_delivery),
            style = AppTheme.typography.body.copy(
                fontSize = 14.sp,
                lineHeight = 18.sp,
            ),
            color = titleColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Text(
            stringResource(R.string.pickup_hotel_subtitle),
            style = AppTheme.typography.caption.copy(
                fontSize = 12.sp,
                lineHeight = 16.sp,
            ),
            color = subtitleColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}
