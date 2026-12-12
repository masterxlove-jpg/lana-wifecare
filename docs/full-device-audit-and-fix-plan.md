# Lana — Báo cáo full test thiết bị thật & kế hoạch redesign/fix

Ngày kiểm tra: 2026-12-12
Thiết bị: Samsung SM-A175F (A17)
Phiên bản thử nghiệm: `a9db10f` — signed release APK từ GitHub Actions run `48936550637`
Mục tiêu: xác nhận ổn định chức năng, tìm nguyên nhân crash chu kỳ, và đề xuất hướng giao diện iOS-style hiện đại cho Android Compose.

## 1. Tổng kết điều hành

- Tìm thấy lỗi blocking: **mở mục Chu Kỳ làm app thoát ngay**.
- Nguyên nhân kỹ thuật đã xác định: màn hình Chu Kỳ tính `progress = dayOfCycle.toFloat() / cycleLengthDays.toFloat()` ngay cả khi dữ liệu chu kỳ chưa hoàn chỉnh; khi `cycleLengthDays = 0`, Compose nhận `NaN` và ném `IllegalArgumentException: current must not be NaN`.
- Kết quả smoke test các route khác: Dashboard, Hồ Sơ, Kỷ Niệm, Bí Kíp Yêu Vợ và Cài Đặt đều mở được; process Lana tồn tại sau mỗi route.
- Giao diện hiện tại hoạt động nhưng thiếu tính nhất quán cao hơn, dùng emoji làm icon chính, nhiều card/shape/elevation tự chèn, ít hierarchy rõ ràng và copy quá “promotional”.

## 2. Phát hiện lỗi AndroidRuntime

### Lỗi P0 — Chu kỳ crash lần đầu hoặc chưa cấu hình

**Kết quả thiết bị**
- Mở mục `Chu Kỳ` bằng bottom navigation.
- App process kết thúc.
- Android crash buffer ghi:
  - `java.lang.IllegalArgumentException: current must not be NaN`
  - `Process: com.lana.wifecare`

**Root cause**
- `CycleData()` mặc định có `cycleLengthDays = 0` và `isComplete()` trả về false.
- `DataManager.calculateCycleInfo()` đã xử lý dữ liệu chưa hoàn chỉnh an toàn.
- Tuy nhiên `CycleTrackerScreen.kt` không xử lý dữ liệu chưa hoàn chỉnh tại progress indicator:

```kotlin
progress = { dayOfCycle.toFloat() / cycleData.cycleLengthDays.toFloat() }
```

- `0 / 0 = NaN`, không hợp lệ với Compose `LinearProgressIndicator`/progress state.

**Vị trí liên quan**
- `app/src/main/java/com/lana/wifecare/ui/CycleTrackerScreen.kt:261`
- `app/src/main/java/com/lana/wifecare/data/Models.kt:85-92`
- `app/src/main/java/com/lana/wifecare/data/DataManager.kt:604-632`

**Đề xuất fix tối thiểu**
1. Tính progress bằng một hàm an toàn:

```kotlin
val cycleProgress = if (cycleData.cycleLengthDays > 0) {
    (dayOfCycle.toFloat() / cycleData.cycleLengthDays.toFloat()).coerceIn(0f, 1f)
} else {
    0f
}
```

2. Khi dữ liệu chưa hoàn chỉnh, hiển thị empty/setup state thay vì dùng vòng tròn/metric 0/0.
3. Hiển thị nút `Thiết lập chu kỳ` mở đúng dialog cập nhật.
4. Thêm unit test cho `CycleData()` và UI test cho trạng thái chưa cấu hình.

## 3. Ma trận test thiết bị thật

| Nhóm | Hành vi | Kết quả | Ghi chú |
|---|---|---|---|
| Khởi động app | Launch sau force-stop | Đạt | App mở Dashboard và process tồn tại |
| Dashboard | Tải card, kỷ niệm, nhiệm vụ | Đạt | Dữ liệu profile/kỷ niệm có hiển thị |
| Hồ Sơ | Mở route | Đạt | Thông tin profile và các section hiển thị |
| Chu Kỳ | Mở route lần đầu/khi chưa có dữ liệu | Lỗi P0 | App thoát với `NaN` progress |
| Kỷ Niệm | Mở route | Đạt | Danh sách và countdown render |
| Bí Kíp | Mở route | Đạt | Gợi ý hẹn hò và lời nhắn render |
| Cài Đặt | Mở từ icon top bar | Đạt | Nhắc nhở, theme và privacy render |
| App stability | PID sau route test | Đạt ngoài Chu Kỳ | Process tồn tại sau các route khác |

