# PRD - Lana App (Wife Care / Love Companion)

## 1. Mục tiêu dự án
Lana là ứng dụng hỗ trợ người chồng chăm sóc, ghi nhớ và tạo sự kết nối với vợ thông qua các chức năng như:
- quản lý thông tin vợ
- theo dõi chu kỳ, tâm trạng và nhu cầu chăm sóc
- đếm ngược các ngày kỷ niệm quan trọng
- lưu wishlist, quà tặng, nhật ký tình cảm
- hỗ trợ lời nhắn ngọt ngào, gợi ý hẹn hò, và công cụ chăm sóc hàng ngày

Mục tiêu cốt lõi là biến ứng dụng thành “trợ thủ cá nhân” cho người chồng, giúp nhớ chính xác thông tin vợ, không để dữ liệu cũ hoặc không đồng bộ làm sai lệch trải nghiệm.

---

## 2. Vấn đề cần giải quyết
Trong quá trình phát triển, ứng dụng gặp các vấn đề chính sau:
- dữ liệu profile được chỉnh sửa nhưng màn hình Dashboard / Anniversary không cập nhật kịp
- các kỷ niệm và thông tin quan trọng bị đọc từ dữ liệu mẫu cũ hoặc static data
- app có tồn tại dữ liệu legacy, không phản ánh đúng thông tin người dùng thực tế
- nhiều màn hình hiển thị dữ liệu không cùng một nguồn xác thực

Do đó, cần thiết lập một “single source of truth” cho dữ liệu người dùng và loại bỏ hoàn toàn dữ liệu sample/legacy trong luồng app.

---

## 3. Người dùng mục tiêu
- Người chồng đang muốn chăm sóc vợ một cách chu đáo và có hệ thống
- Người dùng cần một app dễ quản lý các thông tin, mốc quan trọng và cách chăm sóc phù hợp
- Người dùng cần dữ liệu luôn đồng bộ, rõ ràng và phù hợp với thông tin thật của vợ

---

## 4. Nền tảng và công nghệ
- Ngôn ngữ: Kotlin
- UI: Jetpack Compose
- Lưu trữ: SharedPreferences + Gson
- Kiểm thử: JUnit / Android Unit Test
- Build: Gradle + Android SDK

---

## 5. Yêu cầu sản phẩm chính

### 5.1 Hồ sơ vợ
- Người dùng có thể nhập và chỉnh sửa thông tin cá nhân của vợ
- Thông tin lưu vào profile và dùng làm dữ liệu gốc cho toàn bộ app
- Dữ liệu gồm: tên, biệt danh, ngày sinh, ngày cưới, ngày yêu nhau, sở thích, món ghét, quà yêu thích, mùi hương, size, ghi chú

### 5.2 Dashboard
- Hiển thị trạng thái tổng quan dựa trên thông tin hồ sơ vợ
- Hiển thị ngày đã đồng hành, chu kỳ, nhiệm vụ chăm sóc, kỷ niệm gần nhất
- Tất cả dữ liệu cần phản ánh đúng profile hiện tại

### 5.3 Anniversary / Kỷ niệm
- Tạo và quản lý ngày kỷ niệm quan trọng
- Kỷ niệm quan trọng như “ngày cưới”, “sinh nhật”, “ngày chính thức yêu nhau” cần được sinh từ profile thay vì dữ liệu sample cũ
- Người dùng có thể thêm sự kiện tùy chỉnh

### 5.4 Wishlist / Gift record
- Không giữ dữ liệu mẫu cứng trong app
- Chỉ lưu wishlist và nhật ký quà do người dùng thêm vào
- Mỗi món quà, mỗi lời nhắn đều phản ánh hành vi thực tế của người dùng

### 5.5 Toolkit / bí kíp yêu vợ
- Lời nhắn, gợi ý đi chơi, cảm xúc ngọt ngào cần dựa trên thông tin profile hiện tại
- Không để các lời nhắn dạng “mẫu cũ” làm sai lệch trải nghiệm cá nhân hóa

### 5.6 Cycle / health data
- Chu kỳ cần lưu theo dữ liệu người dùng nhập
- Dự đoán chu kỳ theo ngày gần nhất và thông số hiện có
- Không dùng dữ liệu sample cố định hoặc mốc ngày cũ

---

## 6. Data Route (Luồng dữ liệu)

### 6.1 Mục tiêu Data Route
App tuân theo nguyên tắc:
- `WifeProfile` là single source of truth cho thông tin hồ sơ.
- Mọi màn hình Compose liên quan đến hồ sơ nhận profile hoặc dữ liệu persisted đã được đồng bộ từ profile.
- Không dùng dữ liệu mẫu/legacy làm dữ liệu hiển thị chính.

