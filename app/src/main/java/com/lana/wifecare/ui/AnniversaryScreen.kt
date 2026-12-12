package com.lana.wifecare.ui

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.Base64
import java.io.ByteArrayOutputStream
import java.time.LocalDate
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.lana.wifecare.data.*
import com.lana.wifecare.theme.*
import com.lana.wifecare.ui.components.ConfirmDeleteDialog
import com.lana.wifecare.ui.components.DatePickerField
import com.lana.wifecare.ui.components.EmptyStateCard
import com.lana.wifecare.ui.components.LanaGroupedCard
import com.lana.wifecare.ui.components.LanaHeroSurface
import com.lana.wifecare.ui.components.LanaSectionHeader
import com.lana.wifecare.utils.DateUtils
import com.lana.wifecare.viewmodel.AnniversaryViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AnniversaryScreen(
    profile: WifeProfile,
    viewModel: AnniversaryViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    val anniversaries = uiState.anniversaries
    val gifts = uiState.gifts
    val diaryEntries = uiState.diaryEntries

    var showAddDialog by remember { mutableStateOf(false) }
    var showAddGiftDialog by remember { mutableStateOf(false) }
    var showAddDiaryDialog by remember { mutableStateOf(false) }
    var anniversaryPendingDelete by remember { mutableStateOf<AnniversaryItem?>(null) }

    anniversaryPendingDelete?.let { pending ->
        ConfirmDeleteDialog(
            title = "Xóa ngày kỷ niệm?",
            message = "Bạn có chắc muốn xóa \"${pending.title}\" khỏi danh sách kỷ niệm?",
            onConfirm = { viewModel.deleteAnniversary(pending.id) },
            onDismiss = { anniversaryPendingDelete = null }
        )
    }

    val weddingAnniversary = anniversaries.find {
        it.title.contains("Cưới", ignoreCase = true) || it.date == profile.weddingDate
    }

    // Add Anniversary Dialog
    if (showAddDialog) {
        var aTitle by rememberSaveable { mutableStateOf("") }
        var aDate by rememberSaveable { mutableStateOf("") }
        var aCat by rememberSaveable { mutableStateOf("Kỷ niệm") }
        var aGift by rememberSaveable { mutableStateOf("") }
        var aNote by rememberSaveable { mutableStateOf("") }
        var aReminderDays by rememberSaveable { mutableStateOf("7") }

        val isDateError = aDate.isNotBlank() && !DateUtils.isValidDate(aDate)
        val canSaveAnniversary = aTitle.isNotBlank() && DateUtils.isValidDate(aDate)

        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = { Text("Thêm Ngày Kỷ Niệm", fontWeight = FontWeight.Bold) },
            text = {
                Column {
                    OutlinedTextField(
                        value = aTitle,
                        onValueChange = { aTitle = it },
                        label = { Text("Tên dịp kỷ niệm") },
                        placeholder = { Text("Nhập tên dịp kỷ niệm") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    DatePickerField(
                        value = aDate,
                        onValueChange = { aDate = it },
                        label = "Ngày (yyyy-MM-dd)",
                        placeholder = "Chọn ngày",
                        isError = isDateError,
                        supportingText = "Định dạng hợp lệ: yyyy-MM-dd"
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = aCat,
                        onValueChange = { aCat = it },
                        label = { Text("Phân loại") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = aGift,
                        onValueChange = { aGift = it },
                        label = { Text("Gợi ý quà tặng / Kế hoạch") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = aReminderDays,
                        onValueChange = { value -> if (value.all { it.isDigit() }) aReminderDays = value },
                        label = { Text("Nhắc quà trước (ngày)") },
                        supportingText = { Text("0–365 ngày") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (canSaveAnniversary) {
                            viewModel.addAnniversary(aTitle.trim(), aDate.trim(), aCat.trim(), aGift.trim(), aNote.trim(), aReminderDays.toIntOrNull()?.coerceIn(0, 365) ?: 7)
                            showAddDialog = false
                        }
                    },
                    enabled = canSaveAnniversary,
                    colors = ButtonDefaults.buttonColors(containerColor = RosePrimary)
                ) {
                    Text("Lưu ngày")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddDialog = false }) { Text("Hủy") }
            }
        )
    }

    // Add Gift Record Dialog
    if (showAddGiftDialog) {
        var gOccasion by rememberSaveable { mutableStateOf("") }
        var gName by rememberSaveable { mutableStateOf("") }
        var gYear by rememberSaveable { mutableStateOf(LocalDate.now().year.toString()) }
        var gReaction by rememberSaveable { mutableStateOf("") }

        AlertDialog(
            onDismissRequest = { showAddGiftDialog = false },
            title = { Text("Ghi Nhật Ký Quà Đã Tặng", fontWeight = FontWeight.Bold) },
            text = {
                Column {
                    OutlinedTextField(value = gOccasion, onValueChange = { gOccasion = it }, label = { Text("Dịp tặng quà") }, placeholder = { Text("Nhập dịp tặng quà") }, modifier = Modifier.fillMaxWidth())
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(value = gName, onValueChange = { gName = it }, label = { Text("Tên món quà đã tặng") }, placeholder = { Text("Nhập tên món quà") }, modifier = Modifier.fillMaxWidth())
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(value = gYear, onValueChange = { gYear = it }, label = { Text("Năm tặng") }, modifier = Modifier.fillMaxWidth())
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(value = gReaction, onValueChange = { gReaction = it }, label = { Text("Cảm xúc của vợ") }, modifier = Modifier.fillMaxWidth())
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (gOccasion.isNotBlank() && gName.isNotBlank()) {
                            viewModel.addGiftRecord(gOccasion.trim(), gName.trim(), gYear.trim(), gReaction.trim())
                            showAddGiftDialog = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = RosePrimary)
                ) {
                    Text("Lưu nhật ký")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddGiftDialog = false }) { Text("Hủy") }
            }
        )
    }

    // Add Diary Entry Dialog
    if (showAddDiaryDialog) {
        var dTitle by rememberSaveable { mutableStateOf("") }
        var dDate by rememberSaveable { mutableStateOf(LocalDate.now().format(java.time.format.DateTimeFormatter.ISO_LOCAL_DATE)) }
        var dNote by rememberSaveable { mutableStateOf("") }
        var dImageBase64 by rememberSaveable { mutableStateOf("") }
        val context = LocalContext.current
        val photoPicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
            if (uri != null) {
                runCatching {
                    val original = context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it) }
                    if (original != null) {
                        val scale = minOf(1f, 1200f / maxOf(original.width, original.height).toFloat())
                        val resized = if (scale < 1f) Bitmap.createScaledBitmap(original, (original.width * scale).toInt(), (original.height * scale).toInt(), true) else original
                        val bytes = ByteArrayOutputStream()
                        resized.compress(Bitmap.CompressFormat.JPEG, 72, bytes)
                        dImageBase64 = Base64.encodeToString(bytes.toByteArray(), Base64.NO_WRAP)
                    }
                }
            }
        }

        AlertDialog(
            onDismissRequest = { showAddDiaryDialog = false },
            title = { Text("Nhật ký có ảnh", fontWeight = FontWeight.Bold) },
            text = {
                Column {
                    OutlinedTextField(value = dTitle, onValueChange = { dTitle = it }, label = { Text("Tiêu đề") }, modifier = Modifier.fillMaxWidth())
                    Spacer(modifier = Modifier.height(8.dp))
                    DatePickerField(value = dDate, onValueChange = { dDate = it }, label = "Ngày", placeholder = "Chọn ngày")
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(value = dNote, onValueChange = { dNote = it }, label = { Text("Ghi chú") }, modifier = Modifier.fillMaxWidth(), minLines = 3)
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedButton(onClick = { photoPicker.launch("image/*") }, modifier = Modifier.fillMaxWidth()) {
                        Text(if (dImageBase64.isBlank()) "Chọn ảnh" else "Đã chọn ảnh ✓")
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (dTitle.isNotBlank()) {
                        viewModel.addDiaryEntry(dTitle.trim(), dDate.trim(), dNote.trim(), dImageBase64)
                        showAddDiaryDialog = false
                    }
                }, enabled = dTitle.isNotBlank()) { Text("Lưu nhật ký") }
            },
            dismissButton = { TextButton(onClick = { showAddDiaryDialog = false }) { Text("Hủy") } }
        )
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(16.dp)
    ) {
        if (!profile.isProfileComplete()) {
            item {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = CardBackground,
                    modifier = Modifier.fillMaxWidth(),
                    shadowElevation = 2.dp
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("🎯", fontSize = 28.sp)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Chưa đủ thông tin để tạo kỷ niệm",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Điền ngày sinh và ngày cưới của vợ để app tự tạo các dịp quan trọng cho bạn.",
                            color = TextSecondary,
                            fontSize = 13.sp
                        )
                    }
                }
            }
            return@LazyColumn
        }
        // Header
        item {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = CardBackground,
                modifier = Modifier.fillMaxWidth(),
                shadowElevation = 2.dp
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    Text(
                        text = "Đếm Ngược Ngày Quan Trọng",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                    Text(
                        text = "Không bao giờ quên dịp đặc biệt của ${profile.nickname}",
                        fontSize = 13.sp,
                        color = TextSecondary
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = RoseSoft,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Ngày cưới của vợ",
                                    fontSize = 11.sp,
                                    color = TextSecondary
                                )
                                Text(
                                    text = DateUtils.formatDisplayDate(profile.weddingDate).ifBlank { "Chưa cập nhật" },
                                    fontWeight = FontWeight.Bold,
                                    color = TextPrimary,
                                    fontSize = 14.sp
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = Color.White,
                                modifier = Modifier.padding(start = 8.dp)
                            ) {
                                Text(
                                    text = weddingAnniversary?.let { "${viewModel.calculateDaysUntil(it.date)} ngày" } ?: "Cập nhật",
                                    color = RosePrimary,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    fontSize = 11.sp
                                )
                            }
                        }
                    }
                }
            }
        }

        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 14.dp, bottom = 6.dp),
                horizontalArrangement = Arrangement.End
            ) {
                Button(
                    onClick = { showAddDialog = true },
                    colors = ButtonDefaults.buttonColors(containerColor = RosePrimary),
                    shape = RoundedCornerShape(16.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Thêm ngày", fontSize = 12.sp)
                }
            }
        }

        // Anniversaries List
        if (anniversaries.isEmpty()) {
            item {
                EmptyStateCard(
                    emoji = "🎉",
                    title = "Chưa có ngày kỷ niệm nào",
                    subtitle = "Thêm ngày kỷ niệm để Lana đếm ngược giúp bạn!",
                    actionLabel = "+ Thêm ngày kỷ niệm",
                    onAction = { showAddDialog = true },
                    modifier = Modifier.padding(vertical = 6.dp)
                )
            }
        } else {
            items(anniversaries) { item ->
                val daysLeft = viewModel.calculateDaysUntil(item.date)
                val isUrgent = daysLeft <= 7

                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = CardBackground,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 5.dp),
                    shadowElevation = if (isUrgent) 3.dp else 1.dp
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Left Countdown Badge
                        Box(
                            modifier = Modifier
                                .size(56.dp)
                                .clip(CircleShape)
                                .background(if (isUrgent) RosePrimary else RoseSoft),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = "$daysLeft",
                                    color = if (isUrgent) Color.White else RoseDark,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp
                                )
                                Text(
                                    text = "ngày",
                                    color = if (isUrgent) Color.White else RoseDark,
                                    fontSize = 10.sp
                                )
                            }
                        }

                        Spacer(modifier = Modifier.width(14.dp))

                        // Center Details
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = item.title,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp,
                                    color = TextPrimary
                                )
                                if (isUrgent) {
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = RedAlert.copy(alpha = 0.15f)
                                    ) {
                                        Text(
                                            text = "Sắp đến!",
                                            color = RedAlert,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 10.sp,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                            }

                            Text(
                                text = "Ngày: ${DateUtils.formatDisplayDate(item.date)} • ${item.category}",
                                fontSize = 12.sp,
                                color = TextSecondary
                            )

                            if (item.giftIdea.isNotBlank()) {
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "🎁 Gợi ý: ${item.giftIdea}",
                                    fontSize = 12.sp,
                                    color = RosePrimary,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                            Text(
                                text = "⏰ Nhắc trước ${item.reminderDaysBefore.coerceIn(0, 365)} ngày",
                                fontSize = 11.sp,
                                color = TextSecondary,
                                modifier = Modifier.padding(top = 4.dp)
                            )
                        }

                        IconButton(
                            onClick = { anniversaryPendingDelete = item },
                            modifier = Modifier.size(32.dp)
                        ) {
                            Icon(Icons.Default.DeleteOutline, contentDescription = "Xóa", tint = TextMuted, modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(20.dp)) }

        // Section: Gift History Log
        item {
            LanaSectionHeader(
                title = "Lịch sử quà đã tặng",
                actionLabel = "Ghi quà",
                onAction = { showAddGiftDialog = true },
                modifier = Modifier.padding(top = LanaSpacing.lg)
            )
        }

        if (gifts.isEmpty()) {
            item {
                EmptyStateCard(
                    emoji = "🎀",
                    title = "Chưa có nhật ký quà tặng",
                    subtitle = "Ghi lại những món quà đã tặng để tránh mua trùng và lưu giữ kỷ niệm!",
                    actionLabel = "+ Ghi quà đã tặng",
                    onAction = { showAddGiftDialog = true },
                    modifier = Modifier.padding(vertical = 6.dp)
                )
            }
        } else {
            items(gifts) { gift ->
                LanaGroupedCard(
                    modifier = Modifier.padding(horizontal = LanaSpacing.lg, vertical = LanaSpacing.xs)
                ) {
                    Row(
                        modifier = Modifier.padding(LanaSpacing.md),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("🎀", fontSize = 22.sp)
                        Spacer(modifier = Modifier.width(LanaSpacing.md))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = gift.giftName,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "${gift.occasion} (${gift.year})",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = "Phản hồi: \"${gift.reaction}\"",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(20.dp)) }

        // Section: Diary Entries
        item {
            LanaSectionHeader(
                title = "Nhật ký có ảnh",
                actionLabel = "Thêm nhật ký",
                onAction = { showAddDiaryDialog = true },
                modifier = Modifier.padding(top = LanaSpacing.lg)
            )
        }

        if (diaryEntries.isEmpty()) {
            item {
                EmptyStateCard(
                    emoji = "📷",
                    title = "Chưa có nhật ký có ảnh",
                    subtitle = "Lưu một khoảnh khắc cùng ghi chú của bạn.",
                    actionLabel = "+ Thêm nhật ký",
                    onAction = { showAddDiaryDialog = true }
                )
            }
        } else {
            items(diaryEntries) { entry ->
                LanaGroupedCard(
                    modifier = Modifier.padding(horizontal = LanaSpacing.lg, vertical = LanaSpacing.xs)
                ) {
                    Column(modifier = Modifier.padding(LanaSpacing.md)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    entry.title,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    DateUtils.formatDisplayDate(entry.entryDate),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            IconButton(
                                onClick = { viewModel.deleteDiaryEntry(entry.id) },
                                modifier = Modifier.size(36.dp)
                            ) {
                                Icon(
                                    Icons.Default.DeleteOutline,
                                    contentDescription = "Xóa nhật ký",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        if (entry.note.isNotBlank()) {
                            Text(
                                entry.note,
                                modifier = Modifier.padding(top = LanaSpacing.sm),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        if (entry.imageBase64.isNotBlank()) {
                            val bytes = Base64.decode(entry.imageBase64, Base64.DEFAULT)
                            val bitmap = remember(entry.imageBase64) {
                                runCatching { BitmapFactory.decodeByteArray(bytes, 0, bytes.size) }.getOrNull()
                            }
                            bitmap?.let {
                                Spacer(modifier = Modifier.height(LanaSpacing.sm))
                                Image(
                                    bitmap = it.asImageBitmap(),
                                    contentDescription = "Ảnh nhật ký",
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(180.dp)
                                        .clip(LanaShapes.small)
                                )
                            }
                        }
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(LanaSpacing.xxl)) }
    }
}

