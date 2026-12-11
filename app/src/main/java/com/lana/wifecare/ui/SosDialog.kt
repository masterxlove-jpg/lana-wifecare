package com.lana.wifecare.ui

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.ui.window.Dialog
import com.lana.wifecare.theme.*

@Composable
fun SosDialog(
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val scrollState = rememberScrollState()

    val apologyTemplates = listOf(
        "Vợ ơi, anh biết mình vừa làm em buồn và tức giận. Anh thật sự xin lỗi em vì đã thiếu kiềm chế và vô tâm. Đừng giận anh nữa nhé, anh chỉ muốn thấy nụ cười của em thôi. Tha lỗi cho anh nha bà xã!",
        "Anh nhận sai hoàn toàn rồi! Chọc vợ buồn là tội lớn nhất. Em phạt anh rửa bát dọn nhà cả tuần cũng được, miễn là em đừng im lặng với anh nhé, anh nhớ em lắm!",
        "Trong mọi cuộc tranh luận, thắng vợ thì có ích gì đâu, vợ buồn là anh thua cả thế giới rồi. Anh thương em nhất, cho anh ôm một cái làm hòa nhé!"
    )

    fun copyToClipboard(text: String) {
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        val clip = ClipData.newPlainText("Apology Message", text)
        clipboard.setPrimaryClip(clip)
        Toast.makeText(context, "Đã sao chép tin nhắn làm hòa!", Toast.LENGTH_SHORT).show()
    }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = CardBackground,
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.9f)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(20.dp)
            ) {
                // Header
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(RedAlert.copy(alpha = 0.15f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("🚨", fontSize = 20.sp)
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "VỢ ĐANG GIẬN!",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = RedAlert
                            )
                            Text(
                                text = "Bình tĩnh & Làm theo 4 bước cứu nguy",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextSecondary
                            )
                        }
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Đóng", tint = TextMuted)
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))
                HorizontalDivider(color = DividerColor)
                Spacer(modifier = Modifier.height(14.dp))

                // Scrollable Content
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(scrollState)
                ) {
                    // 4 Golden Steps
                    Text(
                        text = "4 QUY TẮC VÀNG CỨU NGUY THẦN TỐC",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    StepCard(
                        stepNum = "1",
                        title = "HẠ CÁI TÔI & TUYỆT ĐỐI KHÔNG CÃI LÝ",
                        desc = "Khi vợ giận, nàng cần sự thấu hiểu và tình cảm, KHÔNG cần một luật sư phân bua đúng sai. Nói câu 'Anh xin lỗi vì đã làm em buồn' trước tiên.",
                        tint = AmberWarning
                    )

                    StepCard(
                        stepNum = "2",
                        title = "MỘT CÁI ÔM HOẶC IM LẶNG LẮNG NGHE",
                        desc = "Nếu vợ to tiếng, hãy kiên nhẫn lắng nghe nàng xả hết uất ức. Khi nàng im lặng, hãy đến gần, nhẹ nhàng nắm tay hoặc ôm nàng từ phía sau.",
                        tint = RosePrimary
                    )

                    StepCard(
                        stepNum = "3",
                        title = "MÓN ĂN / TRÀ SỮA HẠ HỎA TỨC THÌ",
                        desc = "Dạ dày được lấp đầy thì cơn giận giảm 70%! Mở app đặt ngay ly trà sữa đúng gu hoặc món ăn vặt vợ mê đem về.",
                        tint = PeachAccent
                    )

                    StepCard(
                        stepNum = "4",
                        title = "HÀNH ĐỘNG THAY VÌ LỜI NÓI SUÔNG",
                        desc = "Chủ động đi rửa sạch bát đĩa, quét dọn nhà cửa, gấp quần áo. Sự tự giác chu đáo của chồng là liều thuốc hòa giải hiệu nghiệm nhất.",
                        tint = MintSuccess
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    // Copyable Apology Templates
                    Text(
                        text = "TIN NHẮN DỖ DÀNH CỰC NGỌT (BẤM ĐỂ COPY)",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = RosePrimary
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    apologyTemplates.forEach { template ->
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = RoseSoft,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp)
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(
                                    text = template,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = TextPrimary
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.End
                                ) {
                                    Button(
                                        onClick = { copyToClipboard(template) },
                                        colors = ButtonDefaults.buttonColors(containerColor = RosePrimary),
                                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                        shape = RoundedCornerShape(20.dp)
                                    ) {
                                        Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Sao chép gửi vợ", fontSize = 12.sp)
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Button(
                    onClick = onDismiss,
                    colors = ButtonDefaults.buttonColors(containerColor = TextPrimary),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Anh đã hiểu, đi dỗ vợ ngay đây! ❤️", fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}

@Composable
fun StepCard(
    stepNum: String,
    title: String,
    desc: String,
    tint: Color
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = SurfaceBackground,
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.Top
        ) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(tint),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = stepNum,
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    color = tint
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = desc,
                    style = MaterialTheme.typography.bodyMedium,
                    fontSize = 12.sp,
                    color = TextPrimary
                )
            }
        }
    }
}