## 4. Điểm giao diện cần ưu tiên redesign

### Hiện trạng

- Có nhiều card vuông góc, spacing không thống nhất và quá nhiều thông tin trong một màn hình.
- Bottom bar đang mang phong cách Material mặc định, trong khi top bar và danh mục còn nhiều copy viết hoa/emoji.
- Chu Kỳ là màn hình dài, có nhiều card gần nhau, không có tiêu điểm rõ ràng.
- Dashboard có section nhưng không phân bậc action/priority tốt.
- Một số controls và cards chưa sử dụng semantic color role ở toàn bộ các màn hình.
- Typography chưa tận dụng scale, visual weight và content hierarchy đủ mạnh.

### Định hướng iOS-style hiện đại cho Android Compose

Không sao chép Liquid Glass như một hiệu ứng tràn màn hình. Áp dụng nguyên tắc “tầng nổi dành cho navigation và control, nội dung dùng surface mờ/rõ ràng” theo Apple HIG:

- Giữ tab bar nổi ở đáy cho điều hướng top-level.
- Tối đa 5 tabs; mỗi tab có icon + nhãn ngắn.
- Không dùng tab bar để đặt action; action đặt trong toolbar hoặc floating action khi thật cần.
- Content layer dùng nền sáng/tối trung tính, card trắng/dark elevation cực nhẹ.
- Corner radius nhất quán: 16–20 dp cho card, 12 dp cho control nhỏ.
- Spacing theo hệ 4/8/12/16/24 dp.
- Dùng typography hierarchy thay vì nhiều cấp font size tùy ý.
- Màu accent chỉ dành cho trạng thái tương tác, action chính và badge quan trọng.
- Motion ngắn, dùng enter/exit fade nhẹ, tránh animation tự do gây mất bối cảnh.
- Hạn chế emoji làm icon điều hướng; emoji chỉ dùng trong content cá nhân hoặc insights.
- Giữ contrast và secondary text legible trong light/dark mode.

### Mẫu giao diện đề xuất

1. **Top bar**
   - Tiêu đề lớn có thể đọc nhanh.
   - Subtext ngắn chỉ khi cần định danh context.
   - Settings là icon nhạt, không cạnh tranh title.

2. **Dashboard**
   - Hero “Hôm nay” chứa 1 trạng thái quan trọng nhất.
   - Quick actions dạng 2–3 nút rộng, không tạo quá nhiều card.
   - Card chu kỳ tóm tắt, không lặp toàn bộ insight ở trên dashboard.
   - Nhiệm vụ hiện trong grouped list thay vì independent Surface.

3. **Chu Kỳ**
   - Trạng thái setup khác biệt rõ với dữ liệu đã nhập.
   - Hiển thị 1 progress ring, 1 forecast row, 1 mood card.
   - Cẩm nang dài tách thành expandable sections.
   - Dialog chỉnh sửa chuyển thành bottom sheet khi có thể để tránh dialog quá cao trên màn hình nhỏ.

4. **Profile / Kỷ niệm / Toolkit / Settings**
   - Dùng grouped sections thay nhiều card độc lập.
   - Form dùng Material 3 outlined fields nhưng thống nhất padding/label.
   - Settings dùng cấu trúc grouped list iOS-like.

## 5. Kế hoạch triển khai theo pha

### Pha 1 — Stability fix P0

- Guard mọi progress/ratio state, không render NaN/Infinity.
- Chuẩn hóa dữ liệu CycleData chưa hoàn chỉnh.
- Render setup state cho màn hình Chu Kỳ.
- Thêm unit test và Compose UI test cho trạng thái đầu tiên.
- Chạy lint/unit test/assemble trên máy.
- Cài APK mới lên A17 và repeat case `mở Chu Kỳ → Cập nhật chu kỳ → lưu`.

**Acceptance criteria**
- Không crash với `CycleData()`.
- Màn hình Chu Kỳ mở và hiển thị setup state rõ ràng.
- Có thể lưu chu kỳ hợp lệ.
- Sau lưu, progress và dự đoán hiển thị trong khoảng hợp lệ.
- Không có NaN, ngày chu kỳ sai định dạng hoặc chia cho zero.

### Pha 2 — Design system foundation

- Tạo semantic theme tokens: background, surface, elevated surface, grouped surface, primary, onPrimary, outline, muted.
- Chuẩn hóa typography và shape.
- Tạo reusable components: SectionHeader, GroupedCard, MetricCard, PrimaryActionRow, EmptyState, BottomSheet fields.
- Loại bỏ hardcoded light-theme colors trong các screen.

