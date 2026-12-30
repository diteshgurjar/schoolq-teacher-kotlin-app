package com.educore.teacher.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.educore.teacher.ui.theme.LocalGuruColors

/**
 * GuruTrack Deep Navy Header matching the reference screens cleanly across edge-to-edge devices.
 */
@Composable
fun GuruTopHeader(
    title: String,
    subtitle: String? = null,
    showBack: Boolean = false,
    onBack: () -> Unit = {},
    unreadAlerts: Int = 0,
    onNotificationsClick: (() -> Unit)? = null,
    trailingContent: (@Composable RowScope.() -> Unit)? = null,
    bottomContent: (@Composable ColumnScope.() -> Unit)? = null
) {
    val g = LocalGuruColors.current
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                Brush.verticalGradient(
                    listOf(g.headerGradientStart, g.headerGradientEnd)
                )
            )
            .statusBarsPadding()
            .padding(horizontal = 14.dp, vertical = 12.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (showBack) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.size(36.dp)
                    ) {
                        Icon(
                            Icons.AutoMirrored.Outlined.ArrowBack,
                            contentDescription = "Back",
                            tint = Color.White,
                            modifier = Modifier.size(21.dp)
                        )
                    }
                    Spacer(Modifier.width(6.dp))
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        color = Color.White,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (!subtitle.isNullOrBlank()) {
                        Text(
                            text = subtitle,
                            color = Color.White.copy(alpha = 0.82f),
                            fontSize = 12.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                if (trailingContent != null) {
                    Row(verticalAlignment = Alignment.CenterVertically, content = trailingContent)
                }
                if (onNotificationsClick != null) {
                    IconButton(onClick = onNotificationsClick, modifier = Modifier.size(38.dp)) {
                        BadgedBox(
                            badge = {
                                if (unreadAlerts > 0) {
                                    Badge(containerColor = Color(0xFFEF4444)) {
                                        Text(if (unreadAlerts > 9) "9+" else "$unreadAlerts", fontSize = 9.sp, color = Color.White)
                                    }
                                }
                            }
                        ) {
                            Icon(
                                Icons.Outlined.Notifications,
                                contentDescription = "Notifications",
                                tint = Color.White,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                }
            }
            if (bottomContent != null) {
                Spacer(Modifier.height(10.dp))
                bottomContent()
            }
        }
    }
}

@Composable
fun GuruCard(
    modifier: Modifier = Modifier,
    containerColor: Color = MaterialTheme.colorScheme.surface,
    borderColor: Color = LocalGuruColors.current.cardBorder,
    padding: Dp = 14.dp,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val shape = RoundedCornerShape(14.dp)
    val border = BorderStroke(1.dp, borderColor)
    val colors = CardDefaults.cardColors(containerColor = containerColor)
    val elev = CardDefaults.cardElevation(defaultElevation = 1.dp)
    if (onClick != null) {
        Card(onClick = onClick, modifier = modifier, shape = shape, border = border, colors = colors, elevation = elev) {
            Column(modifier = Modifier.padding(padding), content = content)
        }
    } else {
        Card(modifier = modifier, shape = shape, border = border, colors = colors, elevation = elev) {
            Column(modifier = Modifier.padding(padding), content = content)
        }
    }
}

@Composable
fun GuruPillBadge(
    label: String,
    fgColor: Color,
    bgColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        color = bgColor,
        shape = RoundedCornerShape(6.dp)
    ) {
        Text(
            text = label,
            color = fgColor,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
        )
    }
}

