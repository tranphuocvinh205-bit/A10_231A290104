<div align="center">

# Lab A10 — Album ảnh: GridView, RecyclerView &amp; ViewPager2

**INT4211 — Lập trình trên các thiết bị di động**
**Sinh viên:** Trần Phước Vinh — **MSSV:** 231A290104 — **Lớp:** CNTT – LTDD

</div>

## Giới thiệu

Ứng dụng Android **A10_231A290104** (Java + XML, package `vn.edu.vhu.ltdd.a10gallery`) gồm hai màn hình chính:

- **Màn hình lưới ảnh (MainActivity):** 8 ảnh trong `res/drawable` (`anh1.jpg` … `anh8.jpg`) hiển thị bằng `RecyclerView` + `GridLayoutManager`. Bấm **Đổi số cột** để xoay vòng số cột **2 → 3 → 4 → 2** (bắt đầu từ 3 cột: 3 → 4 → 2 → 3) ngay lúc chạy mà không sửa một dòng nào trong Adapter.
- **Màn hình xem ảnh lớn (ViewerActivity):** `ViewPager2` + `AnhPagerAdapter` cho phép vuốt ngang qua lại 8 ảnh, bộ đếm hiển thị dạng **`5 / 8`**, dừng ở ảnh 8 khi vuốt thừa (không quay vòng, không crash). Xoay màn hình vẫn giữ đúng ảnh đang xem nhờ `ViewPager2` tự khôi phục trạng thái.

App đồng thời hoàn thành **cả 4 bài nâng cao** NC1–NC4:

| Bài | Nội dung | Minh chứng |
| --- | --- | --- |
| **NC1** | Dựng lại lưới bằng `GridView` + `BaseAdapter` (ViewHolder tự viết bằng `setTag/getTag`), đổi số cột bằng `setNumColumns` | `GridViewActivity`, `AnhGridAdapter`, ảnh 16–18 |
| **NC2** | Lưới so le bằng `StaggeredGridLayoutManager` (nút **Lưới so le / Lưới đều**), 2 kiểu ô `viewType` | `AnhAdapter` (2 layout ô), ảnh 13–15 |
| **NC3** | Hiệu ứng ảnh bay từ lưới sang màn hình lớn (`ActivityOptionsCompat.makeSceneTransitionAnimation` + `transitionName` dùng chung) | ảnh 09 (chụp giữa lúc chuyển cảnh) |
| **NC4** | Nút xóa trên từng ô, `notifyItemRemoved` + Snackbar **Hoàn tác** (`notifyItemInserted`), lưu danh sách đã xóa qua `onSaveInstanceState` | ảnh 10–12, logcat |

## Công nghệ &amp; môi trường kiểm thử

| Hạng mục | Giá trị |
| --- | --- |
| Ngôn ngữ / package | Java 11 / `vn.edu.vhu.ltdd.a10gallery` |
| compileSdk / targetSdk / minSdk | 37 / 37 / 24 |
| Android Gradle Plugin / Gradle | 9.4.1 / 9.6.0 (Gradle Wrapper có sẵn) |
| Thư viện chính | `androidx.recyclerview:recyclerview:1.4.0`, `androidx.viewpager2:viewpager2:1.1.0`, `material:1.14.0`, `appcompat:1.8.0` |
| Thiết bị kiểm thử | AVD Pixel 6 — API 35 (Android 15), 1080 × 2400, 420 dpi, x86_64 |
| IDE | Android Studio AI-261.26222.65.2614.16204760 (JBR OpenJDK 25.0.3) |

## Cấu trúc mã nguồn

```text
A10_231A290104/
├─ app/src/main/
│  ├─ java/vn/edu/vhu/ltdd/a10gallery/
│  │  ├─ MainActivity.java        # Lưới RecyclerView: đổi số cột, NC2, NC3, NC4, lưu trạng thái
│  │  ├─ AnhAdapter.java          # RecyclerView.Adapter: ViewHolder, 2 viewType, callback interface
│  │  ├─ ViewerActivity.java      # ViewPager2 xem ảnh lớn, bộ đếm x / 8, khôi phục trang
│  │  ├─ AnhPagerAdapter.java     # Adapter cho ViewPager2 (tên transition cho NC3)
│  │  ├─ GridViewActivity.java    # NC1: màn hình GridView + BaseAdapter
│  │  └─ AnhGridAdapter.java      # NC1: BaseAdapter + ViewHolder setTag/getTag
│  └─ res/
│     ├─ drawable/anh1..anh8.jpg  # 8 ảnh, mỗi ảnh < 200 KB
│     ├─ layout/                  # activity_main, item_anh, item_anh_so_le, item_anh_grid, ...
│     └─ values/                  # strings.xml, colors.xml, themes.xml
├─ docs/
│  ├─ BaoCao_LabA10_TranPhuocVinh_231A290104.docx / .pdf   # Báo cáo đầy đủ
│  ├─ A10_231A290104_demo.mp4     # Video demo (67 giây, 720 × 1600)
│  ├─ logcat_A10_231A290104.txt   # Logcat phiên chạy end-to-end
│  ├─ logcat_xoay_luoi_A10_231A290104.txt  # Logcat xoay màn hình lưới sau khi xóa ảnh
│  └─ screenshots/                # 20 ảnh minh chứng (01–18 giao diện, 19–20 logcat)
├─ gradle/libs.versions.toml
├─ build.gradle.kts / settings.gradle.kts
└─ README.md
```

