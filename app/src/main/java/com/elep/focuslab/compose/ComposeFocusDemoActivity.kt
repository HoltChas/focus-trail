package com.elep.focuslab.compose

import android.app.Activity
import android.graphics.Color as AndroidColor
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import android.view.View
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.elep.focuslab.R
import dev.holtchas.focustrail.compose.FocusTrailBox
import dev.holtchas.focustrail.compose.FocusTrailDefaults

class ComposeFocusDemoActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.setBackgroundDrawable(ColorDrawable(AndroidColor.BLACK))
        enterImmersiveMode()
        setContent {
            ComposeTvDemo()
        }
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) {
            enterImmersiveMode()
        }
    }

    private fun enterImmersiveMode() {
        window.decorView.systemUiVisibility =
            View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY or
                View.SYSTEM_UI_FLAG_FULLSCREEN or
                View.SYSTEM_UI_FLAG_HIDE_NAVIGATION or
                View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN or
                View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION or
                View.SYSTEM_UI_FLAG_LAYOUT_STABLE
    }
}

private data class ComposeDemoItem(
    val title: String,
    val category: String,
    val description: String,
    val meta: String,
    val badge: String,
    val heroRes: Int,
    val posterRes: Int
)

@Composable
private fun ComposeTvDemo() {
    val items = remember {
        listOf(
            ComposeDemoItem("Northern Signal", "Drama series", "A quiet radio engineer follows a strange signal across frozen towns.", "97% match  |  New episode", "S1:E06", R.drawable.hero_northern_signal, R.drawable.poster_northern_signal),
            ComposeDemoItem("Glass Garden", "Nature documentary", "A cinematic look at hidden ecosystems inside futuristic greenhouses.", "4K HDR  |  Editor's pick", "4K", R.drawable.hero_glass_garden, R.drawable.poster_glass_garden),
            ComposeDemoItem("Orbit Kitchen", "Family adventure", "A young chef opens the first noodle shop on a space station.", "Trending  |  Family", "NEW", R.drawable.hero_orbit_kitchen, R.drawable.poster_orbit_kitchen),
            ComposeDemoItem("City After Rain", "Slow cinema", "Neon streets, jazz clubs, and one taxi ride that changes everything.", "Award winner  |  2h 08m", "MOVIE", R.drawable.hero_city_after_rain, R.drawable.poster_city_after_rain),
            ComposeDemoItem("Blue Hour Arcade", "Retro sci-fi", "Friends discover an arcade machine that stores forgotten memories.", "Top 10  |  Sci-fi", "TOP 10", R.drawable.hero_blue_hour_arcade, R.drawable.poster_blue_hour_arcade)
        )
    }
    var selectedIndex by remember { mutableIntStateOf(0) }
    val selected = items[selectedIndex]
    val context = LocalContext.current

    Box(modifier = Modifier.fillMaxSize().background(Color.Black)) {
        Image(
            painter = painterResource(id = selected.heroRes),
            contentDescription = null,
            modifier = Modifier
                .fillMaxSize()
                .offset(x = 180.dp),
            contentScale = ContentScale.Crop
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.linearGradient(
                        colors = listOf(
                            Color(0xE8000000),
                            Color(0x8A000000),
                            Color(0xF5000000)
                        )
                    )
                )
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.Transparent,
                            Color(0x3F000000),
                            Color(0xF0000000)
                        )
                    )
                )
        )

        Row(
            modifier = Modifier
                .padding(start = 72.dp, top = 34.dp, end = 72.dp)
                .fillMaxSize(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            BasicText(
                text = "FOCUS TRAIL",
                style = TextStyle(
                    color = Color.White,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.4.sp
                )
            )
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                SwitchChip("Native View", selected = false) {
                    (context as? Activity)?.finish()
                }
                SwitchChip("Compose", selected = true, onSelected = {})
            }
        }

        Column(modifier = Modifier.padding(start = 72.dp, top = 126.dp, end = 72.dp)) {
            BasicText(
                text = "FEATURED",
                style = TextStyle(color = Color(0xB8FFFFFF), fontSize = 13.sp, fontWeight = FontWeight.Bold)
            )
            Spacer(modifier = Modifier.height(32.dp))
            BasicText(
                text = selected.title,
                style = TextStyle(color = Color.White, fontSize = 52.sp, fontWeight = FontWeight.Bold)
            )
            Spacer(modifier = Modifier.height(26.dp))
            BasicText(
                text = selected.description,
                modifier = Modifier.width(900.dp),
                style = TextStyle(color = Color(0xE2FFFFFF), fontSize = 24.sp, lineHeight = 33.sp)
            )
            Spacer(modifier = Modifier.height(34.dp))
            MetaPill(selected.meta)
            Spacer(modifier = Modifier.height(26.dp))
            WatchNowPill()
        }

        BasicText(
            text = "Featured on TV",
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(start = 72.dp, bottom = 232.dp),
            style = TextStyle(color = Color.White, fontSize = 21.sp, fontWeight = FontWeight.Bold)
        )

        Row(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(start = 72.dp, end = 72.dp, bottom = 56.dp)
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(32.dp)
        ) {
            items.forEachIndexed { index, item ->
                ComposePosterCard(
                    item = item,
                    requestInitialFocus = index == 0,
                    onSelected = { selectedIndex = index }
                )
            }
        }
    }
}

