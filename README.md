# Lana - Trợ Thủ Yêu Vợ

Lana là ứng dụng Android giúp người dùng lưu trữ hồ sơ, theo dõi chu kỳ và tâm lý, quản lý kỷ niệm, nhiệm vụ chăm sóc, wishlist, quà tặng và nhận gợi ý chăm sóc vợ.

## Trạng thái dự án

- Phiên bản ứng dụng: `1.0.0`
- Package: `com.lana.wifecare`
- Platform: Android
- Ngôn ngữ: Kotlin
- UI: Jetpack Compose + Material 3
- Lưu trữ: SharedPreferences + Gson
- Kiểm thử: JUnit, Robolectric
- Build: Gradle Kotlin DSL

## Chức năng chính

- Onboarding lần đầu sử dụng.
- Hồ sơ vợ: tên, biệt danh, ngày sinh, ngày cưới, ngày yêu nhau, sở thích, dị ứng, mỹ phẩm, nước hoa, size và ghi chú.
- Dashboard tổng hợp ngày đồng hành, chu kỳ, nhiệm vụ và kỷ niệm.
- Theo dõi chu kỳ: ngày hành kinh, độ dài chu kỳ, thời gian hành kinh, tâm trạng và dự đoán giai đoạn kế tiếp.
- Quản lý kỷ niệm: kỷ niệm sinh ra từ profile và sự kiện tùy chỉnh.
- Wishlist: danh sách món đồ và trạng thái đã mua.
- Nhật ký quà tặng.
- Bí kíp yêu vợ với gợi ý dựa trên dữ liệu profile.
- Nhắc nhở cục bộ và notification receiver cho kỷ niệm.
- Theme sáng, tối hoặc theo hệ thống.
- Sao lưu và khôi phục dữ liệu bằng JSON.
- Xóa toàn bộ dữ liệu trong ứng dụng.

## Kiến trúc dữ liệu

`WifeProfile` là nguồn dữ liệu gốc cho hồ sơ và các màn hình liên quan.

Luồng cập nhật thực tế:

```text
WifeProfileScreen.onProfileUpdated(updated)
  -> MainActivity callback: mainViewModel.updateProfile(updated)
  -> MainViewModel.updateProfile()
  -> MainViewModel cập nhật profile StateFlow trước
  -> ProfileRepository.saveProfile(updated)
  -> DataManager.saveProfile(updated)
  -> AnniversaryRepository.syncWithProfile(updated)
  -> DataManager.syncAnniversariesWithProfile(updated)
  -> ReminderScheduler.rescheduleAll(context, anniversaries)
  -> Các màn hình Compose recompose từ profile StateFlow
```

Khởi tạo: `MainViewModel.reloadAll()` lấy profile qua `ProfileRepository.getProfile()`/`DataManager.getProfile()`, đồng bộ kỷ niệm và reschedule lại nhắc nhở.

Dữ liệu được lưu vào SharedPreferences với Gson. Các repository tách việc truy cập dữ liệu khỏi UI và ViewModel quản lý state cấp ứng dụng.

## Cấu trúc thư mục

```text
app/src/main/java/com/lana/wifecare/
├── data/
│   ├── repository/
│   ├── BackupManager.kt
│   ├── DataManager.kt
│   ├── Models.kt
│   └── PrefsProvider.kt
├── navigation/
├── notification/
├── ui/
├── utils/
├── viewmodel/
├── theme/
└── MainActivity.kt
```

## Yêu cầu môi trường

- Android Studio hỗ trợ Gradle 8.3.2
- JDK 17
- Android SDK 34 tối thiểu cho project hiện tại
- `minSdk`: 26
- `targetSdk`: 34
- Máy/thiết bị chạy Android 8.0 trở lên

## Chạy dự án

```powershell
cd d:\Download\Lana
.\gradlew.bat assembleDebug
```

Tệp APK debug:

```text
app/build/outputs/apk/debug/app-debug.apk
```

## Kiểm thử

Chạy lint, unit test và build debug:

```powershell
.\gradlew.bat clean lintDebug testDebugUnitTest assembleDebug
```