## Cách build &amp; chạy

1. Mở thư mục `A10_231A290104` bằng Android Studio, để Gradle tự đồng bộ (hoặc chạy `gradlew.bat assembleDebug`).
2. Bật một AVD (đã kiểm thử với Pixel 6 API 35) rồi bấm **Run**.
3. Hoặc build &amp; cài bằng dòng lệnh:

```powershell
$env:JAVA_HOME = "C:\Program Files\Android\Android Studio\jbr"
.\gradlew.bat assembleDebug
adb install -r app\build\outputs\apk\debug\app-debug.apk
adb shell am start -n vn.edu.vhu.ltdd.a10gallery/.MainActivity
adb logcat -s A10_231A290104:D
```

> Lưu ý khi chạy AVD trong môi trường không có màn hình đồ họa: có thể khởi động emulator với `-no-window -gpu swiftshader_indirect` (xem phần xử lý sự cố trong báo cáo).

## Kết quả kiểm thử (7 kịch bản)

| # | Thao tác | Kết quả quan sát |
| --- | --- | --- |
| 1 | Mở app | Lưới 3 cột, 8 ảnh hiển thị đủ, ô đều nhau, ảnh không méo; log `LayoutManager = GridLayoutManager(3)`, `onCreateViewHolder #1…#8` |
| 2 | Cuộn lên xuống nhiều lần | Lưới đều 3 cột chứa đủ 8 ảnh trong màn hình nên không có gì để cuộn (`soLanTaoO=8`). Ở lưới so le 2 cột (NC2) lưới cuộn được; cuộn nhiều lần không tạo thêm ViewHolder nào (vẫn 16: 8 ô đều + 8 ô so le) |
| 3 | Bấm “Đổi số cột” | Lưới đổi 3 → 4 → 2 → 3 cột, ảnh 01–04; Adapter không đổi, `soLanTaoO` giữ nguyên 8 |
| 4 | Chạm ảnh thứ 5 | Mở `ViewerActivity` đúng Ảnh 5, bộ đếm “5 / 8”; log `onAnhClick: viTri=4 [Ảnh 5]`, `Viewer onCreate: … viTriMo=4, pager.getCurrentItem()=4` |
| 5 | Vuốt sang trái vài lần | Ảnh và bộ đếm đổi theo: `onPageSelected: trang 6/8`, `7/8`, `8/8` |
| 6 | Vuốt tới ảnh cuối rồi vuốt tiếp | Dừng ở ảnh 8 (bộ đếm “8 / 8”), không quay vòng, không crash |
| 7 | Xoay ngang màn hình xem ảnh | Vẫn đúng ảnh đang xem (8/8), ảnh hiển thị vừa khung; log `onRestoreInstanceState: ViewPager2 tự khôi phục trang 8/8` |

## Ảnh minh chứng tiêu biểu

| ![](docs/screenshots/01_luoi_3cot.png) | ![](docs/screenshots/02_luoi_4cot.png) | ![](docs/screenshots/03_luoi_2cot.png) | ![](docs/screenshots/04_ve_3cot.png) |
| :---: | :---: | :---: | :---: |
| Lưới 3 cột | 4 cột | 2 cột | Về lại 3 cột |
| ![](docs/screenshots/05_xem_anh5.png) | ![](docs/screenshots/06_vuot_sang_6.png) | ![](docs/screenshots/07_anh_cuoi_8.png) | ![](docs/screenshots/08_xoay_ngang.png) |
| Xem Ảnh 5 — “5 / 8” | Vuốt sang Ảnh 6 | Ảnh cuối — “8 / 8” | Xoay ngang vẫn ở 8/8 |

Toàn bộ 20 ảnh nằm trong [`docs/screenshots/`](docs/screenshots/).

## Minh chứng &amp; báo cáo

- **Báo cáo đầy đủ (Word/PDF):** `docs/BaoCao_LabA10_TranPhuocVinh_231A290104.docx` — gồm Checkpoint 1 &amp; 2, bảng 7 kịch bản, bảng đối chiếu Lab A9, bảng so sánh GridView, 3 câu hỏi phân tích, 4 bài nâng cao NC1–NC4, bảng thang điểm, câu hỏi ôn tập, phụ lục logcat và xử lý sự cố.
- **Video demo (67 giây):** [`docs/A10_231A290104_demo.mp4`](docs/A10_231A290104_demo.mp4) — quay liên tục trên AVD Pixel 6: mở app → đổi số cột → lưới so le → GridView → xóa/hoàn tác → xem Ảnh 5 → vuốt 6, 7 → xoay ngang → ảnh 8 → quay lại lưới.
- **Logcat:** [`docs/logcat_A10_231A290104.txt`](docs/logcat_A10_231A290104.txt) (82 dòng) và [`docs/logcat_xoay_luoi_A10_231A290104.txt`](docs/logcat_xoay_luoi_A10_231A290104.txt) (36 dòng).

## Tham khảo

- Hướng dẫn thực hành Lab A10 — INT4211, Khoa CNTT, Đại học Văn Hiến.
- Tài liệu Android Developers: RecyclerView, GridLayoutManager, StaggeredGridLayoutManager, ViewPager2, Activity transitions.
