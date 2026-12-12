package com.lana.wifecare.ui

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lana.wifecare.data.*
import com.lana.wifecare.theme.*
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.lana.wifecare.viewmodel.ToolkitViewModel
import com.lana.wifecare.ui.components.LanaGroupedCard
import com.lana.wifecare.ui.components.LanaHeroSurface
import com.lana.wifecare.ui.components.LanaSectionHeader

@Composable
fun RomanticToolkitScreen(
    profile: WifeProfile,
    viewModel: ToolkitViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val toolkitProfile = uiState.profile.takeIf { it.fullName.isNotBlank() || it.birthday.isNotBlank() } ?: profile

    val context = LocalContext.current
    if (!toolkitProfile.isProfileComplete()) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(LanaSpacing.lg),
            contentAlignment = Alignment.Center
        ) {
            LanaHeroSurface {
                Column(
                    modifier = Modifier.padding(LanaSpacing.xl),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("💌", fontSize = 28.sp)
                    Spacer(modifier = Modifier.height(LanaSpacing.sm))
                    Text(
                        text = "Chưa có dữ liệu cá nhân hóa",
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.titleMedium
                    )
                    Spacer(modifier = Modifier.height(LanaSpacing.sm))
                    Text(
                        text = "Nhập tên, biệt danh và ngày sinh của vợ để nhận lời nhắn, gợi ý hẹn hò và phụ kiện phù hợp.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                    )
                }
            }
        }
        return
    }

    val quotes = uiState.quotes
    val dateIdeas = uiState.dateIdeas

    var selectedCategory by remember { mutableStateOf("Tất cả") }
    var randomDateIdea by remember { mutableStateOf<DateIdea?>(null) }

    val categories = listOf("Tất cả", "Buổi sáng", "Buổi tối", "Khen ngợi", "Hỏi thăm", "Xin lỗi & Làm hòa", "Tri ân")

    val filteredQuotes = remember(selectedCategory) {
        if (selectedCategory == "Tất cả") quotes
        else quotes.filter { it.category == selectedCategory }
    }

    fun copyMessage(msg: String) {
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        val clip = ClipData.newPlainText("Love Message", msg)
        clipboard.setPrimaryClip(clip)
        Toast.makeText(context, "Đã sao chép tin nhắn ngọt ngào!", Toast.LENGTH_SHORT).show()
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(16.dp)
    ) {
        // Header
        item {
            LanaSectionHeader(
                title = "Bí kíp yêu & hẹn hò",
                modifier = Modifier.padding(bottom = LanaSpacing.sm)
            )
        }

        item {
            LanaHeroSurface {
                Column(modifier = Modifier.padding(LanaSpacing.lg)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("🎲", fontSize = 22.sp)
                            Spacer(modifier = Modifier.width(LanaSpacing.sm))
                            Text(
                                text = "Hôm nay đi đâu làm gì?",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Button(
                            onClick = { randomDateIdea = dateIdeas.random() },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primary,
                                contentColor = MaterialTheme.colorScheme.onPrimary
                            ),
                            contentPadding = PaddingValues(horizontal = LanaSpacing.md, vertical = LanaSpacing.sm),
                            shape = LanaShapes.large
                        ) {
                            Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(LanaSpacing.xs))
                            Text("Gợi ý mới", fontSize = 12.sp)
                        }
                    }

                    Spacer(modifier = Modifier.height(LanaSpacing.md))

                    val idea = randomDateIdea ?: dateIdeas.firstOrNull() ?: DateIdea(
                        title = "Buổi hẹn hò riêng tư",
                        description = "Dành thời gian để cùng nhau đi dạo, trò chuyện và thưởng thức món ăn yêu thích của cả hai.",
                        category = "Lãng mạn",
                        budget = "Vừa phải"
                    )

                    LanaGroupedCard {
                        Column(modifier = Modifier.padding(LanaSpacing.md)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = idea.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = idea.budget,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            Spacer(modifier = Modifier.height(LanaSpacing.sm))
                            Text(
                                text = idea.description,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(16.dp)) }

        // Category Filter Chips for Messages
        item {
            @OptIn(ExperimentalLayoutApi::class)
            Column {
                Text(
                    text = "💌 LỜI NHẮN NGỌT NGÀO (BẤM ĐỂ COPY)",
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = TextPrimary
                )
                Spacer(modifier = Modifier.height(8.dp))

                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    categories.forEach { cat ->
                        FilterChip(
                            selected = selectedCategory == cat,
                            onClick = { selectedCategory = cat },
                            label = { Text(cat, fontSize = 12.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        )
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(10.dp)) }

        // Filtered Quotes List
        items(filteredQuotes) { quote ->
            LanaGroupedCard(
                modifier = Modifier.padding(vertical = LanaSpacing.xs)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = LanaShapes.small,
                            color = MaterialTheme.colorScheme.primaryContainer
                        ) {
                            Text(
                                text = quote.category,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp,
                                modifier = Modifier.padding(horizontal = LanaSpacing.sm, vertical = LanaSpacing.xs)
                            )
                        }

                        IconButton(
                            onClick = { copyMessage(quote.message) },
                            modifier = Modifier.size(32.dp)
                        ) {
                            Icon(
                                Icons.Default.ContentCopy,
                                contentDescription = "Sao chép lời nhắn",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = quote.message,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }

        item { Spacer(modifier = Modifier.height(18.dp)) }

        // Husband Golden Commandments
        item {
            LanaGroupedCard {
                Column(modifier = Modifier.padding(LanaSpacing.lg)) {
                    LanaSectionHeader(title = "5 điều răn của người chồng hạnh phúc")
                    Spacer(modifier = Modifier.height(LanaSpacing.sm))

                    RuleRow("1", "Vợ luôn đúng. Nếu vợ sai, xem lại điều 1.")
                    RuleRow("2", "Không bao giờ cãi lý khi nàng đang đói, mệt hoặc trong kỳ dâu.")
                    RuleRow("3", "Chủ động làm việc nhà trước khi được nhờ.")
                    RuleRow("4", "Điện thoại bỏ xuống khi vợ đang kể chuyện trong ngày.")
                    RuleRow("5", "Luôn dành cái ôm và nụ hôn mỗi khi ra ngoài và khi về đến nhà.")
                }
            }
        }
    }
}

@Composable
fun RuleRow(num: String, text: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 3.dp),
        verticalAlignment = Alignment.Top
    ) {
        Box(
            modifier = Modifier
                .size(24.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primaryContainer),
            contentAlignment = Alignment.Center
        ) {
            Text(
                num,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold
            )
        }
        Spacer(modifier = Modifier.width(LanaSpacing.sm))
        Text(
            text,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

