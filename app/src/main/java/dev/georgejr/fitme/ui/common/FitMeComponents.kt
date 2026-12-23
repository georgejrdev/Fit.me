package dev.georgejr.fitme.ui.common

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import dev.georgejr.fitme.R
import dev.georgejr.fitme.ui.theme.FitMeType
import dev.georgejr.fitme.ui.theme.Ink
import dev.georgejr.fitme.ui.theme.Neutral
import dev.georgejr.fitme.ui.theme.PanelLight
import dev.georgejr.fitme.ui.theme.Paper
import dev.georgejr.fitme.ui.theme.Primary
import dev.georgejr.fitme.ui.theme.Secondary

/** The 7 dp radius used by every card, button and input in the frames. */
val FitMeShape = RoundedCornerShape(7.dp)

/** Radius used by the two 64 dp counters. */
val FitMeCounterShape = RoundedCornerShape(14.dp)

/** Round only the left corners, for the label cell of a composite row. */
val FitMeLeftRounded = RoundedCornerShape(topStart = 7.dp, bottomStart = 7.dp)

/** Round only the right corners, for the unit cell of a composite row. */
val FitMeRightRounded = RoundedCornerShape(topEnd = 7.dp, bottomEnd = 7.dp)

/** Round only the top corners, as drawn on description areas and action bars. */
val FitMeTopRounded = RoundedCornerShape(topStart = 7.dp, topEnd = 7.dp)

/** Round only the bottom corners, as drawn on nutrient bars and quantity rows. */
val FitMeBottomRounded = RoundedCornerShape(bottomStart = 7.dp, bottomEnd = 7.dp)

/** The square middle cell of a composite row. */
val FitMeSquare = RoundedCornerShape(0.dp)

/** Test tag on the visible surface of a button, whose hit area may be taller than the drawing. */
const val FIT_ME_BUTTON_VISUAL_TAG = "fitmeButtonVisual"

/**
 * Keeps the frame's literal base height at font scale 1.0 and lets a text-bearing box grow when
 * the user enlarges the font (R41, AC-42).
 */
@Composable
fun Modifier.fitMeTextHeight(base: Dp): Modifier {
    val fontScale = LocalDensity.current.fontScale
    return if (fontScale > 1f) heightIn(min = base) else height(base)
}

/** The two button treatments from the frames (SPEC R33). */
enum class FitMeButtonKind {
    Primary,
    Secondary,
}

/**
 * The frame's buttons: 1 dp black outline, 7 dp radius, no elevation.
 *
 * Primary is 326×48 in `Primary`; secondary is 326×32 in `Secondary`. The secondary keeps a 48 dp
 * touch target around the 32 dp drawing so dense forms still follow the accessibility rule.
 */
@Composable
fun FitMeButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    kind: FitMeButtonKind = FitMeButtonKind.Primary,
    enabled: Boolean = true,
) {
    val visualHeight = if (kind == FitMeButtonKind.Primary) 48.dp else 32.dp
    val fill = if (kind == FitMeButtonKind.Primary) Primary else Secondary
    Box(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .clickable(
                enabled = enabled,
                role = Role.Button,
                onClick = onClick,
            ),
        contentAlignment = Alignment.TopCenter,
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .fitMeTextHeight(visualHeight)
                .background(fill, FitMeShape)
                .border(BorderStroke(1.dp, Ink), FitMeShape)
                .testTag(FIT_ME_BUTTON_VISUAL_TAG),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = text,
                style = FitMeType.button16,
                color = if (enabled) Ink else Ink.copy(alpha = 0.40f),
                textAlign = TextAlign.Center,
            )
        }
    }
}

/**
 * The frame's text input: 32 dp tall, 1 dp black border, 7 dp radius, Source Serif 4 Regular 12 px.
 *
 * [fill] defaults to `Secondary` (SPEC R34). [shape] lets a segment of a composite row round only
 * its outer corners.
 */
@Composable
fun FitMeField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String? = null,
    keyboardType: KeyboardType = KeyboardType.Text,
    textAlign: TextAlign = TextAlign.Start,
    shape: RoundedCornerShape = FitMeShape,
    textStyle: androidx.compose.ui.text.TextStyle = FitMeType.label12,
    fill: Color = Secondary,
    label: String? = null,
) {
    val semanticLabel = label ?: placeholder
    Layout(
        modifier = modifier.fillMaxWidth(),
        content = {
            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                modifier = Modifier
                    .fillMaxWidth()
                    .semantics(mergeDescendants = true) {
                        if (semanticLabel != null) {
                            contentDescription = semanticLabel
                        }
                    },
                singleLine = true,
                textStyle = textStyle.copy(color = Ink, textAlign = textAlign),
                cursorBrush = SolidColor(Ink),
                keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
                decorationBox = { innerTextField ->
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .fitMeTextHeight(48.dp)
                            .padding(vertical = 8.dp),
                        contentAlignment = Alignment.TopStart,
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .fitMeTextHeight(32.dp)
                                .background(fill, shape)
                                .border(BorderStroke(1.dp, Ink), shape)
                                .padding(horizontal = 8.dp),
                            contentAlignment = if (textAlign == TextAlign.Center) {
                                Alignment.Center
                            } else {
                                Alignment.CenterStart
                            },
                        ) {
                            if (value.isEmpty() && placeholder != null) {
                                Text(
                                    text = placeholder,
                                    style = textStyle,
                                    color = Ink,
                                    textAlign = textAlign,
                                    modifier = Modifier.fillMaxWidth(),
                                )
                            }
                            Box(
                                modifier = Modifier.fillMaxSize(),
                                contentAlignment = Alignment.CenterStart,
                            ) {
                                innerTextField()
                            }
                        }
                    }
                },
            )
        },
    ) { measurables, constraints ->
        val width = if (constraints.hasBoundedWidth) constraints.maxWidth else constraints.minWidth
        val child = measurables.single().measure(
            constraints.copy(
                minWidth = width,
                maxWidth = if (constraints.hasBoundedWidth) width else constraints.maxWidth,
                minHeight = 0,
                maxHeight = androidx.compose.ui.unit.Constraints.Infinity,
            ),
        )
        val extra = 16.dp.roundToPx()
        val visualHeight = (child.height - extra).coerceAtLeast(32.dp.roundToPx())
        layout(width, visualHeight) {
            child.placeRelative(0, -8.dp.roundToPx())
        }
    }
}

