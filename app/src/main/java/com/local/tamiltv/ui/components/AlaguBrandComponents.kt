package com.local.tamiltv.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.local.tamiltv.data.Channel
import com.local.tamiltv.theme.AlaguColors
import com.local.tamiltv.theme.AlaguDisplay
import com.local.tamiltv.theme.AlaguSans

@Composable
fun AlaguRibbonLogo(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.clip(RoundedCornerShape(4.dp))) {
        val w = size.width
        val h = size.height
        drawRect(color = AlaguColors.PureBlack)

        // Left darker crimson leg
        val leftLeg = Path().apply {
            moveTo(w * 0.41f, h * 0.14f)
            lineTo(w * 0.55f, h * 0.14f)
            lineTo(w * 0.31f, h * 0.86f)
            lineTo(w * 0.17f, h * 0.86f)
            close()
        }
        drawPath(leftLeg, color = AlaguColors.CrimsonDark)

        // Crossbar
        val bar = Path().apply {
            moveTo(w * 0.33f, h * 0.57f)
            lineTo(w * 0.67f, h * 0.57f)
            lineTo(w * 0.70f, h * 0.69f)
            lineTo(w * 0.30f, h * 0.69f)
            close()
        }
        drawPath(bar, color = AlaguColors.CrimsonDark)

        // Right bright Netflix crimson ribbon leg
        val rightLeg = Path().apply {
            moveTo(w * 0.44f, h * 0.14f)
            lineTo(w * 0.59f, h * 0.14f)
            lineTo(w * 0.83f, h * 0.86f)
            lineTo(w * 0.68f, h * 0.86f)
            close()
        }
        drawPath(rightLeg, color = AlaguColors.Crimson)

        // Subtle apex shadow
        val fold = Path().apply {
            moveTo(w * 0.44f, h * 0.14f)
            lineTo(w * 0.51f, h * 0.14f)
            lineTo(w * 0.43f, h * 0.38f)
            lineTo(w * 0.38f, h * 0.32f)
            close()
        }
        drawPath(fold, color = Color(0x47000000))
    }
}

@Composable
fun AlaguWordmark(logoSize: Dp = 30.dp, fontSizeSp: Int = 18) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        AlaguRibbonLogo(modifier = Modifier.size(logoSize))
        Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
            Text(
                text = "ALAGU",
                fontFamily = AlaguSans,
                fontWeight = FontWeight.ExtraBold,
                fontSize = fontSizeSp.sp,
                letterSpacing = (-0.03).sp,
                color = AlaguColors.TextPrimary
            )
            Text(
                text = "CLOUD TV",
                fontFamily = AlaguSans,
                fontWeight = FontWeight.ExtraBold,
                fontSize = fontSizeSp.sp,
                letterSpacing = (-0.03).sp,
                color = AlaguColors.Crimson
            )
        }
    }
}

@Composable
fun HeroBillboard(
    channel: Channel,
    isRecent: Boolean,
    isTv: Boolean,
    onWatchLive: (Channel) -> Unit,
    onOpenGuide: (Channel) -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(if (isTv) 340.dp else 310.dp)
            .background(AlaguColors.PureBlack)
    ) {
        if (channel.logoUrl.isNotBlank()) {
            AsyncImage(
                model = channel.logoUrl,
                contentDescription = channel.name,
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .padding(end = 32.dp, top = 28.dp, bottom = 48.dp)
                    .size(if (isTv) 200.dp else 145.dp)
            )
        }

        // Left-to-right & bottom Netflix vignette
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(Color(0xEE000000), Color(0x99141414), Color(0x33141414))
                    )
                )
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(Color.Transparent, Color(0x88141414), AlaguColors.Obsidian)
                    )
                )
        )

        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(horizontal = if (isTv) 32.dp else 16.dp, vertical = 20.dp)
                .fillMaxWidth(if (isTv) 0.62f else 0.92f),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(4.dp))
                        .background(AlaguColors.Crimson)
                        .padding(horizontal = 8.dp, vertical = 3.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .clip(CircleShape)
                            .background(Color.White)
                    )
                    Text(
                        text = if (isRecent) "RECENTLY WATCHED" else "LIVE NOW",
                        fontFamily = AlaguSans,
                        fontWeight = FontWeight.Bold,
                        fontSize = 10.sp,
                        letterSpacing = 0.08.sp,
                        color = Color.White
                    )
                }
                Text(
                    text = "CH ${channel.channelNumber} • ${channel.countryCode} • ${channel.resolution}",
                    fontFamily = AlaguSans,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 11.sp,
                    color = AlaguColors.SignalGreen
                )
            }

            Text(
                text = channel.name,
                fontFamily = AlaguSans,
                fontWeight = FontWeight.ExtraBold,
                fontSize = if (isTv) 34.sp else 26.sp,
                letterSpacing = (-0.03).sp,
                color = AlaguColors.TextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Text(
                text = "${channel.currentProgram} • ${channel.category}",
                fontFamily = AlaguSans,
                fontSize = 13.sp,
                color = AlaguColors.TextSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.padding(top = 4.dp)) {
                Button(
                    onClick = { onWatchLive(channel) },
                    shape = RoundedCornerShape(4.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color.White,
                        contentColor = Color.Black
                    ),
                    contentPadding = PaddingValues(horizontal = 18.dp, vertical = 10.dp)
                ) {
                    Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Watch Live", fontFamily = AlaguSans, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                }

                Button(
                    onClick = { onOpenGuide(channel) },
                    shape = RoundedCornerShape(4.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0x666D6D6E),
                        contentColor = Color.White
                    ),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp)
                ) {
                    Icon(Icons.Default.Info, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Channel Info", fontFamily = AlaguSans, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                }
            }
        }
    }
}

