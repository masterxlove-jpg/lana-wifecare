package com.lana.wifecare.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.lana.wifecare.data.*
import com.lana.wifecare.theme.*
import com.lana.wifecare.ui.components.DatePickerField
import com.lana.wifecare.ui.components.LanaGroupedCard
import com.lana.wifecare.ui.components.LanaHeroSurface
import com.lana.wifecare.ui.components.LanaSectionHeader
import com.lana.wifecare.utils.DateUtils
import com.lana.wifecare.viewmodel.CycleViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CycleTrackerScreen(
    profile: WifeProfile,
    viewModel: CycleViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val cycleData = uiState.cycleData
    var showEditCycleDialog by remember { mutableStateOf(false) }

    val dayOfCycle = uiState.dayOfCycle
    val currentPhase = uiState.currentPhase
    val nextPeriodDate = uiState.nextPeriodDate
    val ovulationDate = uiState.ovulationDate

    if (!profile.isProfileComplete()) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(SurfaceBackground)
                .padding(20.dp),
            contentAlignment = Alignment.Center
        ) {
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
                    Text("📝", fontSize = 28.sp)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Chưa có đủ thông tin hồ sơ",
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.titleMedium
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Điền tên và ngày sinh của vợ để Lana bắt đầu theo dõi chu kỳ, kỷ niệm và lời nhắn riêng cho bạn.",
                        color = TextSecondary,
                        fontSize = 13.sp
                    )
                }
            }
        }
        return
    }

    if (showEditCycleDialog) {
        var lastDateStr by rememberSaveable(cycleData) { mutableStateOf(cycleData.lastPeriodDate) }
        var lengthStr by rememberSaveable(cycleData) { mutableStateOf(if (cycleData.cycleLengthDays > 0) cycleData.cycleLengthDays.toString() else "28") }
        var durStr by rememberSaveable(cycleData) { mutableStateOf(if (cycleData.periodDurationDays > 0) cycleData.periodDurationDays.toString() else "5") }
        var moodStr by rememberSaveable(cycleData) { mutableStateOf(cycleData.currentMood) }
        var notesStr by rememberSaveable(cycleData) { mutableStateOf(cycleData.notes) }

        val isDateError = lastDateStr.isNotBlank() && !DateUtils.isValidDate(lastDateStr)
        val parsedLen = lengthStr.trim().toIntOrNull()
        val isLengthError = lengthStr.isNotBlank() && (parsedLen == null || parsedLen !in 15..60)
        val parsedDur = durStr.trim().toIntOrNull()
        val isDurError = durStr.isNotBlank() && (parsedDur == null || parsedDur !in 1..15)
        val canSave = DateUtils.isValidDate(lastDateStr) && !isLengthError && !isDurError &&
            lengthStr.isNotBlank() && durStr.isNotBlank()

        AlertDialog(
            onDismissRequest = { showEditCycleDialog = false },
            title = { Text("Cập nhật Chu Kỳ Vợ", fontWeight = FontWeight.Bold) },
            text = {
                Column {
                    DatePickerField(
                        value = lastDateStr,
                        onValueChange = { lastDateStr = it },
                        label = "Ngày bắt đầu kỳ gần nhất (yyyy-MM-dd)",
                        placeholder = "Chọn ngày",
                        isError = isDateError,
                        supportingText = "Định dạng hợp lệ: yyyy-MM-dd"
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = lengthStr,
                        onValueChange = { lengthStr = it },
                        label = { Text("Độ dài chu kỳ (15-60 ngày)") },
                        isError = isLengthError,
                        supportingText = if (isLengthError) {
                            { Text("Nhập số ngày từ 15 đến 60") }
                        } else null,
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = durStr,
                        onValueChange = { durStr = it },
                        label = { Text("Số ngày hành kinh (1-15 ngày)") },
                        isError = isDurError,
                        supportingText = if (isDurError) {
                            { Text("Nhập số ngày từ 1 đến 15") }
                        } else null,
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = moodStr,
                        onValueChange = { moodStr = it },
                        label = { Text("Tâm trạng / Cảm xúc hiện tại của vợ") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = notesStr,
                        onValueChange = { notesStr = it },
                        label = { Text("Ghi chú / Triệu chứng (đau bụng, thèm ăn...)") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val len = parsedLen ?: 28
                        val dur = parsedDur ?: 5
                        val updated = cycleData.copy(
                            lastPeriodDate = lastDateStr.trim(),
                            cycleLengthDays = len,
                            periodDurationDays = dur,
                            currentMood = moodStr.trim(),
                            notes = notesStr.trim()
                        )
                        viewModel.saveCycleData(updated)
                        showEditCycleDialog = false
                    },
                    enabled = canSave,
                    colors = ButtonDefaults.buttonColors(containerColor = RosePrimary)
                ) {
                    Text("Lưu cập nhật")
                }
            },
            dismissButton = {
                TextButton(onClick = { showEditCycleDialog = false }) { Text("Hủy") }
            }
        )
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(16.dp)
    ) {
        // Main Visual Dial Card
        item {
            Surface(
                shape = LanaShapes.extraLarge,
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier.fillMaxWidth(),
                shadowElevation = 2.dp
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Trạng Thái Sinh Học & Tâm Lý",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        IconButton(onClick = { showEditCycleDialog = true }) {
                            Icon(Icons.Default.EditCalendar, contentDescription = "Chỉnh sửa", tint = RosePrimary)
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Cycle Circle Indicator
                    Box(
                        modifier = Modifier
                            .size(140.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primaryContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(currentPhase.emoji, fontSize = 36.sp)
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "Ngày thứ $dayOfCycle",
                                fontWeight = FontWeight.Bold,
                                fontSize = 18.sp,
                                color = RoseDark
                            )
                            Text(
                                text = "/ ${cycleData.cycleLengthDays} ngày",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Surface(
                        shape = LanaShapes.extraLarge,
                        color = MaterialTheme.colorScheme.primaryContainer
                    ) {
                        Text(
                            text = currentPhase.title,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = currentPhase.carePriority,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    LinearProgressIndicator(
                        progress = { cycleData.progressFor(dayOfCycle) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(3.dp)),
                        color = MaterialTheme.colorScheme.primary,
                        trackColor = MaterialTheme.colorScheme.outlineVariant
                    )
                }
            }
        }

        item { Spacer(modifier = Modifier.height(14.dp)) }

        // Prediction Grid
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                PredictionMiniCard(
                    title = "Kỳ tới dự kiến",
                    value = nextPeriodDate,
                    icon = "🩸",
                    modifier = Modifier.weight(1f)
                )
                PredictionMiniCard(
                    title = "Rụng trứng dự kiến",
                    value = ovulationDate,
                    icon = "🌸",
                    modifier = Modifier.weight(1f)
                )
            }
        }

        item { Spacer(modifier = Modifier.height(14.dp)) }

        // Current Mood of Wife
        item {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = CardBackground,
                modifier = Modifier.fillMaxWidth(),
                shadowElevation = 2.dp
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("💭", fontSize = 20.sp)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Tâm trạng & Triệu chứng của vợ hôm nay",
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = RoseSoft,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "\"${cycleData.currentMood}\" — ${cycleData.notes}",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Medium,
                            color = TextPrimary,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(14.dp)) }

        // Today's Husband Action Guide
        item {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = CardBackground,
                modifier = Modifier.fillMaxWidth(),
                shadowElevation = 2.dp
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Text(
                        text = "📖 HƯỚNG DẪN CHĂM SÓC DÀNH CHO BẠN",
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = RosePrimary
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = "1. Trạng thái cơ thể & tâm lý của nàng:",
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.sp,
                        color = TextPrimary
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = currentPhase.wifeState,
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = "2. Người chồng tinh tế nên làm gì?",
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.sp,
                        color = TextPrimary
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = currentPhase.husbandAdvice,
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextPrimary
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = "3. Món ăn & Nước uống bồi bổ nên mua:",
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.sp,
                        color = TextPrimary
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = currentPhase.recommendedFoods,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MintSuccess
                    )
                }
            }
        }

        item { Spacer(modifier = Modifier.height(14.dp)) }

        // All 4 Phases Handbook Section
        item {
            LanaSectionHeader(
                title = "Cẩm nang 4 giai đoạn",
                modifier = Modifier.padding(top = LanaSpacing.md)
            )
        }

        item {
            PhaseSummaryCard(
                title = "1. Kỳ Đèn Đỏ (Ngày 1 - 5)",
                emoji = "🩸",
                summary = "Mất máu, đau bụng, nhức lưng. Cần: Nước ấm, túi chườm bụng, sự chiều chuộng và gánh vác việc nhà 100%."
            )
        }
        item {
            PhaseSummaryCard(
                title = "2. Giai đoạn Tươi Mới (Ngày 6 - 11)",
                emoji = "✨",
                summary = "Estrogen dồi dào, da dẻ mịn màng, vui vẻ, năng động. Cần: Rủ nàng đi chơi, hẹn hò, chụp ảnh sống ảo."
            )
        }
        item {
            PhaseSummaryCard(
                title = "3. Giai đoạn Rụng Trứng (Ngày 12 - 16)",
                emoji = "🌸",
                summary = "Cực kỳ nữ tính, gợi cảm và cần sự gắn kết tình cảm. Cần: Lời thì thầm ngọt ngào, hoa tươi và bất ngờ lãng mạn."
            )
        }
        item {
            PhaseSummaryCard(
                title = "4. Giai đoạn PMS (Ngày 17 - 28)",
                emoji = "💆",
                summary = "Dễ cáu gắt vô cớ, nhạy cảm, tủi thân, thèm ngọt. Cần: KIÊN NHẪN TUYỆT ĐỐI, không tranh cãi, mua trà sữa/đồ ăn vặt."
            )
        }

        // Render the redesigned Cycle setup state
        if (!cycleData.isComplete()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(MaterialTheme.colorScheme.background)
                        .padding(LanaSpacing.lg),
                    contentAlignment = Alignment.Center
                ) {
                    LanaHeroSurface {
                        Column(
                            modifier = Modifier.padding(LanaSpacing.xxl),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text("🩸", fontSize = 40.sp)
                            Spacer(modifier = Modifier.height(LanaSpacing.md))
                            Text(
                                text = "Thiết lập chu kỳ của vợ",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(LanaSpacing.sm))
                            Text(
                                text = "Thêm ngày hành kinh gần nhất, độ dài chu kỳ và số ngày hành kinh để Lana dự đoán giai đoạn phù hợp.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(LanaSpacing.lg))
                            Button(onClick = { showEditCycleDialog = true }) {
                                Icon(Icons.Default.EditCalendar, contentDescription = null)
                                Spacer(modifier = Modifier.width(LanaSpacing.sm))
                                Text("Thiết lập chu kỳ")
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun PredictionMiniCard(
    title: String,
    value: String,
    icon: String,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = CardBackground,
        modifier = modifier,
        shadowElevation = 2.dp
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(icon, fontSize = 24.sp)
            Spacer(modifier = Modifier.height(4.dp))
            Text(title, fontSize = 12.sp, color = TextSecondary)
            Spacer(modifier = Modifier.height(2.dp))
            Text(value, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
        }
    }
}

@Composable
fun PhaseSummaryCard(
    title: String,
    emoji: String,
    summary: String
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = CardBackground,
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        shadowElevation = 1.dp
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.Top
        ) {
            Text(emoji, fontSize = 22.sp)
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(title, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = TextPrimary)
                Spacer(modifier = Modifier.height(2.dp))
                Text(summary, fontSize = 12.sp, color = TextSecondary)
            }
        }
    }
}

