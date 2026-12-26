package com.starter.template.feature.booking

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import com.starter.template.R
import com.starter.template.domain.booking.PickupSelection
import com.starter.template.domain.model.PickupPoint
import com.starter.template.styles.components.HairlineCard
import com.starter.template.styles.theme.AppTheme
import com.starter.template.styles.tokens.BorderWidth
import com.starter.template.ui.labelRes
import kotlin.math.roundToInt

private data class StorePin(
    val point: PickupPoint,
    val x: Float,
    val y: Float,
    val labelAbove: Boolean,
)

private val storePins = listOf(
    StorePin(PickupPoint.LA_SAVINA, x = 0.20f, y = 0.34f, labelAbove = false),
    StorePin(PickupPoint.ES_PUJOLS, x = 0.46f, y = 0.24f, labelAbove = true),
    StorePin(PickupPoint.MIGJORN, x = 0.50f, y = 0.80f, labelAbove = true),
    StorePin(PickupPoint.ES_CALO, x = 0.76f, y = 0.48f, labelAbove = false),
)

@Composable
fun PickupMapCard(
    selected: PickupPoint,
    onStore: (PickupPoint) -> Unit,
    onHotelDelivery: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val hotelSelected = PickupSelection.isHotelDelivery(selected)
    HairlineCard(modifier = modifier) {
        Text(
            stringResource(R.string.booking_pickup_label),
            style = AppTheme.typography.caption,
            color = AppTheme.color.onSurfaceVariant,
        )
        Text(
            stringResource(R.string.pickup_map_hint),
            style = AppTheme.typography.body,
            color = AppTheme.color.onSurfaceVariant,
        )
        FormenteraMap(
            selected = selected,
            onStore = onStore,
        )
        Text(
            pickupSummary(selected),
            style = AppTheme.typography.body,
            color = AppTheme.color.onSurface,
        )
        HotelDeliveryButton(
            selected = hotelSelected,
            onClick = onHotelDelivery,
        )
    }
}