@Composable
fun ChannelGridCard(
    channel: Channel,
    textSp: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    var focused by remember { mutableStateOf(false) }
    val borderColor = if (focused) Color.White else AlaguColors.BorderSubtle
    val borderWidth = if (focused) 2.dp else 1.dp

    Box(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(16f / 9f)
            .clip(RoundedCornerShape(4.dp))
            .background(AlaguColors.SurfaceCard)
            .border(BorderStroke(borderWidth, borderColor), RoundedCornerShape(4.dp))
            .onFocusChanged { focused = it.isFocused }
            .clickable(onClick = onClick)
    ) {
        if (channel.logoUrl.isNotBlank()) {
            AsyncImage(
                model = channel.logoUrl,
                contentDescription = channel.name,
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp, vertical = 14.dp)
            )
        } else {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(
                    text = channel.name,
                    fontFamily = AlaguSans,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    color = AlaguColors.TextSecondary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(10.dp)
                )
            }
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(Color.Transparent, Color(0x44000000), Color(0xEB000000))
                    )
                )
        )

        // Top-left CH badge
        Text(
            text = "CH ${channel.channelNumber}",
            fontFamily = AlaguSans,
            fontWeight = FontWeight.Bold,
            fontSize = 9.sp,
            color = AlaguColors.TextSecondary,
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(6.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(Color(0xBF000000))
                .padding(horizontal = 5.dp, vertical = 2.dp)
        )

        // Top-right LIVE badge
        Text(
            text = "LIVE",
            fontFamily = AlaguSans,
            fontWeight = FontWeight.Bold,
            fontSize = 9.sp,
            color = Color.White,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(6.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(AlaguColors.Crimson)
                .padding(horizontal = 5.dp, vertical = 2.dp)
        )

        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(start = 8.dp, end = 8.dp, bottom = 7.dp)
        ) {
            Text(
                text = channel.name,
                fontFamily = AlaguSans,
                fontWeight = FontWeight.Bold,
                fontSize = textSp.sp,
                color = AlaguColors.TextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = channel.category,
                fontFamily = AlaguSans,
                fontSize = 11.sp,
                color = AlaguColors.TextSecondary,
                maxLines = 1
            )
        }

        // 3px Crimson EPG progress bar
        Box(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .fillMaxWidth()
                .height(3.dp)
                .background(Color(0x28FFFFFF))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .fillMaxWidth(channel.programProgressPercent / 100f)
                    .background(AlaguColors.Crimson)
            )
        }
    }
}

@Composable
fun Top10RecentCard(
    rank: Int,
    channel: Channel,
    onClick: () -> Unit
) {
    var focused by remember { mutableStateOf(false) }

    Row(
        verticalAlignment = Alignment.Bottom,
        modifier = Modifier
            .width(168.dp)
            .height(172.dp)
            .onFocusChanged { focused = it.isFocused }
            .clickable(onClick = onClick)
    ) {
        Box(
            modifier = Modifier
                .width(56.dp)
                .fillMaxHeight(),
            contentAlignment = Alignment.BottomStart
        ) {
            // Hollow outlined rank number
            Text(
                text = rank.toString(),
                style = TextStyle(
                    fontFamily = AlaguDisplay,
                    fontSize = 112.sp,
                    color = Color(0xFF595959),
                    drawStyle = Stroke(width = 4f)
                ),
                maxLines = 1
            )
            Text(
                text = rank.toString(),
                style = TextStyle(
                    fontFamily = AlaguDisplay,
                    fontSize = 112.sp,
                    color = AlaguColors.PureBlack
                ),
                maxLines = 1
            )
        }

        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .clip(RoundedCornerShape(4.dp))
                .background(AlaguColors.SurfaceElevated)
                .border(
                    BorderStroke(if (focused) 2.dp else 1.dp, if (focused) Color.White else AlaguColors.BorderSubtle),
                    RoundedCornerShape(4.dp)
                )
        ) {
            if (channel.logoUrl.isNotBlank()) {
                AsyncImage(
                    model = channel.logoUrl,
                    contentDescription = channel.name,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(12.dp)
                )
            }
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(Color.Transparent, Color(0xE6000000))
                        )
                    )
            )
            Text(
                text = channel.name,
                fontFamily = AlaguSans,
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp,
                color = Color.White,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(8.dp)
            )
        }
    }
}
