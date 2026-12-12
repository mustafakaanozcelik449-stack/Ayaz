package com.example.game.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.InstallMobile
import androidx.compose.material.icons.rounded.SecurityUpdateGood
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.BuildConfig
import com.example.R
import com.example.game.update.AppUpdateStatus
import com.example.game.update.AppUpdateUiState
import com.example.game.update.AppUpdater

@Composable
fun UpdatePromptDialog(
    updateState: AppUpdateUiState,
    onStartDownload: () -> Unit,
    onOpenInstallPermission: () -> Unit,
    onLaunchInstall: () -> Unit,
    onRetryCheck: () -> Unit,
    onDismissLater: () -> Unit,
    onSkipRelease: () -> Unit
) {
    if (!updateState.visible) return

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.62f))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = {
                    if (updateState.status != AppUpdateStatus.DOWNLOADING) {
                        onDismissLater()
                    }
                }
            ),
        contentAlignment = Alignment.Center
    ) {
        AnimatedVisibility(
            visible = updateState.visible,
            enter = fadeIn() + scaleIn(initialScale = 0.94f),
            exit = fadeOut() + scaleOut(targetScale = 0.94f)
        ) {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = Color(0xFF0E1B24),
                tonalElevation = 8.dp,
                modifier = Modifier
                    .padding(horizontal = 24.dp, vertical = 16.dp)
                    .fillMaxWidth(0.92f)
                    .widthIn(max = 520.dp)
                    .border(
                        width = 1.2.dp,
                        color = Color(0xFF2ED8B6).copy(alpha = 0.45f),
                        shape = RoundedCornerShape(22.dp)
                    )
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {}
                    )
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    // Gradient Header
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.horizontalGradient(
                                    listOf(Color(0xFF0D4E59), Color(0xFF176B4E))
                                )
                            )
                            .padding(horizontal = 18.dp, vertical = 14.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(CircleShape)
                                        .background(Color.White.copy(alpha = 0.16f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = when (updateState.status) {
                                            AppUpdateStatus.UP_TO_DATE -> Icons.Rounded.CheckCircle
                                            AppUpdateStatus.ERROR -> Icons.Rounded.ErrorOutline
                                            AppUpdateStatus.NEEDS_INSTALL_PERMISSION -> Icons.Rounded.SecurityUpdateGood
                                            AppUpdateStatus.READY_TO_INSTALL -> Icons.Rounded.InstallMobile
                                            else -> Icons.Rounded.SystemUpdate
                                        },
                                        contentDescription = "Güncelleme",
                                        tint = Color(0xFF80F7D6),
                                        modifier = Modifier.size(24.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text(
                                        text = when (updateState.status) {
                                            AppUpdateStatus.UP_TO_DATE -> "Oyun Güncel"
                                            AppUpdateStatus.ERROR -> "Güncelleme Hatası"
                                            AppUpdateStatus.CHECKING -> "Sürüm Kontrol Ediliyor"
                                            else -> stringResource(R.string.update_title)
                                        },
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 16.sp
                                    )
                                    val sub = updateState.release?.let { rel ->
                                        "Sürüm v${rel.versionName} • ${AppUpdater.formatBytesMb(rel.apkSizeBytes)}"
                                    } ?: "Mevcut Sürüm: v${BuildConfig.VERSION_NAME} (#${BuildConfig.VERSION_CODE})"
                                    Text(
                                        text = sub,
                                        color = Color.White.copy(alpha = 0.80f),
                                        fontSize = 12.sp
                                    )
                                }
                            }
                            if (updateState.status != AppUpdateStatus.DOWNLOADING) {
                                IconButton(
                                    onClick = onDismissLater,
                                    modifier = Modifier.testTag("update_close_btn")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Close,
                                        contentDescription = "Kapat",
                                        tint = Color.White
                                    )
                                }
                            }
                        }
                    }

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        when (updateState.status) {
                            AppUpdateStatus.CHECKING -> {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                                    modifier = Modifier.padding(vertical = 8.dp)
                                ) {
                                    CircularProgressIndicator(
                                        color = Color(0xFF2ED8B6),
                                        modifier = Modifier.size(28.dp),
                                        strokeWidth = 3.dp
                                    )
                                    Text(
                                        text = "Yeni sürüm bilgisi alınıyor, lütfen bekleyin...",
                                        color = Color.White.copy(alpha = 0.90f),
                                        fontSize = 14.sp
                                    )
                                }
                            }

                            AppUpdateStatus.AVAILABLE -> {
                                val release = updateState.release
                                Text(
                                    text = "Oyunun yeni sürümü hazır! Tarayıcıya gitmeden doğrudan oyun içinden indirip yükleyebilirsin. İlerleme ve kayıtların korunur.",
                                    color = Color.White.copy(alpha = 0.92f),
                                    fontSize = 13.5.sp,
                                    lineHeight = 19.sp
                                )
                                if (release != null) {
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = Color(0xFF152834),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .heightIn(max = 120.dp)
                                    ) {
                                        Column(
                                            modifier = Modifier
                                                .verticalScroll(rememberScrollState())
                                                .padding(12.dp)
                                        ) {
                                            Text(
                                                text = release.title,
                                                color = Color(0xFF7BEBD0),
                                                fontWeight = FontWeight.SemiBold,
                                                fontSize = 13.sp
                                            )
                                            Spacer(modifier = Modifier.height(4.dp))
                                            Text(
                                                text = release.releaseNotes,
                                                color = Color.White.copy(alpha = 0.78f),
                                                fontSize = 12.sp,
                                                lineHeight = 17.sp
                                            )
                                        }
                                    }
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    OutlinedButton(
                                        onClick = onDismissLater,
                                        modifier = Modifier
                                            .weight(1f)
                                            .heightIn(min = 48.dp)
                                            .testTag("update_later_btn"),
                                        colors = ButtonDefaults.outlinedButtonColors(
                                            contentColor = Color.White.copy(alpha = 0.88f)
                                        )
                                    ) {
                                        Text(stringResource(R.string.update_action_later))
                                    }
                                    Button(
                                        onClick = onStartDownload,
                                        modifier = Modifier
                                            .weight(1.25f)
                                            .heightIn(min = 48.dp)
                                            .testTag("update_now_btn"),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = Color(0xFF1BB88B),
                                            contentColor = Color(0xFF042219)
                                        )
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Download,
                                            contentDescription = null,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = stringResource(R.string.update_action_now),
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }

                                Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.CenterEnd) {
                                    TextButton(
                                        onClick = onSkipRelease,
                                        modifier = Modifier.testTag("update_skip_btn")
                                    ) {
                                        Text(
                                            text = stringResource(R.string.update_action_skip),
                                            color = Color.White.copy(alpha = 0.58f),
                                            fontSize = 12.sp
                                        )
                                    }
                                }
                            }

                            AppUpdateStatus.DOWNLOADING -> {
                                val pct = (updateState.progress * 100f).toInt().coerceIn(0, 100)
                                Text(
                                    text = "Güncelleme paket indiriliyor (%$pct)...",
                                    color = Color.White,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 14.sp
                                )
                                LinearProgressIndicator(
                                    progress = { updateState.progress.coerceIn(0f, 1f) },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(10.dp)
                                        .clip(RoundedCornerShape(6.dp)),
                                    color = Color(0xFF2ED8B6),
                                    trackColor = Color(0xFF1D3542)
                                )
                                Text(
                                    text = "${AppUpdater.formatBytesMb(updateState.downloadedBytes)} / ${AppUpdater.formatBytesMb(updateState.totalBytes)}",
                                    color = Color.White.copy(alpha = 0.78f),
                                    fontSize = 12.sp
                                )
                            }

                            AppUpdateStatus.NEEDS_INSTALL_PERMISSION -> {
                                Text(
                                    text = "APK dosyası indirildi! Kurulumu başlatmak için telefon ayarlarından \"Bu kaynaktan izin ver\" seçeneğini açın; oyuna döndüğünüzde yükleme ekranı otomatik açılacak.",
                                    color = Color.White.copy(alpha = 0.92f),
                                    fontSize = 13.5.sp,
                                    lineHeight = 19.sp
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    OutlinedButton(
                                        onClick = onDismissLater,
                                        modifier = Modifier
                                            .weight(1f)
                                            .heightIn(min = 48.dp)
                                    ) {
                                        Text("Kapat", color = Color.White)
                                    }
                                    Button(
                                        onClick = onOpenInstallPermission,
                                        modifier = Modifier
                                            .weight(1.4f)
                                            .heightIn(min = 48.dp)
                                            .testTag("update_permission_btn"),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = Color(0xFFFFB74D),
                                            contentColor = Color(0xFF231600)
                                        )
                                    ) {
                                        Text(
                                            text = stringResource(R.string.update_action_allow_install),
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }

                            AppUpdateStatus.READY_TO_INSTALL -> {
                                Text(
                                    text = "Güncelleme dosyası hazır. Aşağıdaki butona dokunarak yeni sürümü mevcut oyunun üzerine kurabilirsiniz.",
                                    color = Color.White.copy(alpha = 0.92f),
                                    fontSize = 13.5.sp,
                                    lineHeight = 19.sp
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    OutlinedButton(
                                        onClick = onDismissLater,
                                        modifier = Modifier
                                            .weight(1f)
                                            .heightIn(min = 48.dp)
                                    ) {
                                        Text("Kapat", color = Color.White)
                                    }
                                    Button(
                                        onClick = onLaunchInstall,
                                        modifier = Modifier
                                            .weight(1.3f)
                                            .heightIn(min = 48.dp)
                                            .testTag("update_install_btn"),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = Color(0xFF1BB88B),
                                            contentColor = Color(0xFF042219)
                                        )
                                    ) {
                                        Text(
                                            text = stringResource(R.string.update_action_install_ready),
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }

                            AppUpdateStatus.UP_TO_DATE -> {
                                Text(
                                    text = "Oyununuz şu anda en güncel sürümde (v${BuildConfig.VERSION_NAME}). Yeni bir sürüm yayınlandığında açılışta otomatik bildirilecektir.",
                                    color = Color.White.copy(alpha = 0.92f),
                                    fontSize = 13.5.sp,
                                    lineHeight = 19.sp
                                )
                                Button(
                                    onClick = onDismissLater,
                                    modifier = Modifier
                                        .align(Alignment.End)
                                        .heightIn(min = 48.dp)
                                        .testTag("update_ok_btn"),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = MaterialTheme.colorScheme.primary
                                    )
                                ) {
                                    Text("Tamam", fontWeight = FontWeight.Bold)
                                }
                            }

                            AppUpdateStatus.ERROR -> {
                                Text(
                                    text = updateState.errorMessage ?: "Güncelleme kontrolü sırasında bağlantı kurulamadı.",
                                    color = Color(0xFFFFB4AB),
                                    fontSize = 13.5.sp,
                                    lineHeight = 19.sp
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    OutlinedButton(
                                        onClick = onDismissLater,
                                        modifier = Modifier
                                            .weight(1f)
                                            .heightIn(min = 48.dp)
                                    ) {
                                        Text("Kapat", color = Color.White)
                                    }
                                    Button(
                                        onClick = onRetryCheck,
                                        modifier = Modifier
                                            .weight(1.2f)
                                            .heightIn(min = 48.dp)
                                            .testTag("update_retry_btn")
                                    ) {
                                        Text("Tekrar Dene", fontWeight = FontWeight.Bold)
                                    }
                                }
                            }

                            AppUpdateStatus.IDLE -> Unit
                        }
                    }
                }
            }
        }
    }
}