@Composable
private fun pickupSummary(selected: PickupPoint): String {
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
private fun FormenteraMap(
    selected: PickupPoint,
    onStore: (PickupPoint) -> Unit,
) {
    val land = AppTheme.color.surfaceVariant
    val coast = AppTheme.color.onSurface
    val lagoon = AppTheme.color.surface
    val labelColor = AppTheme.color.onSurfaceVariant
    val water = AppTheme.color.background
    BoxWithConstraints(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(1.28f)
            .clip(AppTheme.shape.card)
            .background(water)
            .border(BorderWidth.thin, AppTheme.color.outline, AppTheme.shape.card),
    ) {
        val mapWidth = constraints.maxWidth.toFloat()
        val mapHeight = constraints.maxHeight.toFloat()
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            fun p(x: Float, y: Float) = Offset(x * w, y * h)

            val island = Path().apply {
                moveTo(p(0.29f, 0.05f).x, p(0.29f, 0.05f).y)
                cubicTo(p(0.27f, 0.10f).x, p(0.27f, 0.10f).y, p(0.25f, 0.16f).x, p(0.25f, 0.16f).y, p(0.24f, 0.22f).x, p(0.24f, 0.22f).y)
                cubicTo(p(0.20f, 0.26f).x, p(0.20f, 0.26f).y, p(0.17f, 0.30f).x, p(0.17f, 0.30f).y, p(0.16f, 0.34f).x, p(0.16f, 0.34f).y)
                cubicTo(p(0.13f, 0.40f).x, p(0.13f, 0.40f).y, p(0.12f, 0.48f).x, p(0.12f, 0.48f).y, p(0.13f, 0.56f).x, p(0.13f, 0.56f).y)
                cubicTo(p(0.14f, 0.66f).x, p(0.14f, 0.66f).y, p(0.15f, 0.76f).x, p(0.15f, 0.76f).y, p(0.18f, 0.84f).x, p(0.18f, 0.84f).y)
                cubicTo(p(0.22f, 0.92f).x, p(0.22f, 0.92f).y, p(0.32f, 0.94f).x, p(0.32f, 0.94f).y, p(0.42f, 0.93f).x, p(0.42f, 0.93f).y)
                cubicTo(p(0.54f, 0.92f).x, p(0.54f, 0.92f).y, p(0.64f, 0.88f).x, p(0.64f, 0.88f).y, p(0.72f, 0.80f).x, p(0.72f, 0.80f).y)
                cubicTo(p(0.78f, 0.74f).x, p(0.78f, 0.74f).y, p(0.80f, 0.66f).x, p(0.80f, 0.66f).y, p(0.79f, 0.58f).x, p(0.79f, 0.58f).y)
                cubicTo(p(0.84f, 0.56f).x, p(0.84f, 0.56f).y, p(0.92f, 0.58f).x, p(0.92f, 0.58f).y, p(0.96f, 0.52f).x, p(0.96f, 0.52f).y)
                cubicTo(p(0.99f, 0.46f).x, p(0.99f, 0.46f).y, p(0.97f, 0.38f).x, p(0.97f, 0.38f).y, p(0.92f, 0.34f).x, p(0.92f, 0.34f).y)
                cubicTo(p(0.86f, 0.30f).x, p(0.86f, 0.30f).y, p(0.80f, 0.34f).x, p(0.80f, 0.34f).y, p(0.76f, 0.40f).x, p(0.76f, 0.40f).y)
                cubicTo(p(0.72f, 0.36f).x, p(0.72f, 0.36f).y, p(0.66f, 0.30f).x, p(0.66f, 0.30f).y, p(0.58f, 0.26f).x, p(0.58f, 0.26f).y)
                cubicTo(p(0.50f, 0.22f).x, p(0.50f, 0.22f).y, p(0.42f, 0.20f).x, p(0.42f, 0.20f).y, p(0.36f, 0.22f).x, p(0.36f, 0.22f).y)
                cubicTo(p(0.33f, 0.18f).x, p(0.33f, 0.18f).y, p(0.32f, 0.12f).x, p(0.32f, 0.12f).y, p(0.29f, 0.05f).x, p(0.29f, 0.05f).y)
                close()
            }
            drawPath(island, color = land)
            drawPath(island, color = coast, style = Stroke(width = BorderWidth.thin.toPx()))

            val pudent = Path().apply {
                moveTo(p(0.30f, 0.30f).x, p(0.30f, 0.30f).y)
                cubicTo(p(0.34f, 0.26f).x, p(0.34f, 0.26f).y, p(0.42f, 0.26f).x, p(0.42f, 0.26f).y, p(0.46f, 0.30f).x, p(0.46f, 0.30f).y)
                cubicTo(p(0.48f, 0.34f).x, p(0.48f, 0.34f).y, p(0.46f, 0.40f).x, p(0.46f, 0.40f).y, p(0.40f, 0.42f).x, p(0.40f, 0.42f).y)
                cubicTo(p(0.34f, 0.43f).x, p(0.34f, 0.43f).y, p(0.29f, 0.40f).x, p(0.29f, 0.40f).y, p(0.28f, 0.35f).x, p(0.28f, 0.35f).y)
                cubicTo(p(0.28f, 0.32f).x, p(0.28f, 0.32f).y, p(0.28f, 0.31f).x, p(0.28f, 0.31f).y, p(0.30f, 0.30f).x, p(0.30f, 0.30f).y)
                close()
            }
            drawPath(pudent, color = lagoon)
            drawPath(pudent, color = coast.copy(alpha = 0.45f), style = Stroke(width = BorderWidth.thin.toPx()))

            val peix = Path().apply {
                moveTo(p(0.18f, 0.38f).x, p(0.18f, 0.38f).y)
                cubicTo(p(0.20f, 0.36f).x, p(0.20f, 0.36f).y, p(0.24f, 0.37f).x, p(0.24f, 0.37f).y, p(0.24f, 0.41f).x, p(0.24f, 0.41f).y)
                cubicTo(p(0.23f, 0.44f).x, p(0.23f, 0.44f).y, p(0.19f, 0.45f).x, p(0.19f, 0.45f).y, p(0.17f, 0.42f).x, p(0.17f, 0.42f).y)
                cubicTo(p(0.16f, 0.40f).x, p(0.16f, 0.40f).y, p(0.16f, 0.39f).x, p(0.16f, 0.39f).y, p(0.18f, 0.38f).x, p(0.18f, 0.38f).y)
                close()
            }
            drawPath(peix, color = lagoon)
            drawPath(peix, color = coast.copy(alpha = 0.45f), style = Stroke(width = BorderWidth.thin.toPx()))
        }

        MapLabel(stringResource(R.string.map_ses_illetes), 0.30f, 0.12f, labelColor, mapWidth, mapHeight)
        MapLabel(stringResource(R.string.map_estany_pudent), 0.37f, 0.34f, labelColor, mapWidth, mapHeight)
        MapLabel(stringResource(R.string.map_la_mola), 0.88f, 0.46f, labelColor, mapWidth, mapHeight)

        storePins.forEach { pin ->
            StorePinMarker(
                pin = pin,
                selected = selected == pin.point,
                mapWidthPx = mapWidth,
                mapHeightPx = mapHeight,
                onClick = { onStore(pin.point) },
            )
        }
    }
}

