package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.*
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.foundation.Image
import androidx.compose.ui.res.painterResource
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.screens.GodModeScreen
import com.example.ui.screens.MoqCalculatorScreen
import com.example.ui.screens.PriceCalculatorScreen
import com.example.ui.screens.TonnageCalculatorScreen

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            var activeTheme by remember { mutableStateOf(AppTheme.GLASSMORPHISM) }
            
            AppThemeContainer(theme = activeTheme) { palette ->
                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    containerColor = Color.Transparent, // Allow gradient/blobs to show through
                    topBar = {
                        Column {
                            Spacer(modifier = Modifier.windowInsetsTopHeight(WindowInsets.statusBars))
                            DashboardHeader(
                                activeTheme = activeTheme,
                                onThemeChange = { activeTheme = it },
                                palette = palette
                            )
                        }
                    },
                    bottomBar = {
                        // Safe area spacer for navigation bars in edge-to-edge
                        Spacer(modifier = Modifier.windowInsetsBottomHeight(WindowInsets.navigationBars))
                    }
                ) { innerPadding ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(top = innerPadding.calculateTopPadding())
                    ) {
                        DashboardMainContent(palette = palette)
                    }
                }
            }
        }
    }
}

@Composable
fun DashboardHeader(
    activeTheme: AppTheme,
    onThemeChange: (AppTheme) -> Unit,
    palette: ThemePalette
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        // App Title & Brand Icon
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .background(palette.primary.copy(alpha = 0.20f), RoundedCornerShape(12.dp))
                        .border(1.dp, palette.surfaceBorder, RoundedCornerShape(12.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.ic_carton_box_logo),
                        contentDescription = "Logo",
                        modifier = Modifier
                            .size(28.dp)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = "Sheet Calc Pro",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = palette.textSecondary,
                        letterSpacing = 1.5.sp
                    )
                    Text(
                        text = "Carton Pricing",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Black,
                        color = palette.textPrimary,
                        letterSpacing = (-0.5).sp
                    )
                }
            }

            // Glass Profile button from Design HTML
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(palette.surface)
                    .border(1.dp, palette.surfaceBorder, CircleShape)
                    .clickable { /* Profile interaction */ },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Person,
                    contentDescription = "Profile",
                    tint = palette.textPrimary,
                    modifier = Modifier.size(20.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Premium Segmented Theme Switcher Control from Design HTML
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(palette.surface)
                .border(
                    1.dp,
                    if (palette.isGlass) palette.surfaceBorder else palette.surfaceBorder.copy(alpha = 0.3f),
                    RoundedCornerShape(16.dp)
                )
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            AppTheme.values().forEach { themeOption ->
                val isSelected = themeOption == activeTheme
                val chipBgColor = if (isSelected) palette.primary else Color.Transparent
                val chipTextColor = if (isSelected) palette.onPrimary else palette.textSecondary

                val themeIcon = when (themeOption) {
                    AppTheme.GLASSMORPHISM -> Icons.Default.AutoAwesome
                    AppTheme.DARK -> Icons.Default.DarkMode
                    AppTheme.LIGHT -> Icons.Default.LightMode
                    AppTheme.VANILLA -> Icons.Default.Star
                }

                val displayName = when (themeOption) {
                    AppTheme.GLASSMORPHISM -> "Glass"
                    AppTheme.DARK -> "Dark"
                    AppTheme.LIGHT -> "Light"
                    AppTheme.VANILLA -> "Vanilla"
                }

                Row(
                    modifier = Modifier
                        .weight(1f)
                        .height(36.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(chipBgColor)
                        .clickable { onThemeChange(themeOption) },
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = themeIcon,
                        contentDescription = themeOption.displayName,
                        tint = chipTextColor,
                        modifier = Modifier.size(13.dp)
                    )
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = displayName,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = chipTextColor
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalAnimationApi::class)
@Composable
fun DashboardMainContent(palette: ThemePalette) {
    var activeTab by remember { mutableStateOf(0) }

    val tabTitles = listOf("Price", "MOQ", "Tonnage", "God Mode")
    val tabIcons = listOf(
        Icons.Default.ShoppingCart,
        Icons.Default.List,
        Icons.Default.Build,
        Icons.Default.Bolt
    )

    Column(modifier = Modifier.fillMaxSize()) {
        // Tab Headers Row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 4.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(palette.surface)
                .border(
                    1.dp,
                    if (palette.isGlass) palette.surfaceBorder else palette.surfaceBorder.copy(alpha = 0.3f),
                    RoundedCornerShape(14.dp)
                )
                .padding(4.dp)
        ) {
            tabTitles.forEachIndexed { index, title ->
                val isSelected = index == activeTab
                val tabBgColor = if (isSelected) palette.primary else Color.Transparent
                val tabTextColor = if (isSelected) palette.onPrimary else palette.textSecondary
                
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(38.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(tabBgColor)
                        .clickable { activeTab = index },
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = tabIcons[index],
                            contentDescription = title,
                            tint = tabTextColor,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = title,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = tabTextColor,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Screen Content with Smooth Direction-Aware Horizontal Sliding Animation
        AnimatedContent(
            targetState = activeTab,
            transitionSpec = {
                if (targetState > initialState) {
                    slideInHorizontally(animationSpec = tween(350)) { width -> width } + fadeIn(animationSpec = tween(350)) togetherWith
                            slideOutHorizontally(animationSpec = tween(350)) { width -> -width } + fadeOut(animationSpec = tween(350))
                } else {
                    slideInHorizontally(animationSpec = tween(350)) { width -> -width } + fadeIn(animationSpec = tween(350)) togetherWith
                            slideOutHorizontally(animationSpec = tween(350)) { width -> width } + fadeOut(animationSpec = tween(350))
                }.using(SizeTransform(clip = false))
            },
            modifier = Modifier.fillMaxSize()
        ) { targetTab ->
            when (targetTab) {
                0 -> PriceCalculatorScreen(palette)
                1 -> MoqCalculatorScreen(palette)
                2 -> TonnageCalculatorScreen(palette)
                3 -> GodModeScreen(palette)
            }
        }
    }
}