### Pha 3 — Pilot redesign

- Redesign Dashboard trước.
- Sau đó redesign Chu Kỳ và Settings.
- Giữ navigation information architecture để giảm rủi ro logic.
- Thêm light/dark preview và test accessibility cơ bản.

### Pha 4 — Full UI migration

- Profile
- Anniversary
- Toolkit
- Onboarding
- Dialog và bottom sheets
- Widget anniversary nếu có

### Pha 5 — Device release QA

- Test Samsung Galaxy A17 API thực tế.
- Test theme system/light/dark.
- Test font scale lớn.
- Test orientation và kích thước nhỏ.
- Test onboarding, profile update, cycle setup/save, anniversaries, toolkit, settings, app lock.
- Cài bản release-signed qua GitHub Actions.

## 6. Tài nguyên nghiên cứu

- Apple HIG: https://developer.apple.com/design/human-interface-guidelines/
- Apple HIG — Materials / Liquid Glass: https://developer.apple.com/design/human-interface-guidelines/materials
- Apple HIG — Tab bars: https://developer.apple.com/design/human-interface-guidelines/tab-bars
- Apple HIG — Navigation and search: https://developer.apple.com/design/human-interface-guidelines/navigation-and-search
- Android Now in Android: https://github.com/android/nowinandroid
- Android Compose Samples: https://github.com/android/compose-samples

## 7. Quyết định đề xuất

**Không nên thay đổi toàn bộ UI trước khi fix P0.**

Lộ trình an toàn:

1. Fix crash chu kỳ và regression test.
2. Cài, xác nhận trên điện thoại Samsung thực tế.
3. Redesign design system và pilot Dashboard/Chu Kỳ.
4. Migrate từng màn hình theo token semantic.
5. Build signed APK qua GitHub Actions và cài lại để full QA.

## 8. Trạng thái triển khai - cập nhật 2026-12-12

### Pha 1 đã hoàn thành

- Thêm `CycleData.progressFor(dayOfCycle)` để khóa kết quả trong khoảng `0f..1f` và trả `0f` cho dữ liệu không hợp lệ.
- Thêm setup state cho màn hình Chu Kỳ khi chưa có dữ liệu hoặc dữ liệu chưa hoàn chỉnh.
- Thay direct division trong `LinearProgressIndicator` bằng progress helper.
- Thêm regression test cho dữ liệu chu kỳ rỗng, zero-length và progress clamped.
- `testDebugUnitTest`: BUILD SUCCESSFUL với 48 tests, 0 failures.

### Pha 2-4 đã triển khai

- Tạo `LanaSpacing` và `LanaShapes` làm design tokens chung.
- Tạo `LanaSectionHeader` và `LanaGroupedCard` để tái sử dụng cho grouped UI.
- Bottom navigation chuyển sang selected/outlined icon theo trạng thái thay vì emoji navigation.
- Dashboard đã dùng semantic Material 3 roles cho card, text, divider và progress.
- Chu Kỳ đã có setup state, safe progress và pilot theme-aware card; root screen không dùng light-only background.
- Cài Đặt đang dùng Material 3 surface/secondary text semantic cho grouped cards.
- Profile, Anniversary và Toolkit đã chuyển root background sang `MaterialTheme.colorScheme.background`.

### Pha 5 đang chuẩn bị

- Chạy compile/lint/unit test/assemble.
- Trigger signed release workflow.
- Cài APK mới lên Samsung A17 và repeat test Chu Kỳ.

## 9. Kết quả triển khai Pha 1-5

- Pha 1: hoàn thành cycle setup guard và safe progress helper.
- Pha 2: hoàn thành spacing, shape và reusable grouped components.
- Pha 3: hoàn thành pilot redesign cho Dashboard, Chu Kỳ và bottom navigation.
- Pha 4: hoàn thành migration nền cho Profile, Anniversary, Toolkit và Cài Đặt theo Material 3 semantic roles.
- Pha 5:
  - `lintDebug testDebugUnitTest assembleDebug`: BUILD SUCCESSFUL.
  - Signed GitHub Actions run `48943062382`: BUILD SUCCESSFUL.
  - Signed release APK đã build thành công bằng Gradle và cài lên Samsung SM-A175F.
  - QA mở Chu Kỳ: hiển thị setup state `Thiết lập chu kỳ của vợ`, app process vẫn sống.
  - Crash buffer sau fix không còn `IllegalArgumentException: current must not be NaN`.

Commit triển khai chính: `be02416 fix: guard cycle setup and modernize navigation UI`