@Composable
private fun SwitchChip(text: String, selected: Boolean, onSelected: () -> Unit) {
    BasicText(
        text = text,
        modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .background(if (selected) Color(0x66FFFFFF) else Color(0x26000000))
            .onFocusChanged { state ->
                if (state.isFocused) {
                    onSelected()
                }
            }
            .clickable(onClick = onSelected)
            .focusable()
            .padding(horizontal = 24.dp, vertical = 11.dp),
        style = TextStyle(
            color = if (selected) Color.White else Color(0xD8FFFFFF),
            fontSize = 19.sp,
            fontWeight = FontWeight.Bold
        )
    )
}

@Composable
private fun MetaPill(text: String) {
    BasicText(
        text = text,
            modifier = Modifier
            .clip(RoundedCornerShape(24.dp))
            .background(Color(0x52FFFFFF))
            .padding(horizontal = 30.dp, vertical = 14.dp),
        style = TextStyle(color = Color.White, fontSize = 21.sp, fontWeight = FontWeight.Bold)
    )
}

@Composable
private fun WatchNowPill() {
    BasicText(
        text = "Watch now",
            modifier = Modifier
            .clip(RoundedCornerShape(24.dp))
            .background(Color(0xE8FFFFFF))
            .padding(horizontal = 34.dp, vertical = 14.dp),
        style = TextStyle(color = Color(0xFF121820), fontSize = 18.sp, fontWeight = FontWeight.Bold)
    )
}

@Composable
private fun ComposePosterCard(
    item: ComposeDemoItem,
    requestInitialFocus: Boolean,
    onSelected: () -> Unit
) {
    val focusRequester = remember { FocusRequester() }
    var focused by remember { mutableStateOf(false) }
    val style = FocusTrailDefaults.tvCardStyle(
        cornerRadius = 20.dp,
        borderWidth = 2.8.dp,
        trailPadding = 12.dp,
        glowWidth = 12.dp,
        baseAlpha = 126,
        glowAlpha = 50,
        highlightAlpha = 255,
        trailLengthRatio = 0.16f,
        minTrailLength = 42.dp,
        drawOppositeTrail = true,
        focusScale = 1.08f
    )

    LaunchedEffect(requestInitialFocus) {
        if (requestInitialFocus) {
            withFrameNanos { }
            focusRequester.requestFocus()
        }
    }

    FocusTrailBox(
        modifier = Modifier
            .size(width = 236.dp, height = 143.dp)
            .focusRequester(focusRequester)
            .onFocusChanged { state ->
                focused = state.isFocused
                if (focused) {
                    onSelected()
                }
            }
            .focusable(),
        active = focused,
        style = style
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
                .clip(RoundedCornerShape(16.dp))
        ) {
            Image(
                painter = painterResource(id = item.posterRes),
                contentDescription = item.title,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(Color.Transparent, Color(0xBD000000))
                        )
                    )
            )
            BasicText(
                text = item.badge,
                modifier = Modifier
                    .padding(start = 14.dp, top = 14.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color(0xD8202730))
                    .padding(horizontal = 11.dp, vertical = 5.dp),
                style = TextStyle(color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            )
            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(start = 14.dp, bottom = 10.dp)
            ) {
                BasicText(
                    text = item.title,
                    style = TextStyle(color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                BasicText(
                    text = item.category,
                    style = TextStyle(color = Color(0xB8FFFFFF), fontSize = 10.sp)
                )
            }
        }
    }
}
