# DocumentPro (Document Reader)

Ứng dụng Android đọc và xử lý tài liệu: xem Office/PDF, quản lý file trên thiết bị, và bộ công cụ PDF (merge, split, compress, khóa/mở khóa, ảnh → PDF, in…).

---

## Yêu cầu & Build

| Mục | Giá trị |
|-----|---------|
| **Package** | `com.example.documenpro` |
| **minSdk** | 24 |
| **targetSdk / compileSdk** | 36 |
| **Ngôn ngữ** | Java 11 |
| **Build** | Android Gradle Plugin 8.13 |

```bash
./gradlew assembleDebug
```

---

## Luồng chính của ứng dụng

### 1. Khởi động & onboarding

```mermaid
flowchart TD
    A[SplashActivity] --> B{Intent từ app khác?}
    B -->|Có URI| C[MainActivity + file ngoài]
    B -->|Không| D{Đã chọn ngôn ngữ?}
    D -->|Chưa| E[LanguageActivity]
    D -->|Rồi| F[MainActivity]
    E --> F
```

- **SplashActivity**: hiển thị splash, xin consent quảng cáo (UMP), khởi tạo AdMob, đếm ngược ~4 giây rồi điều hướng.
- **LanguageActivity** (lần đầu): chọn ngôn ngữ qua thư viện **MultiLanguages**, lưu vào `SharedPreferenceUtils`.
- Nếu mở file từ app khác (intent `VIEW`), URI được truyền sang **MainActivity** qua `KEY_DATA_FROM_OUTSIDE`.

### 2. Màn hình chính (MainActivity)

Bottom navigation gồm 3 tab (ViewPager):

| Tab | Fragment | Chức năng |
|-----|----------|-----------|
| **Files** | `FilesFragment` | Duyệt tài liệu theo loại: PDF, Word, Excel, PPT, TXT |
| **Tools** | `ToolsFragment` | Lưới công cụ PDF |
| **Settings** | `SettingFragment` | Cài đặt, ngôn ngữ, dark mode, đánh giá app… |

- Quét file qua **MediaStore** (`Utils.countFile()`) với bộ lọc MIME trong `GlobalConstant`.
- Mở file → `Utils.openFile()` → **ViewOfficeActivity** (editor Office/PDF).
- Lịch sử mở file, yêu thích, bookmark lưu trong **SQLite** (`DbHelper`).

### 3. Xem & chỉnh sửa tài liệu

```
Chọn file → Utils.openFile() → ViewOfficeActivity (extends AppNUIActivity)
                                    ↓
                         Artifex SOLib / lib_office.jar
                         (Word, Excel, PPT, PDF, TXT, ảnh…)
```

- **ViewOfficeActivity** kế thừa `com.artifex.sonui.AppNUIActivity` — engine **Artifex SmartOffice (SODK)** trong `libs/lib_office.jar`.
- Hỗ trợ mở từ file manager hệ thống (intent-filter MIME rộng trong `AndroidManifest`).
- Package `com.artifex.sonui.*` chứa UI editor: `NUIDocView`, slide show, chọn đường dẫn…

### 4. Luồng công cụ PDF (Tools)

```mermaid
flowchart LR
    T[ToolsFragment] --> C{Loại tool}
    C -->|Merge| M[MergeChooseFileActivity → MergeReorderActivity]
    C -->|Split / Compress / Lock / Unlock / Print / PDF→Ảnh| CH[ChooseFileActivity]
    C -->|Ảnh→PDF| PH[Matisse chọn ảnh → ArrangePhotoActivity]
    M --> EX[ExecutingActivity]
    CH --> EX
    PH --> EX
    EX --> R[Kết quả: mở / chia sẻ PDF]
```

**ExecutingActivity** là trung tâm xử lý nền: nhận `TOOL_TYPE` từ Intent, gọi **Executor** tương ứng trên `ExecutorService` (background thread), cập nhật progress UI, hiển thị kết quả.

