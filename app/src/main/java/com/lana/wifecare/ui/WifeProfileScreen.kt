package com.lana.wifecare.ui

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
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
import com.lana.wifecare.utils.DateUtils
import com.lana.wifecare.viewmodel.WishlistViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WifeProfileScreen(
    profile: WifeProfile,
    onProfileUpdated: (WifeProfile) -> Unit,
    wishlistViewModel: WishlistViewModel = viewModel()
) {
    val context = LocalContext.current
    val wishlistUiState by wishlistViewModel.uiState.collectAsStateWithLifecycle()
    val wishlist = wishlistUiState.items

    var showEditProfileDialog by remember { mutableStateOf(false) }
    var showEditDrinkDialog by remember { mutableStateOf(false) }
    var showEditSizesDialog by remember { mutableStateOf(false) }
    var showAddWishDialog by remember { mutableStateOf(false) }
    var wishPendingDelete by remember { mutableStateOf<WishlistItem?>(null) }

    wishPendingDelete?.let { pending ->
        ConfirmDeleteDialog(
            title = "Xóa khỏi Wishlist?",
            message = "Bạn có chắc muốn xóa \"${pending.title}\" khỏi Wishlist của vợ?",
            onConfirm = { wishlistViewModel.deleteWishlistItem(pending.id) },
            onDismiss = { wishPendingDelete = null }
        )
    }

    fun copyText(text: String, label: String) {
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        val clip = ClipData.newPlainText(label, text)
        clipboard.setPrimaryClip(clip)
        Toast.makeText(context, "Đã sao chép $label!", Toast.LENGTH_SHORT).show()
    }

    // Add Wishlist Item Dialog
    if (showAddWishDialog) {
        var wishTitle by rememberSaveable { mutableStateOf("") }
        var wishPrice by rememberSaveable { mutableStateOf("") }
        var wishCategory by rememberSaveable { mutableStateOf("Thời trang") }
        var wishNote by rememberSaveable { mutableStateOf("") }

        AlertDialog(
            onDismissRequest = { showAddWishDialog = false },
            title = { Text("Thêm vào Wishlist của vợ", fontWeight = FontWeight.Bold) },
            text = {
                Column {
                    OutlinedTextField(
                        value = wishTitle,
                        onValueChange = { wishTitle = it },
                        label = { Text("Tên món đồ vợ thích") },
                        placeholder = { Text("Nhập tên món đồ vợ thích") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = wishPrice,
                        onValueChange = { wishPrice = it },
                        label = { Text("Giá ước tính") },
                        placeholder = { Text("Nhập giá ước tính") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = wishCategory,
                        onValueChange = { wishCategory = it },
                        label = { Text("Phân loại") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = wishNote,
                        onValueChange = { wishNote = it },
                        label = { Text("Ghi chú (Màu sắc, dịp tặng...)") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (wishTitle.isNotBlank()) {
                            wishlistViewModel.addWishlistItem(wishTitle.trim(), wishPrice.trim(), wishCategory.trim(), wishNote.trim())
                            showAddWishDialog = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = RosePrimary)
                ) {
                    Text("Lưu món đồ")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddWishDialog = false }) {
                    Text("Hủy")
                }
            }
        )
    }

    // Edit Drink Order Dialog
    if (showEditDrinkDialog) {
        var dName by rememberSaveable { mutableStateOf(profile.drinkOrder.drinkName) }
        var dSugar by rememberSaveable { mutableStateOf(profile.drinkOrder.sugarLevel) }
        var dIce by rememberSaveable { mutableStateOf(profile.drinkOrder.iceLevel) }
        var dTopping by rememberSaveable { mutableStateOf(profile.drinkOrder.toppings) }
        var dBrand by rememberSaveable { mutableStateOf(profile.drinkOrder.brand) }
        var dNote by rememberSaveable { mutableStateOf(profile.drinkOrder.specialNote) }

        AlertDialog(
            onDismissRequest = { showEditDrinkDialog = false },
            title = { Text("Chỉnh sửa Order Trà sữa / Cà phê", fontWeight = FontWeight.Bold) },
            text = {
                Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                    OutlinedTextField(value = dName, onValueChange = { dName = it }, label = { Text("Tên đồ uống") }, modifier = Modifier.fillMaxWidth())
                    Spacer(modifier = Modifier.height(6.dp))
                    OutlinedTextField(value = dSugar, onValueChange = { dSugar = it }, label = { Text("Lượng đường (%)") }, modifier = Modifier.fillMaxWidth())
                    Spacer(modifier = Modifier.height(6.dp))
                    OutlinedTextField(value = dIce, onValueChange = { dIce = it }, label = { Text("Lượng đá (%)") }, modifier = Modifier.fillMaxWidth())
                    Spacer(modifier = Modifier.height(6.dp))
                    OutlinedTextField(value = dTopping, onValueChange = { dTopping = it }, label = { Text("Topping ruột") }, modifier = Modifier.fillMaxWidth())
                    Spacer(modifier = Modifier.height(6.dp))
                    OutlinedTextField(value = dBrand, onValueChange = { dBrand = it }, label = { Text("Quán yêu thích") }, modifier = Modifier.fillMaxWidth())
                    Spacer(modifier = Modifier.height(6.dp))
                    OutlinedTextField(value = dNote, onValueChange = { dNote = it }, label = { Text("Ghi chú đặc biệt") }, modifier = Modifier.fillMaxWidth())
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val newOrder = DrinkOrder(dName, dSugar, dIce, dTopping, dBrand, dNote)
                        val updated = profile.copy(drinkOrder = newOrder)
                        onProfileUpdated(updated)
                        showEditDrinkDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = RosePrimary)
                ) {
                    Text("Lưu")
                }
            },
            dismissButton = {
                TextButton(onClick = { showEditDrinkDialog = false }) { Text("Hủy") }
            }
        )
    }

    // Edit Sizes Dialog
    if (showEditSizesDialog) {
        var sDress by rememberSaveable { mutableStateOf(profile.sizes.shirtDressSize) }
        var sShoe by rememberSaveable { mutableStateOf(profile.sizes.shoeSize) }
        var sRing by rememberSaveable { mutableStateOf(profile.sizes.ringSize) }
        var sPants by rememberSaveable { mutableStateOf(profile.sizes.pantsSize) }
        var sHW by rememberSaveable { mutableStateOf(profile.sizes.heightWeight) }

        AlertDialog(
            onDismissRequest = { showEditSizesDialog = false },
            title = { Text("Cập nhật Size Đồ của Vợ", fontWeight = FontWeight.Bold) },
            text = {
                Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                    OutlinedTextField(value = sDress, onValueChange = { sDress = it }, label = { Text("Size áo / váy (S, M, L...)") }, modifier = Modifier.fillMaxWidth())
                    Spacer(modifier = Modifier.height(6.dp))
                    OutlinedTextField(value = sShoe, onValueChange = { sShoe = it }, label = { Text("Size giày / dép (36, 37...)") }, modifier = Modifier.fillMaxWidth())
                    Spacer(modifier = Modifier.height(6.dp))
                    OutlinedTextField(value = sRing, onValueChange = { sRing = it }, label = { Text("Size nhẫn (Size 10, 11...)") }, modifier = Modifier.fillMaxWidth())
                    Spacer(modifier = Modifier.height(6.dp))
                    OutlinedTextField(value = sPants, onValueChange = { sPants = it }, label = { Text("Size quần / Vòng eo") }, modifier = Modifier.fillMaxWidth())
                    Spacer(modifier = Modifier.height(6.dp))
                    OutlinedTextField(value = sHW, onValueChange = { sHW = it }, label = { Text("Chiều cao / Cân nặng") }, modifier = Modifier.fillMaxWidth())
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val newSizes = BodySizes(sDress, sShoe, sRing, sPants, sHW)
                        val updated = profile.copy(sizes = newSizes)
                        onProfileUpdated(updated)
                        showEditSizesDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = RosePrimary)
                ) {
                    Text("Lưu Size")
                }
            },
            dismissButton = {
                TextButton(onClick = { showEditSizesDialog = false }) { Text("Hủy") }
            }
        )
    }

    // Edit Profile Basic Info Dialog
    if (showEditProfileDialog) {
        var fName by rememberSaveable(profile) { mutableStateOf(profile.fullName) }
        var nName by rememberSaveable(profile) { mutableStateOf(profile.nickname) }
        var bDay by rememberSaveable(profile) { mutableStateOf(profile.birthday) }
        var wDay by rememberSaveable(profile) { mutableStateOf(profile.weddingDate) }
        var dStart by rememberSaveable(profile) { mutableStateOf(profile.datingStartDate) }
        var fFoods by rememberSaveable(profile) { mutableStateOf(profile.favoriteFoods) }
        var dFoods by rememberSaveable(profile) { mutableStateOf(profile.dislikesAndAllergies) }
        var fLips by rememberSaveable(profile) { mutableStateOf(profile.favoriteLipsticks) }
        var fPerfume by rememberSaveable(profile) { mutableStateOf(profile.favoritePerfume) }
        var gNotes by rememberSaveable(profile) { mutableStateOf(profile.generalNotes) }

        val isBirthdayError = !DateUtils.isValidDate(bDay, allowBlank = true)
        val isWeddingDateError = !DateUtils.isValidDate(wDay, allowBlank = true)
        val isDatingStartError = !DateUtils.isValidDate(dStart, allowBlank = true)
        val canSaveProfile = !isBirthdayError && !isWeddingDateError && !isDatingStartError

        AlertDialog(
            onDismissRequest = { showEditProfileDialog = false },
            title = { Text("Chỉnh sửa Hồ sơ Vợ Yêu", fontWeight = FontWeight.Bold) },
            text = {
                Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                    OutlinedTextField(value = fName, onValueChange = { fName = it }, label = { Text("Họ và tên") }, modifier = Modifier.fillMaxWidth())
                    Spacer(modifier = Modifier.height(6.dp))
                    OutlinedTextField(value = nName, onValueChange = { nName = it }, label = { Text("Biệt danh ngọt ngào") }, modifier = Modifier.fillMaxWidth())
                    Spacer(modifier = Modifier.height(6.dp))
                    DatePickerField(
                        value = bDay,
                        onValueChange = { bDay = it },
                        label = "Ngày sinh (yyyy-MM-dd)",
                        placeholder = "Chọn ngày",
                        isError = isBirthdayError,
                        supportingText = "Định dạng hợp lệ: yyyy-MM-dd"
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    DatePickerField(
                        value = wDay,
                        onValueChange = { wDay = it },
                        label = "Ngày cưới (yyyy-MM-dd)",
                        placeholder = "Chọn ngày",
                        isError = isWeddingDateError,
                        supportingText = "Định dạng hợp lệ: yyyy-MM-dd"
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    DatePickerField(
                        value = dStart,
                        onValueChange = { dStart = it },
                        label = "Ngày bắt đầu yêu (yyyy-MM-dd)",
                        placeholder = "Chọn ngày",
                        isError = isDatingStartError,
                        supportingText = "Định dạng hợp lệ: yyyy-MM-dd"
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    OutlinedTextField(value = fFoods, onValueChange = { fFoods = it }, label = { Text("Món ăn yêu thích") }, modifier = Modifier.fillMaxWidth())
                    Spacer(modifier = Modifier.height(6.dp))
                    OutlinedTextField(value = dFoods, onValueChange = { dFoods = it }, label = { Text("Món ghét / Dị ứng") }, modifier = Modifier.fillMaxWidth())
                    Spacer(modifier = Modifier.height(6.dp))
                    OutlinedTextField(value = fLips, onValueChange = { fLips = it }, label = { Text("Son môi / Mỹ phẩm yêu thích") }, modifier = Modifier.fillMaxWidth())
                    Spacer(modifier = Modifier.height(6.dp))
                    OutlinedTextField(value = fPerfume, onValueChange = { fPerfume = it }, label = { Text("Mùi nước hoa") }, modifier = Modifier.fillMaxWidth())
                    Spacer(modifier = Modifier.height(6.dp))
                    OutlinedTextField(value = gNotes, onValueChange = { gNotes = it }, label = { Text("Ghi chú tâm lý vợ") }, modifier = Modifier.fillMaxWidth())
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val updated = profile.copy(
                            fullName = fName.trim(),
                            nickname = nName.trim(),
                            birthday = bDay.trim(),
                            weddingDate = wDay.trim(),
                            datingStartDate = dStart.trim(),
                            favoriteFoods = fFoods.trim(),
                            dislikesAndAllergies = dFoods.trim(),
                            favoriteLipsticks = fLips.trim(),
                            favoritePerfume = fPerfume.trim(),
                            generalNotes = gNotes.trim()
                        )
                        onProfileUpdated(updated)
                        showEditProfileDialog = false
                    },
                    enabled = canSaveProfile,
                    colors = ButtonDefaults.buttonColors(containerColor = RosePrimary)
                ) {
                    Text("Lưu Hồ Sơ")
                }
            },
            dismissButton = {
                TextButton(onClick = { showEditProfileDialog = false }) { Text("Hủy") }
            }
        )
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(16.dp)
    ) {
        // Profile Hero Header
        item {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = CardBackground,
                modifier = Modifier.fillMaxWidth(),
                shadowElevation = 2.dp
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .size(80.dp)
                            .clip(CircleShape)
                            .background(RoseSoft),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(profile.avatarEmoji, fontSize = 42.sp)
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = profile.fullName,
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                    Text(
                        text = "\"${profile.nickname}\"",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Medium,
                        color = RosePrimary
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        ProfileStatItem(label = "Sinh nhật", value = DateUtils.formatDisplayDate(profile.birthday).ifBlank { "Chưa nhập" })
                        ProfileStatItem(label = "Ngày cưới", value = DateUtils.formatDisplayDate(profile.weddingDate).ifBlank { "Chưa nhập" })
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    OutlinedButton(
                        onClick = { showEditProfileDialog = true },
                        shape = RoundedCornerShape(20.dp),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = RosePrimary)
                    ) {
                        Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Chỉnh sửa thông tin vợ")
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(14.dp)) }

        // Section: Drink Order Cheat Sheet
        item {
            CardSection(
                title = "Order Trà Sữa / Đồ Uống Chuẩn Gu",
                emoji = "🧋",
                onEdit = { showEditDrinkDialog = true }
            ) {
                Column {
                    DetailRow(label = "Món ruột", value = profile.drinkOrder.drinkName)
                    DetailRow(label = "Lượng đường", value = profile.drinkOrder.sugarLevel)
                    DetailRow(label = "Lượng đá", value = profile.drinkOrder.iceLevel)
                    DetailRow(label = "Topping", value = profile.drinkOrder.toppings)
                    DetailRow(label = "Quán quen", value = profile.drinkOrder.brand)
                    DetailRow(label = "Ghi chú", value = profile.drinkOrder.specialNote)

                    Spacer(modifier = Modifier.height(10.dp))
                    Button(
                        onClick = { copyText(profile.drinkOrder.toOrderSummary(), "Order đồ uống") },
                        colors = ButtonDefaults.buttonColors(containerColor = PeachAccent),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Sao chép order để đặt Grab/ShopeeFood")
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(14.dp)) }

        // Section: Size Guide (Fashion & Rings)
        item {
            CardSection(
                title = "Bảng Size & Thông Số (Trợ thủ mua quà)",
                emoji = "👗",
                onEdit = { showEditSizesDialog = true }
            ) {
                Column {
                    DetailRow(label = "Size Áo / Váy", value = profile.sizes.shirtDressSize)
                    DetailRow(label = "Size Giày / Guốc", value = profile.sizes.shoeSize)
                    DetailRow(label = "Size Nhẫn Cưới / Nhẫn tay", value = profile.sizes.ringSize)
                    DetailRow(label = "Size Quần / Vòng eo", value = profile.sizes.pantsSize)
                    DetailRow(label = "Chiều cao & Cân nặng", value = profile.sizes.heightWeight)
                }
            }
        }

        item { Spacer(modifier = Modifier.height(14.dp)) }

        // Section: Beauty & Cosmetics
        item {
            CardSection(
                title = "Mỹ Phẩm, Son Môi & Hương Thơm",
                emoji = "💄",
                onEdit = { showEditProfileDialog = true }
            ) {
                Column {
                    DetailRow(label = "Mã son yêu thích", value = profile.favoriteLipsticks)
                    DetailRow(label = "Mùi nước hoa", value = profile.favoritePerfume)
                }
            }
        }

        item { Spacer(modifier = Modifier.height(14.dp)) }

        // Section: Food & Dining
        item {
            CardSection(
                title = "Sở Thích Ẩm Thực & Dị Ứng",
                emoji = "🍜",
                onEdit = { showEditProfileDialog = true }
            ) {
                Column {
                    DetailRow(label = "Món vợ mê", value = profile.favoriteFoods)
                    Spacer(modifier = Modifier.height(6.dp))
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = RedAlert.copy(alpha = 0.08f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("⚠️", fontSize = 16.sp)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Lưu ý sống còn: " + profile.dislikesAndAllergies,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = RedAlert
                            )
                        }
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(14.dp)) }

        // Section: Psychology & Notes
        item {
            CardSection(
                title = "Tâm Lý & Lưu Ý Khi Yêu Vợ",
                emoji = "🧠",
                onEdit = { showEditProfileDialog = true }
            ) {
                Text(
                    text = profile.generalNotes,
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextPrimary
                )
            }
        }

        item { Spacer(modifier = Modifier.height(16.dp)) }

        // Section: Secret Wishlist
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("🎁", fontSize = 20.sp)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Wishlist Bí Mật Của Vợ",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }

                Button(
                    onClick = { showAddWishDialog = true },
                    colors = ButtonDefaults.buttonColors(containerColor = RosePrimary),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Thêm món", fontSize = 12.sp)
                }
            }
        }

        if (wishlist.isEmpty()) {
            item {
                EmptyStateCard(
                    emoji = "🎁",
                    title = "Wishlist đang trống",
                    subtitle = "Ghi lại những món đồ vợ thích để không bí ý tưởng khi mua quà!",
                    actionLabel = "+ Thêm món đồ",
                    onAction = { showAddWishDialog = true },
                    modifier = Modifier.padding(vertical = 8.dp)
                )
            }
        } else {
            items(wishlist) { wish ->
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = CardBackground,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    shadowElevation = 1.dp
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(
                            checked = wish.isPurchased,
                            onCheckedChange = { wishlistViewModel.toggleWishlistItem(wish.id) },
                            colors = CheckboxDefaults.colors(checkedColor = MintSuccess)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = wish.title,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 14.sp,
                                color = if (wish.isPurchased) TextMuted else TextPrimary
                            )
                            if (wish.estimatedPrice.isNotBlank()) {
                                Text(
                                    text = "Giá: ${wish.estimatedPrice} • ${wish.category}",
                                    fontSize = 12.sp,
                                    color = RosePrimary
                                )
                            }
                            if (wish.note.isNotBlank()) {
                                Text(
                                    text = wish.note,
                                    fontSize = 12.sp,
                                    color = TextSecondary
                                )
                            }
                        }
                        IconButton(
                            onClick = { wishPendingDelete = wish },
                            modifier = Modifier.size(32.dp)
                        ) {
                            Icon(Icons.Default.DeleteOutline, contentDescription = "Xóa", tint = TextMuted, modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun CardSection(
    title: String,
    emoji: String,
    onEdit: () -> Unit,
    content: @Composable () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = CardBackground,
        modifier = Modifier.fillMaxWidth(),
        shadowElevation = 2.dp
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(emoji, fontSize = 20.sp)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }

                IconButton(onClick = onEdit, modifier = Modifier.size(32.dp)) {
                    Icon(Icons.Default.Edit, contentDescription = "Sửa", tint = RosePrimary, modifier = Modifier.size(18.dp))
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            HorizontalDivider(color = DividerColor)
            Spacer(modifier = Modifier.height(10.dp))

            content()
        }
    }
}

@Composable
fun DetailRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 3.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            fontSize = 13.sp,
            color = TextSecondary,
            modifier = Modifier.weight(0.4f)
        )
        Text(
            text = value,
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium,
            color = TextPrimary,
            modifier = Modifier.weight(0.6f)
        )
    }
}

@Composable
fun ProfileStatItem(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = label, fontSize = 11.sp, color = TextMuted)
        Spacer(modifier = Modifier.height(2.dp))
        Text(text = value, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
    }
}

