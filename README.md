# 🌙 H2Calendar - Ứng Dụng Lịch Âm Dương & Ngày Giỗ Việt Nam

<p align="center">
  <img src="app/src/main/res/mipmap-xxhdpi/ic_launcher.png" alt="H2Calendar Logo" width="120"/>
</p>

<p align="center">
  <b>H2Calendar</b> là ứng dụng Lịch Âm Dương chuẩn Việt Nam hiện đại, nhẹ mượt và giàu tính năng. Được xây dựng hoàn toàn bằng <b>Jetpack Compose</b> & <b>Material 3</b>, ứng dụng giúp bạn dễ dàng tra cứu Âm Lịch, quản lý Ngày Giỗ, Lễ Tết và cài đặt nhắc nhở tự động.
</p>

<p align="center">
  <a href="#-tính-năng-nổi-bật"><img src="https://img.shields.io/badge/Platform-Android-green.svg?style=flat-square&logo=android" alt="Platform"></a>
  <a href="#-công-nghệ-sử-dụng"><img src="https://img.shields.io/badge/Language-Kotlin-orange.svg?style=flat-square&logo=kotlin" alt="Language"></a>
  <a href="#-công-nghệ-sử-dụng"><img src="https://img.shields.io/badge/UI-Jetpack%20Compose-blue.svg?style=flat-square&logo=jetpackcompose" alt="UI"></a>
  <a href="app/build.gradle.kts"><img src="https://img.shields.io/badge/Version-1.0.0-brightgreen.svg?style=flat-square" alt="Version"></a>
  <a href="LICENSE"><img src="https://img.shields.io/badge/License-MIT-blue.svg?style=flat-square" alt="License"></a>
</p>

---

## 🌟 Tính Năng Nổi Bật

### 📅 1. Xem Lịch Âm Dương Trực Quan
- **Lịch Tháng & Cả Năm**: Tra cứu chi tiết từng ngày Dương Lịch song song với Âm Lịch theo múi giờ Việt Nam (GMT+7).
- **Thông Tin Can Chi & Tiết Khí**: Tính toán Can Chi của Ngày/Tháng/Năm, Hoàng Đạo, Hắc Đạo, Giờ Hoàng Đạo chuẩn xác.
- **Năm Nhuận Âm Lịch**: Xử lý chính xác các tháng nhuận theo thuật toán thiên văn Việt Nam.

### 🕯️ 2. Quản Lý Ngày Giỗ & Sự Kiện
- **Tạo & Theo Dõi**: Thêm, sửa, xóa các ngày giỗ gia đình, sự kiện tâm linh, rằm, mùng 1, lễ tết.
- **Lặp Theo Âm Lịch / Dương Lịch**: Tự động tính toán ngày giỗ xảy ra tiếp theo và đếm ngược số ngày còn lại.
- **Sao Lưu & Phục Hồi**: Hỗ trợ xuất/nhập danh sách ngày giỗ dưới dạng file dữ liệu để chia sẻ hoặc lưu trữ an toàn.

### 🔄 3. Bộ Chuyển Đổi Ngày Thông Minh
- Đổi nhanh giữa **Dương Lịch ↔ Âm Lịch** cho bất kỳ ngày nào từ quá khứ đến tương lai.
- Tra cứu tức thì các thông tin Can Chi, Tiết Khí tương ứng sau khi chuyển đổi.

### 🔔 4. Thông Báo & Nhắc Nhở Tự Động
- Cài đặt nhắc nhở trước **1 ngày** hoặc **đúng ngày** Giỗ, Rằm, Mùng 1.
- Tự động khôi phục lịch nhắc nhở khi thiết bị khởi động lại (`BOOT_COMPLETED`).
- Tích hợp `AlarmManager` giúp nhắc nhở chính xác theo thời gian thực.

