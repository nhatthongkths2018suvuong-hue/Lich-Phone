# Lịch Việt (Android)

Ứng dụng xem lịch dương – âm lịch Việt Nam, giao diện đơn giản.

## Cách dùng
1. Tạo repository mới trên GitHub, giải nén file zip rồi đẩy toàn bộ nội dung lên nhánh `main`
   (nhớ đẩy cả thư mục `.github`).
2. Mỗi lần push, GitHub Actions (file `.github/workflows/build.yml`) tự build APK.
3. Tải APK ở một trong hai nơi:
   - Tab **Actions** → chọn lần chạy mới nhất → mục **Artifacts** → `LichViet-apk`
   - Mục **Releases** → bản `Bản mới nhất` → `LichViet.apk`

## Hình nền
Bỏ ảnh (`.jpg`, `.jpeg`, `.png`, `.webp`) vào `app/src/main/assets/backgrounds/`.
Mỗi lần mở app (hoặc chạm vào màn hình, hoặc vuốt đổi ngày) sẽ chọn ngẫu nhiên 1 ảnh.
Nên dùng ảnh dọc, cỡ khoảng 1080×2400 để nhẹ máy.

## Danh ngôn
Sửa file `app/src/main/assets/quotes.txt`: mỗi dòng là một câu (lưu UTF-8).

## Thao tác trên màn hình chính
- Vuốt trái/phải: sang ngày sau/trước
- Chạm 1 lần: đổi ngẫu nhiên hình nền + danh ngôn
- Chạm 2 lần: về hôm nay