/** The label cell of a nutrient input, with the frame's 32 dp height and light panel fill. */
@Composable
fun FitMeLabelCell(
    text: String,
    modifier: Modifier = Modifier,
    shape: RoundedCornerShape = FitMeShape,
) {
    Box(
        modifier = modifier
            .fitMeTextHeight(32.dp)
            .background(PanelLight, shape)
            .border(BorderStroke(1.dp, Ink), shape)
            .padding(horizontal = 8.dp),
        contentAlignment = Alignment.CenterStart,
    ) {
        Text(text = text, style = FitMeType.label12, color = Ink)
    }
}

/** The unit cell of a nutrient input (or the number-input chip), 32 dp tall. */
@Composable
fun FitMeUnitCell(
    text: String,
    modifier: Modifier = Modifier,
    shape: RoundedCornerShape = FitMeShape,
    fill: Color = Neutral,
    textColor: Color = Ink,
) {
    Box(
        modifier = modifier
            .fitMeTextHeight(32.dp)
            .background(fill, shape)
            .border(BorderStroke(1.dp, Ink), shape),
        contentAlignment = Alignment.Center,
    ) {
        Text(text = text, style = FitMeType.label12, color = textColor)
    }
}

/** The three-part nutrient input from frame `42:178` (R34): label 191, value 64, unit 63. */
@Composable
fun FitMeNutrientInput(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    unit: String,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth().heightIn(min = 32.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        FitMeLabelCell(
            text = label,
            modifier = Modifier.weight(191f),
            shape = FitMeLeftRounded,
        )
        Spacer(modifier = Modifier.width(4.dp))
        FitMeField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier.weight(64f),
            keyboardType = KeyboardType.Decimal,
            textAlign = TextAlign.Center,
            shape = FitMeSquare,
            fill = Paper,
            label = label,
        )
        Spacer(modifier = Modifier.width(4.dp))
        FitMeUnitCell(
            text = unit,
            modifier = Modifier.weight(63f),
            shape = FitMeRightRounded,
        )
    }
}

/**
 * The frame's "cabeçalho - voltar": the centered `voltar` link above a 248×1 separator.
 *
 * The visual header is 248×31 but the layout box is 48 dp tall so the link keeps a touch target;
 * the link itself is a 120×48 clickable box aligned to the top edge, keeping the glyph at frame y.
 */
@Composable
fun BackHeader(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier.fillMaxWidth().heightIn(min = 48.dp),
    ) {
        Box(modifier = Modifier.align(Alignment.TopCenter).width(248.dp).heightIn(min = 48.dp)) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .width(120.dp)
                    .heightIn(min = 48.dp)
                    .clickable(role = Role.Button, onClick = onBack),
                contentAlignment = Alignment.TopCenter,
            ) {
                Text(text = stringResource(R.string.back), style = FitMeType.caption10, color = Ink)
            }
            ShortDivider(modifier = Modifier.align(Alignment.TopCenter).offset(y = 30.dp))
        }
    }
}

/** The 248 dp rule the frames draw under "voltar", "clique aqui para ver tudo" and "metas". */
@Composable
fun ShortDivider(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .width(248.dp)
            .height(1.dp)
            .background(Ink),
    )
}

/** A section heading: Source Serif 4 Regular 16 px, centered, 22 dp tall at font scale 1. */
@Composable
fun FitMeSectionTitle(
    text: String,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier.fillMaxWidth().fitMeTextHeight(22.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text,
            style = FitMeType.title16,
            color = Ink,
            textAlign = TextAlign.Center,
        )
    }
}

/** The centered title + subtitle + divider block used by the goals screen. */
@Composable
fun FitMeScreenHeader(
    title: String,
    subtitle: String? = null,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(text = title, style = FitMeType.title16, color = Ink, textAlign = TextAlign.Center)
        if (subtitle != null) {
            Spacer(modifier = Modifier.height(4.dp))
            Text(text = subtitle, style = FitMeType.caption10, color = Ink, textAlign = TextAlign.Center)
        }
        Spacer(modifier = Modifier.height(16.dp))
        ShortDivider()
    }
}

/** An icon action with the 48 dp accessibility target while the glyph stays 24 dp. */
@Composable
fun FitMeIconAction(
    icon: androidx.compose.ui.graphics.painter.Painter,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    iconSize: Int = 24,
    iconOffsetX: Int = 0,
) {
    Box(
        modifier = modifier
            .height(48.dp)
            .width(48.dp)
            .clickable(role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        androidx.compose.material3.Icon(
            painter = icon,
            contentDescription = contentDescription,
            tint = Color.Unspecified,
            modifier = Modifier
                .offset(x = iconOffsetX.dp)
                .width(iconSize.dp)
                .height(iconSize.dp),
        )
    }
}