### 📱 5. Widget Màn Hình Chính (App Widgets)
- **Widget Âm Lịch Gọn (Small Widget)**: Xem nhanh ngày Âm/Dương ngay trên màn hình chính.
- **Widget Hôm Nay & Ngày Giỗ (Today Widget)**: Hiển thị thông tin chi tiết hôm nay và các sự kiện/ngày giỗ sắp diễn ra.
- Hỗ trợ tối ưu cho cả Android tiêu chuẩn và **MIUI / HyperOS (Xiaomi)**.

---

## 🛠️ Công Nghệ Sử Dụng (Tech Stack)

| Thành phần | Công nghệ / Thư viện |
| :--- | :--- |
| **Language** | [Kotlin 2.0+](https://kotlinlang.org/) |
| **UI Framework** | [Jetpack Compose](https://developer.android.com/jetpack/compose) & [Material 3](https://m3.material.io/) |
| **Architecture** | Component-based State Management (`AppState`, StateFlow/Compose States) |
| **Asynchronous** | Kotlin Coroutines |
| **Notifications & Alarms** | Android `AlarmManager`, `BroadcastReceiver`, `NotificationManager` |
| **App Widgets** | Android AppWidget Provider & MIUI Widget Extension |
| **Build System** | Gradle (Kotlin DSL - `build.gradle.kts`) |
| **Minimum SDK** | Android 7.0 (API 24) |
| **Target SDK** | Android 15 (API 35) |

---

## 📂 Cấu Trúc Dự Án (Project Structure)

```text
H2Calendar/
├── app/
│   ├── src/main/
│   │   ├── java/net/h00nghaii/h2calendar/
│   │   │   ├── lunar/            # Thuật toán Lịch Âm, Can Chi, Tiết Khí & Ngày Giỗ
│   │   │   ├── notifications/    # Receiver & Scheduler xử lý thông báo nhắc nhở
│   │   │   ├── ui/               # Giao diện Jetpack Compose (Screens, Components, Theme)
│   │   │   │   ├── components/   # Các Dialog, Card, Button tái sử dụng
│   │   │   │   ├── screens/      # Màn hình Lịch Tháng, Cả Năm, Sự Kiện, Đổi Ngày
│   │   │   │   └── theme/        # Màu sắc, Typography, Dimensions, Theme Mode
│   │   │   ├── widget/           # Xử lý App Widget màn hình chính (Small & Today)
│   │   │   └── MainActivity.kt   # Activity chính của ứng dụng
│   │   └── res/                  # Resources (Icons, Layouts widget, XML info, Strings)
│   └── build.gradle.kts          # Cấu hình Gradle module app
├── build.gradle.kts              # Cấu hình Gradle dự án gốc
├── settings.gradle.kts           # Cấu hình cài đặt module
└── .gitignore                    # Cấu hình bỏ qua các file tạm/cache
```

---

## 🚀 Hướng Dẫn Biên Dịch & Cài Đặt (Getting Started)

### Yêu cầu môi trường:
- **Android Studio**: Ladybug / 2024.2.1 trở lên
- **JDK**: Version 17
- **Android SDK**: API 35 (Compile SDK)

### Các bước thực hiện:

1. **Clone Repository**:
   ```bash
   git clone https://github.com/h00nghaii/H2Calendar.git
   cd H2Calendar
   ```

2. **Mở dự án trong Android Studio**:
   - Mở Android Studio ➔ Chọn `Open` ➔ Trỏ tới thư mục `H2Calendar`.
   - Đợi Gradle Sync hoàn tất.

3. **Chạy ứng dụng**:
   - Kết nối máy thiết bị thật hoặc mở Emulator (Android 7.0+).
   - Bấm nút **Run (Shift + F10)** hoặc chạy lệnh Gradle:
     ```bash
     ./gradlew assembleDebug
     ```

---

## 📄 Giấy Phép (License)

Dự án được phát hành theo giấy phép [MIT License](LICENSE). Bạn hoàn toàn có thể tự do sử dụng, chỉnh sửa và phát triển.

---

<p align="center">
  Phát triển bởi <b>h00nghaii</b> ❤️
</p>