### 6.2 Luồng cập nhật profile thực tế

1. Người dùng mở màn hình chỉnh sửa hồ sơ.
   - `WifeProfileScreen` nhận `profile` và callback `onProfileUpdated: (WifeProfile) -> Unit`.
   - Có ba điểm cập nhật trong `WifeProfileScreen`: dialog order trà sữa/cà phê, dialog size và dialog hồ sơ cơ bản; mỗi dialog tạo `updated = profile.copy(...)` rồi gọi `onProfileUpdated(updated)`.
   - File: `app/src/main/java/com/lana/wifecare/ui/WifeProfileScreen.kt`.

2. `MainActivity` chuyển callback sang ViewModel.
   - Route `AppRoute.PROFILE` gắn `onProfileUpdated = { updated -> mainViewModel.updateProfile(updated) }`.
   - File: `app/src/main/java/com/lana/wifecare/MainActivity.kt`.

3. `MainViewModel.updateProfile(updated)` cập nhật root state trước, sau đó chạy I/O:
   - `_profile.value = updated`, giúp các màn hình Compose recompose từ `StateFlow<WifeProfile>` ngay trong luồng cập nhật.
   - `ProfileRepository.saveProfile(updated)`.
   - `ProfileRepository` gọi `DataManager.saveProfile(updated)` và ghi key `key_profile` bằng SharedPreferences/Gson.
   - `AnniversaryRepository.syncWithProfile(updated)`.
   - `AnniversaryRepository` gọi `DataManager.syncAnniversariesWithProfile(updated)`.
   - `DataManager.mergeAnniversariesWithProfile(...)` loại kỷ niệm profile cũ, rebuild kỷ niệm sinh nhật/ngày cưới/ngày yêu nhau từ profile, giữ kỷ niệm custom, loại trùng rồi lưu lại `key_anniversaries`.
   - `ReminderScheduler.rescheduleAll(getApplication(), anniversaries)` được gọi sau đồng bộ để lập lại nhắc nhở.
   - File: `app/src/main/java/com/lana/wifecare/viewmodel/MainViewModel.kt`, `app/src/main/java/com/lana/wifecare/data/repository/ProfileRepository.kt`, `app/src/main/java/com/lana/wifecare/data/repository/AnniversaryRepository.kt`, `app/src/main/java/com/lana/wifecare/data/DataManager.kt`, `app/src/main/java/com/lana/wifecare/notification/ReminderScheduler.kt`.

4. Khởi tạo và tải lại dữ liệu:
   - `MainViewModel.init` gọi `reloadAll()`.
   - `reloadAll()` lấy profile qua `ProfileRepository.getProfile()` → `DataManager.getProfile()`.
   - Đồng bộ kỷ niệm qua `AnniversaryRepository.syncWithProfile(loaded)`.
   - Cập nhật `_profile.value = loaded` và reschedule tất cả lịch nhắc.

### 6.3 Quy tắc đồng bộ
- Khi profile thay đổi, kỷ niệm nguồn `PROFILE` phải được rebuild theo ngày cưới, sinh nhật và ngày yêu nhau mới.
- Kỷ niệm custom được giữ lại; kỷ niệm sinh ra từ profile cũ không được giữ thành bản trùng.
- `DataManager.getProfile()` chuẩn hóa chuỗi, phát hiện profile legacy/sample và xóa dữ liệu legacy liên quan bằng quy tắc dọn dữ liệu hiện có.
- `DataManager.getAnniversaries()` và `syncAnniversariesWithProfile(...)` đều merge dữ liệu persisted với dữ liệu sinh từ profile để màn hình đọc cùng một tập kỷ niệm.
- `ReminderScheduler.rescheduleAll(...)` chỉ lập lịch cho mốc hợp lệ và tuân theo trạng thái notification đang bật.

### 6.4 Hạng mục release tiếp theo
1. Rà lại copywriting và placeholder trong các form nhập; thay placeholder mang tính ngày cụ thể cũ bằng placeholder trung tính hoặc không gợi ngày mẫu.
2. Kiểm tra recompose các màn hình sau cập nhật profile: Dashboard, chu kỳ, kỷ niệm và toolkit.
3. Kiểm tra notification sau khởi động lại thiết bị, khi permission bị từ chối và khi notification bị tắt/bật.
4. Kiểm tra import/export JSON bằng dữ liệu thực và luồng xóa toàn bộ dữ liệu.
5. Kiểm tra UI trên thiết bị thật với API, kích thước màn hình và font/mật độ Android khác nhau.
6. Cập nhật tài liệu release cho từng build candidate.

