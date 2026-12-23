package dev.georgejr.fitme.ui.common

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import dev.georgejr.fitme.ui.theme.FitMeType
import dev.georgejr.fitme.ui.theme.Ink
import dev.georgejr.fitme.ui.theme.PanelLight

/** Test tag on the dialog surface, for width and geometry assertions. */
const val FIT_ME_DIALOG_TAG = "fitMeDialog"

/**
 * The frame's dialog (`caixa de diálogo`): 320 dp wide, `PanelLight`, 1 dp black border, radius 14.
 *
 * The dialog uses `usePlatformDefaultWidth = false` so the width is 320 dp at normal widths,
 * clamped by horizontal padding on narrow screens. Actions sit right-aligned in 48 dp areas.
 */
@Composable
fun FitMeDialog(
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    title: String? = null,
    message: String? = null,
    detail: String? = null,
    actions: @Composable RowScope.() -> Unit,
) {
    Dialog(
        onDismissRequest = onDismissRequest,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Box(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
            contentAlignment = Alignment.Center,
        ) {
            Column(
                modifier = modifier
                    .widthIn(max = 320.dp)
                    .fillMaxWidth()
                    .testTag(FIT_ME_DIALOG_TAG)
                    .background(PanelLight, FitMeCounterShape)
                    .border(BorderStroke(1.dp, Ink), FitMeCounterShape)
                    .padding(start = 24.dp, end = 24.dp, top = 24.dp, bottom = 16.dp),
            ) {
                if (title != null) {
                    Text(
                        text = title,
                        style = FitMeType.title16,
                        color = Ink,
                    )
                    if (message != null) Spacer(modifier = Modifier.height(16.dp))
                }
                if (message != null) {
                    Text(
                        text = message,
                        style = FitMeType.message14,
                        color = Ink,
                    )
                }
                if (detail != null) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = detail,
                        style = FitMeType.message14,
                        color = Ink,
                    )
                }
                Spacer(modifier = Modifier.height(32.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically,
                    content = actions,
                )
            }
        }
    }
}

/** A text action inside a dialog, with a 48×48 minimum action area. */
@Composable
fun FitMeDialogAction(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .heightIn(min = 48.dp)
            .widthIn(min = 48.dp)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 8.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text,
            style = FitMeType.button16,
            color = Ink,
            textAlign = TextAlign.Center,
        )
    }
}