| Tool | Activity chuẩn bị | Executor / Logic |
|------|-------------------|------------------|
| Merge PDF | `MergeChooseFileActivity`, `MergeReorderActivity` | `MergedPdfExecutor` |
| Split PDF | `SplitChooseFileActivity`, `ChooseFileActivity` | `SplitFileExecutor` |
| Compress | `ChooseFileActivity` | `CompressActivityExecutor` |
| Lock PDF | `ChooseFileActivity` + dialog mật khẩu | `SetPasswordActivityExecutor` |
| Unlock PDF | `ChooseFileActivity` + dialog mật khẩu | `RemovePasswordActivityExecutor` |
| Ảnh → PDF | Matisse → `ArrangePhotoActivity` | `PhotoToPdfExecutor` |
| In PDF | `ChooseFileActivity` | `PdfPrintHelper` (Android Print API) |
| Your PDF | `CreatedPdfActivity` | Tab theo loại file đã tạo (Merge, Split, Compress…) |

File kết quả lưu dưới `Documents/AllPdf/` (Merged, Split, Compressed, Image2Pdf, Lock… — xem `GlobalConstant`).

### 5. Luồng phụ

- **SearchActivity**: tìm kiếm tài liệu (`SearchViewModel`).
- **ListFileActivity / SelectActivity**: danh sách file theo loại (Recent, Favorite, All…).
- **OnBoardActivity**: giới thiệu lần đầu (nếu bật).
- **SettingsActivity**: cài đặt chi tiết.

---

## Công nghệ theo lớp

### UI & Android framework

| Thư viện | Vai trò |
|----------|---------|
| AndroidX (AppCompat, Material, Activity, ConstraintLayout) | UI cơ bản, Material Design |
| ViewPager + BottomNavigationView | Tab Files / Tools / Settings |
| DrawerLayout + NavigationView | Menu phụ |
| Lottie | Animation hoàn thành task |
| Glide | Load ảnh (thumbnail, photo picker) |
| SmartRefreshLayout (custom) | Pull-to-refresh danh sách file |
| AdvRecyclerView | RecyclerView nâng cao (kéo thả merge) |
| Dexter | Xin quyền runtime |
| EdgeToEdge | Insets / edge-to-edge |

### Công nghệ business logic (trọng tâm)

#### Xử lý PDF

| Thư viện | Phiên bản | Dùng cho |
|----------|-----------|----------|
| **iTextPDF** | 5.5.13.4 | **Merge** (`PdfCopy`), **Split** (`PdfReader`/`PdfCopy`), **Compress** (nén stream ảnh trong PDF qua `PdfStamper`), **Khóa/mở khóa** (`PdfReader`/`PdfStamper`/`PdfWriter`) |
| **PDFBox Android** (`com.tom-roush:pdfbox-android`) | 2.0.27.0 | **Ảnh → PDF**: tạo `PDDocument`, thêm trang theo kích thước ảnh, vẽ JPEG |
| **Android PDF Viewer** + **Pdfium** | 3.2.0-beta06 | Render PDF, đếm trang (`getPageCountPDF`), phát hiện PDF có mật khẩu (`PdfPasswordException`) |
| **Android PdfRenderer** | SDK | Thumbnail PDF (`Utils.displayPDFThumbnail`) |

Logic PDF tập trung tại:

- `executor/` — tác vụ nặng chạy background
- `utils/Utils.java` — mật khẩu PDF, quét file, mở tài liệu, thumbnail
- `utils/ImageUtils.java` — nén/ xoay bitmap (compress PDF, ảnh → PDF)

#### Xem & sửa Office

| Thành phần | Vai trò |
|------------|---------|
| **lib_office.jar** (Artifex SOLib / SODK) | Engine native xem và chỉnh sửa Word, Excel, PowerPoint, PDF, TXT, CSV, RTF, HWP… |
| `com.artifex.sonui.*` | Activity, editor view, session tài liệu |
| `ViewOfficeActivity` | Entry point tích hợp với app |

