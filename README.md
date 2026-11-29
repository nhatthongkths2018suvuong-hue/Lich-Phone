# Lịch Âm Dương (Android)

App lịch đơn giản: xem ngày, **Lịch tháng**, **Đổi ngày** (dương ↔ âm). Không cần thư viện ngoài.

## Cách build APK tự động
1. Giải nén, upload toàn bộ lên một repo GitHub (nhánh `main`).
2. Vào tab **Actions** → workflow **Build APK** sẽ tự chạy mỗi lần bạn commit/sửa file.
3. Tải APK ở mục **Releases** của repo (file `LichAmDuong.apk`) hoặc trong **Actions → run → Artifacts**.
   - Nếu workflow báo lỗi quyền tạo Release: Settings → Actions → General → Workflow permissions → chọn **Read and write permissions**.

## Thêm hình nền
Copy ảnh (`.jpg`, `.jpeg`, `.png`, `.webp`) vào thư mục:

    app/src/main/assets/backgrounds/

Mỗi ngày app chọn 1 ảnh (xoay vòng theo thứ tự tên file). Không có ảnh thì dùng nền hồng mặc định.
Nên dùng ảnh dọc, tỉ lệ khoảng 9:19, rộng ≥ 1080 px.

## Thêm danh ngôn
Sửa file `app/src/main/assets/quotes.txt`: mỗi dòng 1 câu (lưu UTF-8). Mỗi ngày hiển thị 1 dòng (xoay vòng).

## Thao tác
- Vuốt trái/phải: ngày sau / ngày trước. Giữ lâu màn hình: về hôm nay.
- Lịch tháng: bấm một ngày để xem ngày đó; vuốt hoặc bấm ‹ › để đổi tháng.
- Đổi ngày: nhập ngày/tháng/năm, kết quả hiện ngay; "Xem ngày này" để mở ngày đó.

## Ghi chú
- File `app/debug.keystore` là khoá ký cố định để các bản build sau cài đè lên bản cũ được.
- Đổi tên/ID app: sửa `applicationId` trong `app/build.gradle.kts` và tên trong `res/values/strings.xml`.