Kết quả kiểm tra hiện tại:

- Unit test: `27/27` pass
- Lint: `0 errors`
- Debug assemble: `BUILD SUCCESSFUL`
- APK debug: đã tạo lại

Chi tiết xem [`lint-fix-report.md`](lint-fix-report.md).

## Quy tắc phát triển

- Profile là single source of truth.
- Không đưa dữ liệu sample cũ vào luồng hiển thị chính.
- Dữ liệu kỷ niệm PROFILE phải được rebuild khi profile thay đổi.
- Mọi thay đổi persisted data phải được đồng bộ qua DataManager/repository.
- Không thay đổi SDK hoặc dependency theo nhiều nhóm cùng lúc.
- Chỉ thêm notification permission trên Android 13+.
- Giữ `allowBackup=false` và backup rules hiện tại cho đến khi có chính sách backup được xác nhận.

## Tài liệu dự án

- PRD: [`PRD.md`](PRD.md)
- Báo cáo lint: [`lint-fix-report.md`](lint-fix-report.md)
- Bằng chứng release hiện trạng: [`release-evidence.txt`](release-evidence.txt)

## Tài liệu modernization

- Tổng quan dự án: [`docs/PROJECT_OVERVIEW.md`](docs/PROJECT_OVERVIEW.md)
- Kiến trúc hiện tại: [`docs/CURRENT_ARCHITECTURE.md`](docs/CURRENT_ARCHITECTURE.md)
- Kiến trúc mục tiêu: [`docs/TARGET_ARCHITECTURE.md`](docs/TARGET_ARCHITECTURE.md)
- Design system: [`docs/DESIGN_SYSTEM.md`](docs/DESIGN_SYSTEM.md)
- Đặc tả màn hình: [`docs/SCREEN_SPECIFICATIONS.md`](docs/SCREEN_SPECIFICATIONS.md)
- Nhật ký triển khai: [`docs/IMPLEMENTATION_LOG.md`](docs/IMPLEMENTATION_LOG.md)
- Hướng dẫn Copilot: [`.github/copilot-instructions.md`](.github/copilot-instructions.md)

## Riêng tư và mã hóa dữ liệu

- Khóa ứng dụng mặc định **TẮT**. Khi bật trong Cài đặt, Lana dùng `BiometricPrompt` và cho phép PIN/mật khẩu thiết bị làm phương án fallback.
- Có thể chọn khóa lại ngay, sau 30 giây, 1 phút hoặc 5 phút khi app ra nền.
- `FLAG_SECURE` mặc định **TẮT** và có thể bật trong Cài đặt.
- SharedPreferences nhạy cảm được mã hóa bằng AndroidX Security. Room được mã hóa bằng SQLCipher.

### Lựa chọn mã hóa dữ liệu

| Phương án | Kích thước APK/phụ thuộc | Độ phức tạp | Rủi ro mất khóa |
|---|---|---|---|
| SQLCipher cho Room | Thêm native libraries SQLCipher, thường tăng hàng MB theo số ABI | Trung bình: thay SQLiteOpenHelper qua `SupportFactory` và migration một lần | Khóa 32-byte lưu trong EncryptedSharedPreferences; mất keystore/dữ liệu ứng dụng có thể làm DB không đọc được |
| Tink + mã hóa từng field/blob | Dependency Tink nhỏ hơn, không thay engine SQL | Cao: mã hóa từng field, tìm kiếm/sort và migration thủ công | Mất master key giống như vậy, dữ liệu mã hóa không thể khôi phục |

**Khuyến nghị: SQLCipher cho Room** vì bảo vệ toàn bộ file DB, tận dụng DAO/Room hiện có và giới hạn đổi code. SQLCipher tăng kích thước APK nhiều nhất do native ABIs, nên release nên dùng App Bundle/ABI splits. Migration chuyển dữ liệu từ `lana_room_v1` sang `lana_room_encrypted_v2` một lần.

Bản release không ghi dữ liệu cá nhân hoặc nội dung backup ra Logcat.
