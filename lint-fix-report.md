# Báo cáo fix lint

Ngày: 2026-12-11

## Kết quả verification

- Lint debug: **0 errors, 9 warnings**
- Unit test: **27/27 passed**, 0 failures, 0 errors
- Debug assemble: **BUILD SUCCESSFUL**
- APK: `app/build/outputs/apk/debug/app-debug.apk`
- VS Code diagnostics: không có lỗi trong file đã sửa

## Đã thực hiện

- Chuẩn hóa modifier Compose trong `DatePickerField` và `ConfirmDeleteDialog`; xác nhận `EmptyStateCard` truyền modifier gốc.
- Giữ guard `TIRAMISU`/`S`; cảnh báo SDK O đã không còn trong mã hiện tại.
- Giữ `allowBackup=false`, `dataExtractionRules` và `fullBackupContent`.
- Thêm monochrome drawable cho launcher và chuyển adaptive icon sang `mipmap-anydpi`.
- Xác nhận `primary_rose` không còn trong source và report hiện tại.
- Kiểm tra SDK: máy có Android 34 và 36.

## Dependency / Target SDK gate

- Target SDK và compile SDK vẫn giữ ở 34 vì AGP 8.3.2 và toolchain hiện tại không tương thích với các bản mới nhất của AndroidX.
- Thử cập nhật AndroidX sang nhóm mới nhất bị phản hồi AAR metadata: các dependency yêu cầu compile SDK 37 và AGP 9.1 trở lên.
- Đã rollback đầy đủ SDK và dependency về cấu hình build thành công trước đó.
- Các cảnh báo còn lại chỉ gồm `OldTargetApi` và `GradleDependency`; không còn cảnh báo Compose modifier, obsolete SDK/resource, monochrome icon hoặc unused color.

## Gate

- Không có test failure/error.
- Không có lint error.
- Không có build crash sau rollback.
- Không phát sinh thay đổi persistence, notification hoặc navigation.
- Target SDK không đổi, nên không phát sinh thay đổi permission/backup behavior cần emulation retest.