@Composable
fun GuruSegmentedTabs(
    tabs: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val g = LocalGuruColors.current
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        color = g.mutedTileBg,
        border = BorderStroke(1.dp, g.cardBorder)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            tabs.forEachIndexed { idx, label ->
                val selected = idx == selectedIndex
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(9.dp))
                        .clickable { onSelect(idx) },
                    shape = RoundedCornerShape(9.dp),
                    color = if (selected) MaterialTheme.colorScheme.surface else Color.Transparent,
                    shadowElevation = if (selected) 1.dp else 0.dp
                ) {
                    Text(
                        text = label,
                        modifier = Modifier.padding(vertical = 8.dp, horizontal = 6.dp),
                        textAlign = TextAlign.Center,
                        fontSize = 12.5.sp,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                        color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
fun GuruDashboardTile(
    title: String,
    icon: ImageVector,
    iconTint: Color,
    badgeCount: Int = 0,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val g = LocalGuruColors.current
    GuruCard(
        modifier = modifier,
        padding = 12.dp,
        onClick = onClick
    ) {
        Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(vertical = 4.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(iconTint.copy(alpha = 0.10f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(icon, contentDescription = title, tint = iconTint, modifier = Modifier.size(24.dp))
                }
                Spacer(Modifier.height(8.dp))
                Text(
                    text = title,
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            if (badgeCount > 0) {
                Surface(
                    shape = CircleShape,
                    color = g.absentFg,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .size(20.dp)
                ) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                        Text("$badgeCount", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

private object TeacherAvatarCache {
    private val cache = android.util.LruCache<String, android.graphics.Bitmap>(48)
    fun get(url: String): android.graphics.Bitmap? = cache.get(url)
    fun put(url: String, bmp: android.graphics.Bitmap) { cache.put(url, bmp) }
}

@Composable
fun rememberTeacherRemoteBitmap(photoUrl: String?): ImageBitmap? {
    val raw = photoUrl?.trim()?.replace("\\", "/").orEmpty()
    if (raw.isBlank() || raw.equals("null", ignoreCase = true)) return null
    if (raw.startsWith("data:image", ignoreCase = true)) {
        val commaIdx = raw.indexOf(',')
        if (commaIdx > 0) {
            return remember(raw) {
                runCatching {
                    val b64 = raw.substring(commaIdx + 1)
                    val decoded = android.util.Base64.decode(b64, android.util.Base64.DEFAULT)
                    android.graphics.BitmapFactory.decodeByteArray(decoded, 0, decoded.size)?.asImageBitmap()
                }.getOrNull()
            }
        }
        return null
    }
    val normalized = when {
        raw.startsWith("https://") -> raw
        raw.startsWith("http://") -> if (raw.contains("onrender.com")) raw.replaceFirst("http://", "https://") else raw
        raw.startsWith("/") -> "https://schoolq-erp-api.onrender.com$raw"
        else -> "https://schoolq-erp-api.onrender.com/$raw"
    }.replace(" ", "%20")
    val context = LocalContext.current
    var bitmap by remember(normalized) {
        mutableStateOf(TeacherAvatarCache.get(normalized)?.asImageBitmap())
    }
    LaunchedEffect(normalized) {
        if (bitmap == null) {
            val loaded = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                runCatching {
                    val cacheDir = java.io.File(context.cacheDir, "img_cache").apply { mkdirs() }
                    val key = java.security.MessageDigest.getInstance("SHA-256")
                        .digest(normalized.toByteArray())
                        .joinToString("") { "%02x".format(it) }
                    val diskFile = java.io.File(cacheDir, "$key.img")
                    var bytes: ByteArray? = if (diskFile.exists() && diskFile.length() > 0L) {
                        diskFile.readBytes()
                    } else null
                    var downloadedNow = false
                    if (bytes == null) {
                        val conn = (java.net.URL(normalized).openConnection() as java.net.HttpURLConnection).apply {
                            connectTimeout = 8000
                            readTimeout = 8000
                            instanceFollowRedirects = true
                        }
                        if (conn.responseCode in 200..299) {
                            bytes = conn.inputStream.use { it.readBytes() }
                            downloadedNow = true
                        }
                    }
                    val rawImg = bytes ?: return@runCatching null
                    val bounds = android.graphics.BitmapFactory.Options().apply { inJustDecodeBounds = true }
                    android.graphics.BitmapFactory.decodeByteArray(rawImg, 0, rawImg.size, bounds)
                    if (bounds.outWidth <= 0 || bounds.outHeight <= 0) {
                        if (diskFile.exists()) diskFile.delete()
                        return@runCatching null
                    }
                    var sample = 1
                    while (bounds.outWidth / sample > 512 || bounds.outHeight / sample > 512) {
                        sample *= 2
                    }
                    val opts = android.graphics.BitmapFactory.Options().apply { inSampleSize = sample }
                    val decoded = android.graphics.BitmapFactory.decodeByteArray(rawImg, 0, rawImg.size, opts)
                    if (decoded != null && downloadedNow) {
                        diskFile.writeBytes(rawImg)
                    }
                    decoded
                }.getOrNull()
            }
            if (loaded != null) {
                TeacherAvatarCache.put(normalized, loaded)
                bitmap = loaded.asImageBitmap()
            }
        }
    }
    return bitmap
}

@Composable
fun GuruInitialsAvatar(
    name: String,
    size: Dp = 48.dp,
    containerColor: Color = MaterialTheme.colorScheme.primary.copy(alpha = 0.13f),
    contentColor: Color = MaterialTheme.colorScheme.primary,
    photoUrl: String? = null
) {
    val initials = name.trim()
        .split(Regex("\\s+"))
        .filter { it.isNotBlank() && !it.endsWith(".") }
        .take(2)
        .joinToString("") { it.first().uppercaseChar().toString() }
        .ifBlank { "T" }
    val remoteBmp = rememberTeacherRemoteBitmap(photoUrl)

    Surface(
        modifier = Modifier.size(size),
        shape = CircleShape,
        color = containerColor,
        border = BorderStroke(1.5.dp, contentColor.copy(alpha = 0.25f))
    ) {
        if (remoteBmp != null) {
            androidx.compose.foundation.Image(
                bitmap = remoteBmp,
                contentDescription = name,
                contentScale = androidx.compose.ui.layout.ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                Text(
                    text = initials,
                    color = contentColor,
                    fontWeight = FontWeight.Bold,
                    fontSize = (size.value * 0.36f).sp
                )
            }
        }
    }
}