#### Lưu trữ & dữ liệu

| Thành phần | Vai trò |
|------------|---------|
| **SQLite** (`DbHelper`, `pdf_history.db`) | Recent, Favorite, Last opened page, Bookmarks |
| **MediaStore** | Quét file theo MIME trên external storage |
| **SharedPreferenceUtils** | Ngôn ngữ, dark mode, ads count, onboarding flags |
| **MyApplication** | Singleton: danh sách merge/split/ảnh tạm, App Open Ad lifecycle |

#### Ảnh & media

| Thư viện | Vai trò |
|----------|---------|
| **Matisse** (module `photopick/`) | Chọn nhiều ảnh → PDF |
| **GlideEngine** | Engine load ảnh cho Matisse |
| **ExifInterface** | Xoay ảnh đúng orientation khi tạo PDF |

#### In ấn

| Thành phần | Vai trò |
|------------|---------|
| **Android PrintManager** (`PdfPrintHelper`) | In file PDF qua system print dialog |

#### Bất đồng bộ & sự kiện

| Thư viện | Vai trò |
|----------|---------|
| **RxJava 3 + RxAndroid** | Reactive streams (một số luồng dữ liệu) |
| **EventBus** | Broadcast cập nhật UI (`DataUpdateEvent`) |
| **ExecutorService** | Pattern chính cho merge/split/compress/… trong `executor/` |
| **AsyncTask** | Một số tác vụ quét file cũ (FilesFragment, MainActivity) |

#### Đa ngôn ngữ

| Thư viện | Vai trò |
|----------|---------|
| **MultiLanguages** (getActivity) | 17 ngôn ngữ, attach base context |
| `values-*/strings.xml` | Resource dịch |

### Quảng cáo & monetization

| Thư viện | Vai trò |
|----------|---------|
| Google Mobile Ads (AdMob) | Banner, interstitial, native, App Open Ad |
| User Messaging Platform (UMP) | Consent GDPR |
| Shimmer | Placeholder loading ad |

---

## Cấu trúc thư mục chính

```
app/src/main/java/com/example/documenpro/
├── ui/
│   ├── activities/     # Splash, Main, Executing, ChooseFile, ViewOffice…
│   ├── fragments/      # Files, Tools, Settings, yourpdf/*
│   └── dialog/         # Password, Sort, Rate, Language…
├── executor/           # Logic PDF nền (merge, split, compress…)
├── utils/              # Utils, ImageUtils, AdsUtils, DialogUtils
├── db/                 # DbHelper, SQLite schema
├── model/              # Document, PDFModel, Tools, Language
├── adapter/            # RecyclerView adapters
├── helper/             # PdfPrintHelper, drag-drop merge
├── ads/                # AdMob wrappers
├── photopick/          # Matisse photo picker
└── viewmodel/          # SearchViewModel, RecentDataSingleton

app/src/main/java/com/artifex/sonui/   # Artifex Office SDK (editor)
app/libs/lib_office.jar                # Native Office engine
```

---

## Quyền ứng dụng

- `INTERNET`, `ACCESS_NETWORK_STATE` — quảng cáo
- `READ/WRITE_EXTERNAL_STORAGE`, `MANAGE_EXTERNAL_STORAGE` — đọc/ghi tài liệu
- `POST_NOTIFICATIONS` — thông báo (nếu dùng)

Quyền được kiểm tra qua `Utils.checkPermission()` / Dexter trước khi chạy tool.

---

## Ghi chú phát triển

- Output PDF mặc định: `Documents/AllPdf/<Loại>/` trên external storage.
- **ExecutingActivity** dùng `WeakReference` tới Activity để tránh leak khi chạy background.
- PDF có mật khẩu: compress bị từ chối; unlock cần password qua dialog.
- Test AdMob ID trong manifest (`ca-app-pub-3940256099942544~…`) — thay bằng ID production trước khi release.
