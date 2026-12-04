package com.example.ui.theme

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties

enum class ScreenWidthClass {
    COMPACT,   // < 600.dp (small, standard, and large phones)
    MEDIUM,    // 600.dp .. 1023.dp (tablets & foldables)
    EXPANDED   // >= 1024.dp (large tablets & desktop)
}

object HorizonBreakpoints {
    val CompactMax: Dp = 600.dp
    val ExpandedMin: Dp = 1024.dp

    fun classifyWidth(maxWidth: Dp): ScreenWidthClass = when {
        maxWidth < CompactMax -> ScreenWidthClass.COMPACT
        maxWidth < ExpandedMin -> ScreenWidthClass.MEDIUM
        else -> ScreenWidthClass.EXPANDED
    }

    fun isPhoneWidth(maxWidth: Dp): Boolean = classifyWidth(maxWidth) == ScreenWidthClass.COMPACT
}

@Composable
fun ResponsiveModalDialog(
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    Dialog(
        onDismissRequest = onDismissRequest,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 18.dp)
                .imePadding()
                .navigationBarsPadding(),
            contentAlignment = Alignment.Center
        ) {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 6.dp,
                shadowElevation = 12.dp,
                modifier = modifier
                    .fillMaxWidth()
                    .widthIn(max = 520.dp)
            ) {
                content()
            }
        }
    }
}
