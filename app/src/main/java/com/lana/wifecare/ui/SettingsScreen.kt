package com.lana.wifecare.ui

import android.Manifest
import android.content.Intent
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.lana.wifecare.notification.NotificationHelper
import com.lana.wifecare.notification.ReminderScheduler
import com.lana.wifecare.theme.DividerColor
import com.lana.wifecare.theme.RedAlert
import com.lana.wifecare.theme.RosePrimary
import com.lana.wifecare.theme.WifeCareTheme
import com.lana.wifecare.ui.components.ConfirmDeleteDialog
import com.lana.wifecare.viewmodel.SettingsViewModel
import com.lana.wifecare.viewmodel.ThemeMode

@Composable
fun SettingsScreen(
    onThemeChanged: (ThemeMode) -> Unit,
    onDataChanged: () -> Unit,
    onSecureFlagChanged: (Boolean) -> Unit = {},
    settingsViewModel: SettingsViewModel = viewModel()
) {
    val context = LocalContext.current
    val notificationsEnabled by settingsViewModel.notificationsEnabled.collectAsStateWithLifecycle()
    val themeMode by settingsViewModel.themeMode.collectAsStateWithLifecycle()
    val appLockEnabled by settingsViewModel.appLockEnabled.collectAsStateWithLifecycle()
    val lockTimeoutSeconds by settingsViewModel.lockTimeoutSeconds.collectAsStateWithLifecycle()
    val flagSecureEnabled by settingsViewModel.flagSecureEnabled.collectAsStateWithLifecycle()

    var showImportDialog by remember { mutableStateOf(false) }
    var importJsonText by rememberSaveable { mutableStateOf("") }
    var pendingExportJson by remember { mutableStateOf("") }
    var showClearConfirm by remember { mutableStateOf(false) }
    var showNotificationPermissionHelp by remember { mutableStateOf(false) }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        settingsViewModel.setNotificationsEnabled(granted)
        if (!granted) {
            showNotificationPermissionHelp = true
        }
    }

    val exportDocumentLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri != null && pendingExportJson.isNotBlank()) {
            val ok = runCatching {
                context.contentResolver.openOutputStream(uri)?.use { it.write(pendingExportJson.toByteArray(Charsets.UTF_8)) } != null
            }.getOrDefault(false)
            Toast.makeText(context, if (ok) "Đã xuất bản sao lưu JSON" else "Không thể lưu tệp", Toast.LENGTH_SHORT).show()
        }
    }

    val importDocumentLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            val rawJson = runCatching {
                context.contentResolver.openInputStream(uri)?.bufferedReader(Charsets.UTF_8)?.use { it.readText() }.orEmpty()
            }.getOrDefault("")
            settingsViewModel.importBackup(rawJson) { ok ->
                if (ok) onDataChanged()
                Toast.makeText(context, if (ok) "Đã khôi phục dữ liệu" else "Tệp backup không hợp lệ", Toast.LENGTH_SHORT).show()
            }
        }
    }

    if (showClearConfirm) {
        ConfirmDeleteDialog(
            title = "Xóa toàn bộ dữ liệu?",
            message = "Tất cả hồ sơ vợ, chu kỳ, kỷ niệm, nhiệm vụ và wishlist sẽ bị xóa vĩnh viễn.",
            onConfirm = {
                settingsViewModel.clearAllData {
                    onDataChanged()
                }
                Toast.makeText(context, "Đã xóa toàn bộ dữ liệu!", Toast.LENGTH_SHORT).show()
            },
            onDismiss = { showClearConfirm = false }
        )
    }

    if (showImportDialog) {
        AlertDialog(
            onDismissRequest = { showImportDialog = false },
            title = { Text("Khôi phục dữ liệu (JSON)", fontWeight = FontWeight.Bold) },
            text = {
                OutlinedTextField(
                    value = importJsonText,
                    onValueChange = { importJsonText = it },
                    label = { Text("Dán nội dung JSON backup") },
                    maxLines = 8,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        settingsViewModel.importBackup(importJsonText) { ok ->
                            if (ok) {
                                onDataChanged()
                            }
                        }
                        showImportDialog = false
                        Toast.makeText(context, "Đang khôi phục dữ liệu...", Toast.LENGTH_SHORT).show()
                    },
                    enabled = importJsonText.isNotBlank(),
                    colors = ButtonDefaults.buttonColors(containerColor = RosePrimary)
                ) {
                    Text("Khôi phục")
                }
            },
            dismissButton = {
                TextButton(onClick = { showImportDialog = false }) { Text("Hủy") }
            }
        )
    }

    if (showNotificationPermissionHelp) {
        AlertDialog(
            onDismissRequest = { showNotificationPermissionHelp = false },
            title = { Text("Thông báo đang bị tắt", fontWeight = FontWeight.Bold) },
            text = { Text("Lana cần quyền thông báo để cảnh báo kỷ niệm. Hãy bật quyền trong phần Cài đặt ứng dụng; chúng tôi sẽ không hỏi lại tự động.") },
            confirmButton = {
                Button(
                    onClick = {
                        showNotificationPermissionHelp = false
                        NotificationHelper.openNotificationSettings(context)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = RosePrimary)
                ) { Text("Mở cài đặt") }
            },
            dismissButton = {
                TextButton(onClick = { showNotificationPermissionHelp = false }) { Text("Để sau") }
            }
        )
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier.fillMaxWidth(),
                shadowElevation = 2.dp
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("🔔 Nhắc nhở & Thông báo", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Nhắc ngày kỷ niệm", fontWeight = FontWeight.Medium, fontSize = 14.sp)
                            Text(
                                "Tự động nhắc trước các dịp quan trọng",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = notificationsEnabled,
                            onCheckedChange = { checked ->
                                if (checked && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                    notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                } else {
                                    settingsViewModel.setNotificationsEnabled(checked)
                                }
                            },
                            colors = SwitchDefaults.colors(checkedTrackColor = RosePrimary)
                        )
                    }
                }
            }
        }

        item {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier.fillMaxWidth(),
                shadowElevation = 2.dp
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("🎨 Giao diện", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    Spacer(modifier = Modifier.height(6.dp))
                    ThemeMode.entries.forEach { mode ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    settingsViewModel.setThemeMode(mode)
                                    onThemeChanged(mode)
                                }
                                .padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = themeMode == mode,
                                onClick = {
                                    settingsViewModel.setThemeMode(mode)
                                    onThemeChanged(mode)
                                },
                                colors = RadioButtonDefaults.colors(selectedColor = RosePrimary)
                            )
                            Text(mode.label, fontSize = 14.sp)
                        }
                    }
                }
            }
        }

        item {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier.fillMaxWidth(),
                shadowElevation = 2.dp
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("🔐 Riêng tư", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Khóa ứng dụng", fontWeight = FontWeight.Medium, fontSize = 14.sp)
                            Text("Sinh trắc học hoặc PIN thiết bị", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Switch(
                            checked = appLockEnabled,
                            onCheckedChange = settingsViewModel::setAppLockEnabled,
                            colors = SwitchDefaults.colors(checkedTrackColor = RosePrimary)
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text("Khóa lại sau", fontWeight = FontWeight.Medium, fontSize = 13.sp)
                    listOf(0 to "Ngay lập tức", 30 to "30 giây", 60 to "1 phút", 300 to "5 phút").forEach { (seconds, label) ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { settingsViewModel.setLockTimeoutSeconds(seconds) }
                                .padding(vertical = 2.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = lockTimeoutSeconds == seconds,
                                onClick = { settingsViewModel.setLockTimeoutSeconds(seconds) },
                                colors = RadioButtonDefaults.colors(selectedColor = RosePrimary)
                            )
                            Text(label, fontSize = 13.sp)
                        }
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Ẩn nội dung khỏi ảnh chụp/Recents", fontWeight = FontWeight.Medium, fontSize = 14.sp)
                            Text("Bật cờ FLAG_SECURE cho cửa sổ Lana", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Switch(
                            checked = flagSecureEnabled,
                            onCheckedChange = { checked -> settingsViewModel.setFlagSecureEnabled(checked); onSecureFlagChanged(checked) },
                            colors = SwitchDefaults.colors(checkedTrackColor = RosePrimary)
                        )
                    }
                }
            }
        }

        item {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier.fillMaxWidth(),
                shadowElevation = 2.dp
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("💾 Sao lưu & Khôi phục", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    Spacer(modifier = Modifier.height(10.dp))
                    Button(
                        onClick = {
                            settingsViewModel.exportBackup { json ->
                                pendingExportJson = json
                                exportDocumentLauncher.launch("lana-backup-${System.currentTimeMillis()}.json")
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = RosePrimary),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Xuất bản sao lưu (JSON)")
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedButton(
                        onClick = { importDocumentLauncher.launch(arrayOf("application/json", "text/json", "text/plain")) },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Nhập file JSON bằng SAF")
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedButton(
                        onClick = { showImportDialog = true },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Dán JSON để khôi phục")
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedButton(
                        onClick = { showClearConfirm = true },
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = RedAlert),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Xóa toàn bộ dữ liệu")
                    }
                }
            }
        }

        item {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier.fillMaxWidth(),
                shadowElevation = 2.dp
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("ℹ️ Thông tin ứng dụng", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    Spacer(modifier = Modifier.height(8.dp))
                    HorizontalDivider(color = DividerColor)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Lana – Trợ Thủ Yêu Vợ", fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                    Text("Phiên bản: 1.0.0", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(
                        "Dữ liệu được lưu trữ an toàn và mã hóa hoàn toàn offline trên thiết bị của bạn.",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        item {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier.fillMaxWidth(),
                shadowElevation = 2.dp
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Kiểm tra nhắc nhở", fontWeight = FontWeight.Medium, fontSize = 14.sp)
                    Spacer(modifier = Modifier.height(4.dp))
                    val permissionStatus = if (NotificationHelper.hasNotificationPermission(context)) "Đã cấp" else "Bị từ chối"
                    val channelStatus = if (NotificationHelper.isChannelEnabled(context)) "Đang bật" else "Đang tắt"
                    val exactStatus = if (ReminderScheduler.hasExactAlarmPermission(context)) "Được phép" else "Chưa được phép"
                    Text("Quyền thông báo: $permissionStatus • Kênh: $channelStatus", fontSize = 12.sp)
                    Text("Báo đúng giờ: $exactStatus", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(onClick = {
                            if (NotificationHelper.hasNotificationPermission(context)) NotificationHelper.sendTestNotification(context)
                            else showNotificationPermissionHelp = true
                        }) { Text("Gửi thử") }
                        OutlinedButton(onClick = { NotificationHelper.openNotificationSettings(context) }) { Text("Quyền") }
                        OutlinedButton(onClick = { NotificationHelper.openExactAlarmSettings(context) }) { Text("Giờ đúng") }
                        OutlinedButton(onClick = { NotificationHelper.openBatteryOptimizationSettings(context) }) { Text("Pin") }
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        "Nếu máy Xiaomi/Samsung/Huawei/OPPO/vivo tự tắt ứng dụng: hãy tắt tối ưu pin cho Lana, cho phép tự khởi động và chạy nền.",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun SettingsScreenPreview() {
    WifeCareTheme {
        Surface(color = MaterialTheme.colorScheme.background) {
            Text("Lana Settings Preview", modifier = Modifier.padding(16.dp))
        }
    }
}
