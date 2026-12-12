# Kế hoạch tính năng Widget / Nhắc quà / Ảnh nhật ký

## User stories

- Là người dùng, tôi muốn xem widget đếm ngược dịp gần nhất để không bỏ lỡ kỷ niệm khi chưa mở app.
- Là người dùng, tôi muốn đặt số ngày nhắc trước (N ngày) cho từng kỷ niệm để chuẩn bị quà đúng lúc.
- Là người dùng, tôi muốn lưu ghi chú và ảnh trong nhật ký quà/kỷ niệm để giữ lại ký ức.
- Là người dùng, tôi muốn dữ liệu mới được sao lưu, khôi phục và xóa đồng bộ với dữ liệu Lana.

## Tiêu chí chấp nhận

- Widget hiển thị tiêu đề và số ngày tới dịp kỷ niệm gần nhất; nhấn widget mở màn hình kỷ niệm.
- Mỗi kỷ niệm tùy chỉnh cho phép nhập `reminderDaysBefore` trong khoảng 0–365 ngày.
- Khi profile thay đổi, kỷ niệm sinh từ profile được đồng bộ lại và nhắc nhở được lập lại.
- Người dùng có thể thêm nhật ký kèm một ảnh; ảnh được nén, lưu trong Room và hiển thị lại.
- Export JSON dùng `schemaVersion = 2` và gồm `diaryEntries`; validation/import chỉ nhận schema 2.
- Xóa toàn bộ dữ liệu xóa nhật ký Room, ảnh nhúng dữ liệu và dữ liệu sao lưu liên quan.

## Thay đổi schema Room

- Tăng database Room từ version 1 lên 2.
- Thêm bảng `diary_entries`:
  - `id TEXT PRIMARY KEY`
  - `title TEXT NOT NULL`
  - `entryDate TEXT NOT NULL`
  - `note TEXT NOT NULL`
  - `imageBase64 TEXT NOT NULL`
  - `createdAtMillis INTEGER NOT NULL`
- Migration `1 -> 2`: `CREATE TABLE IF NOT EXISTS diary_entries`.

## Luồng dữ liệu profile -> sync -> reminder

1. `WifeProfileScreen` cập nhật profile và gọi `MainViewModel.updateProfile`.
2. Profile được lưu bằng Room và `AnniversaryRepository.syncWithProfile` rebuild các kỷ niệm nguồn PROFILE.
3. `ReminderScheduler.rescheduleAll` lập lại nhắc theo `reminderDaysBefore` của từng kỷ niệm.
4. Widget được yêu cầu cập nhật sau reload/cập nhật profile và sau thay đổi kỷ niệm.