@Composable
private fun MapLabel(
    text: String,
    x: Float,
    y: Float,
    color: androidx.compose.ui.graphics.Color,
    mapWidthPx: Float,
    mapHeightPx: Float,
) {
    Text(
        text = text,
        style = AppTheme.typography.caption,
        color = color,
        modifier = Modifier
            .width(AppTheme.iconSize.xl)
            .offset {
                IntOffset(
                    (x * mapWidthPx - mapWidthPx * 0.12f).roundToInt(),
                    (y * mapHeightPx).roundToInt(),
                )
            },
        textAlign = TextAlign.Center,
    )
}

@Composable
private fun StorePinMarker(
    pin: StorePin,
    selected: Boolean,
    mapWidthPx: Float,
    mapHeightPx: Float,
    onClick: () -> Unit,
) {
    val touch = AppTheme.iconSize.large
    val density = LocalDensity.current
    val touchPx = with(density) { touch.toPx() }
    val pulse = rememberInfiniteTransition(label = "pin-pulse")
    val ring by pulse.animateFloat(
        initialValue = 0.85f,
        targetValue = 1.15f,
        animationSpec = infiniteRepeatable(tween(1100), RepeatMode.Reverse),
        label = "pin-ring",
    )
    Column(
        modifier = Modifier
            .offset {
                IntOffset(
                    (pin.x * mapWidthPx - touchPx / 2f).roundToInt(),
                    (pin.y * mapHeightPx - touchPx / 2f).roundToInt(),
                )
            }
            .size(touch)
            .clickable(role = Role.Button, onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.size(touch)) {
            if (selected) {
                Box(
                    modifier = Modifier
                        .size(touch * ring)
                        .border(BorderWidth.thin, AppTheme.color.primary, CircleShape),
                )
            }
            Box(
                modifier = Modifier
                    .size(if (selected) AppTheme.iconSize.medium else AppTheme.spacing.itemSpacing)
                    .clip(CircleShape)
                    .background(if (selected) AppTheme.color.primary else AppTheme.color.surface)
                    .border(
                        BorderWidth.thin,
                        if (selected) AppTheme.color.primary else AppTheme.color.onSurface,
                        CircleShape,
                    ),
            )
        }
    }
    val labelOffsetY = if (pin.labelAbove) {
        pin.y * mapHeightPx - touchPx
    } else {
        pin.y * mapHeightPx + touchPx / 2f
    }
    Text(
        text = stringResource(pin.point.labelRes()),
        style = AppTheme.typography.caption,
        color = if (selected) AppTheme.color.primary else AppTheme.color.onSurface,
        textAlign = TextAlign.Center,
        modifier = Modifier
            .width(AppTheme.iconSize.xl + AppTheme.iconSize.large)
            .offset {
                IntOffset(
                    (pin.x * mapWidthPx - touchPx * 1.5f).roundToInt(),
                    labelOffsetY.roundToInt(),
                )
            },
    )
}

@Composable
private fun HotelDeliveryButton(
    selected: Boolean,
    onClick: () -> Unit,
) {
    val border = if (selected) AppTheme.color.primary else AppTheme.color.outline
    val background = if (selected) AppTheme.color.primary else AppTheme.color.surface
    val titleColor = if (selected) AppTheme.color.onPrimary else AppTheme.color.onSurface
    val subtitleColor = if (selected) AppTheme.color.onPrimary else AppTheme.color.onSurfaceVariant
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = AppTheme.iconSize.xl)
            .clip(AppTheme.shape.button)
            .background(background)
            .border(BorderStroke(BorderWidth.thin, border), AppTheme.shape.button)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(AppTheme.spacing.innerPadding),
        verticalArrangement = Arrangement.spacedBy(AppTheme.spacing.small),
    ) {
        Text(
            stringResource(R.string.pickup_hotel_delivery),
            style = AppTheme.typography.title,
            color = titleColor,
        )
        Text(
            stringResource(R.string.pickup_hotel_subtitle),
            style = AppTheme.typography.body,
            color = subtitleColor,
        )
    }
}