---

## 7. Yêu cầu UX / Logic hiển thị
- Không hiển thị dữ liệu mẫu không phù hợp với người dùng thật
- Không giữ placeholder cũ như năm 2026, 2027, tên mẫu, ngày cưới mẫu
- Mỗi section hiển thị phải phản ánh thông tin đúng từ profile hoặc dữ liệu do người dùng nhập
- UI phải khớp với trạng thái dữ liệu thực tế của app

---

## 8. Rủi ro cần tránh
- Dùng nhiều state cục bộ mà không đồng bộ với root profile
- Có quá nhiều dữ liệu static trong app
- Giao diện đọc từ sample mặc định khi dữ liệu user trống
- Lưu dữ liệu cũ và không rebuild sau khi profile thay đổi

---

## 9. Kết luận
Dự án Lana đã được chuyển từ mô hình dữ liệu “gần như sample/static” sang mô hình “profile-first / user-driven / single-source”. Đây là hướng đi đúng để đảm bảo app luôn phản ánh đúng thông tin vợ đang được người dùng nhập và không còn dữ liệu thừa hoặc cũ lạc hậu trên màn hình.

---

# 10. Trạng thái triển khai hiện tại (cập nhật 2026-12-11)

## 10.1 Trạng thái chức năng

Các nhóm chức năng cốt lõi đã được triển khai:
- Onboarding lần đầu.
- Quản lý profile và dữ liệu single source of truth.
- Dashboard tổng hợp dữ liệu profile/persisted state.
- Theo dõi chu kỳ, tâm trạng và dự đoán giai đoạn.
- Kỷ niệm profile và kỷ niệm tùy chỉnh.
- Wishlist và nhật ký quà tặng.
- Bí kíp yêu vợ.
- Thông báo và nhắc nhở kỷ niệm.
- Theme sáng/tối/theo hệ thống.
- Import/export JSON và xóa toàn bộ dữ liệu.
- Đồng bộ kỷ niệm khi profile thay đổi.

## 10.2 Kiến trúc hiện tại

- `MainActivity` quản lý navigation và root state.
- `MainViewModel` tải profile, theme và trạng thái onboarding.
- `DataManager` là lớp truy cập SharedPreferences/Gson chính.
- Repository phân tách truy cập profile, anniversary, cycle, task và wishlist/gift.
- Compose là UI layer duy nhất cho các màn hình chính.
- Notification sử dụng guard Android 13 cho permission và guard Android 12 cho VibratorManager.

## 10.3 Resource và cấu hình Android

- `compileSdk=34`, `targetSdk=34`, `minSdk=26` trong cấu hình hiện tại.
- Android SDK 34 và 36 đã được kiểm tra trong môi trường, nhưng SDK/target chưa được nâng vì toolchain AGP 8.3.2 cần tương thích trước.
- `android:allowBackup=false` được giữ để tránh thay đổi chính sách backup khi chưa có dữ liệu backup chính thức.
- `dataExtractionRules` và `fullBackupContent` đã được cấu hình.
- Adaptive launcher icon đã có monochrome drawable.
- Các resource launcher đã được chuyển sang `mipmap-anydpi`; folder `mipmap-anydpi-v26` đã được loại bỏ.

## 10.4 Kết quả kiểm tra gần nhất

- Ngày kiểm tra: 2026-12-11.
- Lint debug: 0 errors.
- Unit test: 27/27 pass, 0 failures, 0 errors.
- Debug assemble: BUILD SUCCESSFUL.
- APK debug: `app/build/outputs/apk/debug/app-debug.apk`.

## 10.5 Dependency và SDK gate

Không thực hiện cập nhật dependency hoặc target SDK đồng loạt. Việc nâng SDK tiếp theo phải đi kèm:
1. Nâng Android Gradle Plugin tương thích.
2. Nâng compile SDK cùng toolchain.
3. Chạy lại lint, unit test và assemble.
4. Kiểm tra notification permission, boot receiver, backup behavior và adaptive icon trên emulator/API mới.

## 10.6 Rủi ro release còn mở

- Target API 34 có thể không còn đáp ứng yêu cầu Play Store nếu chính sách Google phát hành thay đổi.
- Nâng AndroidX có thể yêu cầu nâng AGP và có nguy cơ ABI/API mismatch.
- Backup hiện bị tắt; import/export JSON là cơ chế phục hồi dữ liệu theo tay.
- Chưa có bằng chứng kiểm tra trên thiết bị/API mới sau khi nâng target SDK.

