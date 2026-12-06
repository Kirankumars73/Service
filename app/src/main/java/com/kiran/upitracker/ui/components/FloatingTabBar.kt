package com.kiran.upitracker.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.kiran.upitracker.ui.theme.GlassSurface
import com.kiran.upitracker.ui.theme.UpiRadii
import com.kiran.upitracker.ui.theme.UpiSpacing
import com.kiran.upitracker.ui.theme.UpiTheme

enum class MainTab(
    val label: String,
    val outlinedIcon: ImageVector,
    val filledIcon: ImageVector,
) {
    TODAY("Home", UpiIcons.TodayOutline, UpiIcons.TodayFilled),
    INSIGHTS("Insights", UpiIcons.InsightsOutline, UpiIcons.InsightsFilled),
    ACTIVITY("Activity", UpiIcons.ActivityOutline, UpiIcons.ActivityFilled),
}

@Composable
fun FloatingTabBar(
    selectedTab: MainTab,
    onSelectTab: (MainTab) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = UpiTheme.colors

    Box(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(
                start = UpiSpacing.screenHorizontal,
                end = UpiSpacing.screenHorizontal,
                bottom = UpiSpacing.tabBarBottomMargin,
            ),
        contentAlignment = Alignment.Center,
    ) {
        GlassSurface(
            modifier = Modifier
                .fillMaxWidth()
                .height(UpiSpacing.tabBarHeight),
            shape = CircleShape,
            cornerRadius = UpiRadii.sheetTop,
            strong = true,
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .fillMaxHeight()
                    .padding(horizontal = 6.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                MainTab.entries.forEach { tab ->
                    val isSelected = tab == selectedTab
                    val tint = if (isSelected) colors.onAccent else colors.textSecondary
                    val pillBg = if (isSelected) colors.accent else colors.glassFillStrong
                    val interactionSource = remember { MutableInteractionSource() }
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .defaultMinSize(minWidth = UpiSpacing.minTouchTarget, minHeight = UpiSpacing.minTouchTarget)
                            .clip(CircleShape)
                            .background(pillBg)
                            .semantics { selected = isSelected }
                            .clickable(
                                interactionSource = interactionSource,
                                indication = null,
                                role = Role.Tab,
                                onClick = { onSelectTab(tab) },
                            )
                            .padding(vertical = 2.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                    ) {
                        Icon(
                            imageVector = if (isSelected) tab.filledIcon else tab.outlinedIcon,
                            contentDescription = null,
                            tint = tint,
                            modifier = Modifier.size(20.dp),
                        )
                        Text(
                            text = tab.label,
                            style = UpiTheme.typography.caption,
                            color = tint,
                            maxLines = 1,
                        )
                    }
                }
            }
        }
    }
}
