# Du Lịch 3 Miền — Ứng Dụng Khám Phá, Đặt Dịch Vụ & Đánh Giá Du Lịch Việt Nam

Đồ án học phần **Lập Trình Thiết Bị Di Động (Android)** được thiết kế và tối ưu theo chuẩn **Google Modern Android Development (MAD)**, áp dụng **Clean Architecture + MVVM + Unidirectional Data Flow (UDF)** và cơ sở dữ liệu cục bộ **Offline-First Room SQLite**.

---

## 1. Công Nghệ & Kiến Trúc Cốt Lõi

| Thành phần | Lựa chọn kỹ thuật | Mục đích & Giá trị tối ưu |
|---|---|---|
| **Ngôn ngữ & Chuẩn biên dịch** | Kotlin 2.2 (JVM Target 17), AGP 9.5 | Bất biến hóa model (`@Immutable`), Coroutines & Flow bất đồng bộ |
| **Kiến trúc tổng thể** | Clean Architecture (3 tầng) + MVVM + UDF | Tách biệt tuyệt đối UI, Nghiệp vụ (`domain`) và Dữ liệu (`data`), tuân thủ 5 nguyên lý **SOLID** |
| **Giao diện người dùng** | Jetpack Compose + Material Design 3 | Hỗ trợ đầy đủ **Light Mode & Dark Mode**, Edge-to-Edge, chuẩn Accessibility (48dp touch targets) |
| **Điều hướng màn hình** | Type-Safe Navigation Compose + Kotlinx Serialization | Điều hướng an toàn kiểu dữ liệu (`@Serializable` Routes), xử lý chuẩn System Back Stack |
| **Lưu trữ bền vững** | Room SQLite Database (`2.8.5`) + KSP (`2.3.16`) | Không mất dữ liệu đơn đặt dịch vụ, đánh giá và yêu thích khi xoay màn hình hoặc tắt ứng dụng |
| **Dependency Injection** | Manual DI (`AppContainer`) | Khởi tạo Singleton `TravelDatabase` & `TravelRepository` không dùng Reflection, tối ưu Cold Start |
| **Tối ưu tài nguyên & APK** | Custom `ImageVector` + WebP (`drawable-nodpi`) + R8 Full Mode | Giảm Debug APK từ **61 MB xuống 12.0 MB (-80%)**, Release APK chỉ còn **1.9 MB** |
| **Kiểm thử tự động** | JUnit 4 + Kotlinx Coroutines Test + Fake Repository | 9 kịch bản Unit Test kiểm chứng tìm kiếm tiếng Việt không dấu, Validation, Điểm đánh giá động và CRUD |

---

## 2. Cấu Trúc Thư Mục Mã Nguồn

```text
app/src/main/java/com/example/baitap2/
├── TravelApplication.kt                 # Khởi tạo AppContainer & nạp dữ liệu mẫu lần đầu
├── MainActivity.kt                      # Single-Activity mỏng gọn (29 dòng), cấu hình Edge-to-Edge
├── di/
│   └── AppContainer.kt                  # Quản lý Dependency Injection cho Database & Repository
├── domain/                              # Tầng Nghiệp Vụ (Pure Kotlin, độc lập Android UI/DB)
│   ├── model/                           # @Immutable Models: Place, Booking, Review, ServiceOffering, Region, SortOption
│   ├── repository/TravelRepository.kt   # Hợp đồng trừu tượng (Dependency Inversion)
│   ├── util/VietnameseTextNormalizer.kt # Thuật toán bỏ dấu tiếng Việt (NFD) & định dạng VNĐ
│   └── validation/TravelValidators.kt   # Kiểm tra quy tắc nghiệp vụ nghiêm ngặt cho Booking & Review
├── data/                                # Tầng Dữ Liệu (Offline-First)
│   ├── local/
│   │   ├── TravelDatabase.kt            # Room SQLite Database
│   │   ├── dao/                         # BookingDao, ReviewDao, FavoritePlaceDao (Reactive Flow)
│   │   ├── entity/                      # BookingEntity, ReviewEntity, FavoritePlaceEntity (có đánh Index)
│   │   └── seed/PlaceCatalogDataSource.kt # Danh mục 6 danh thắng 3 miền Bắc - Trung - Nam
│   └── repository/OfflineTravelRepository.kt # Kết hợp luồng dữ liệu trên Dispatchers.IO
└── ui/                                  # Tầng Trình Diễn (Jetpack Compose + ViewModel)
    ├── navigation/TravelNavGraph.kt     # Đồ thị điều hướng Type-Safe: HomeRoute, PlaceDetailRoute, MyTripsRoute
    ├── home/                            # Màn hình Khám phá (Tìm kiếm không dấu, Lọc miền/yêu thích, Sắp xếp)
    ├── detail/                          # Màn hình Chi tiết (Lộ trình, Bí kíp, DatePickerDialog, CRUD Booking & Review)
    ├── bookings/                        # Màn hình Chuyến đi & Điểm đến đã lưu (Tổng hợp chi phí toàn hành trình)
    ├── components/                      # TravelIcons (Vector thuần Kotlin) & CommonComponents
    └── theme/                           # Hệ màu thương hiệu Du Lịch 3 Miền (Emerald, Ocean, Amber) & Typography
```

---

## 3. Hướng Dẫn Biên Dịch & Chạy Kiểm Thử

- **Chạy toàn bộ Unit Tests:**
  ```bash
  ./gradlew testDebugUnitTest
  ```
- **Kiểm tra chất lượng mã nguồn với Android Lint:**
  ```bash
  ./gradlew lintDebug
  ```
- **Đóng gói APK Debug & Release (R8 Optimized):**
  ```bash
  ./gradlew assembleDebug assembleRelease
  ```

Chi tiết phân tích chuyên sâu, cơ sở lý thuyết, sơ đồ kiến trúc và số liệu thực nghiệm phục vụ viết tiểu luận xem tại file `TAI_LIEU_TIEU_LUAN_DO_AN.md`.
