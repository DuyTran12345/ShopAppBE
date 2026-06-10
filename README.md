# 🛒 ShopApp — Backend API

> **RESTful API backend** cho ứng dụng thương mại điện tử, xây dựng bằng **Spring Boot 3.5** với đầy đủ tính năng: xác thực JWT, tích hợp thanh toán SePay, gửi email qua Kafka, và lưu trữ đa cơ sở dữ liệu.

---

## 📋 Mục lục

- [Giới thiệu](#-giới-thiệu)
- [Công nghệ sử dụng](#-công-nghệ-sử-dụng)
- [Kiến trúc hệ thống](#-kiến-trúc-hệ-thống)
- [Tính năng chính](#-tính-năng-chính)
- [Cơ sở dữ liệu](#-cơ-sở-dữ-liệu)
- [Cấu trúc project](#-cấu-trúc-project)
- [API Endpoints](#-api-endpoints)
- [Cài đặt & Chạy](#-cài-đặt--chạy)
- [Biến môi trường](#-biến-môi-trường)
- [Tác giả](#-tác-giả)

---

## 🌟 Giới thiệu

**ShopApp Backend** là phần server-side của một ứng dụng thương mại điện tử hoàn chỉnh. Dự án được xây dựng theo mô hình **Layered Architecture** (Controller → Service → Repository), áp dụng các best practices của Spring Boot như:

- Phân quyền theo Role/Permission với **Spring Security + JWT**
- **Đa cơ sở dữ liệu**: MySQL (dữ liệu nghiệp vụ), MongoDB (QR code, banner, đánh giá, giao dịch), Redis (cache, token blacklist)
- **Event-driven** với Apache Kafka để gửi email thông báo bất đồng bộ
- Tích hợp thanh toán trực tuyến qua **SePay Webhook + QR Code**
- Đăng nhập **Google OAuth2** (Outbound Identity)

---

## 🛠 Công nghệ sử dụng

| Công nghệ | Phiên bản | Mục đích |
|---|---|---|
| **Java** | 21 | Ngôn ngữ lập trình chính |
| **Spring Boot** | 3.5.0 | Framework backend |
| **Spring Security** | (tích hợp) | Xác thực & phân quyền |
| **Spring Data JPA** | (tích hợp) | ORM với MySQL |
| **Spring Data MongoDB** | (tích hợp) | Tương tác MongoDB |
| **Spring Data Redis** | 3.5.3 | Cache & Token blacklist |
| **Spring Kafka** | (tích hợp) | Messaging bất đồng bộ |
| **Spring Cloud OpenFeign** | 2025.0.0 | HTTP client khai báo |
| **OAuth2 Resource Server** | (tích hợp) | Xác thực JWT |
| **MySQL** | — | Database chính (quan hệ) |
| **MongoDB** | — | Database phụ (NoSQL) |
| **Redis** | — | Cache & session management |
| **Apache Kafka** | — | Message broker |
| **Lombok** | 1.18.30 | Giảm boilerplate code |
| **MapStruct** | 1.5.5 | Mapping DTO ↔ Entity |
| **dotenv-java** | 2.2.4 | Quản lý biến môi trường |
| **commons-io** | 2.16.1 | Xử lý file I/O |
| **Nimbus JOSE JWT** | (tích hợp) | Tạo & xác thực JWT token |
| **JavaFaker** | 1.0.2 | Tạo dữ liệu mẫu |

---

## 🏗 Kiến trúc hệ thống

```
┌─────────────────────────────────────────────────────────┐
│                    Client (Frontend)                     │
│                  http://127.0.0.1:5501                  │
└───────────────────────┬─────────────────────────────────┘
                        │ HTTP REST
                        ▼
┌─────────────────────────────────────────────────────────┐
│            ShopApp Backend  :15555/shop                 │
│  ┌──────────┐  ┌──────────┐  ┌──────────────────────┐  │
│  │Controller│→ │ Service  │→ │    Repository         │  │
│  └──────────┘  └──────────┘  └──────────────────────┘  │
│                    │                    │                │
│              ┌─────▼─────┐    ┌────────▼──────────┐    │
│              │   Kafka   │    │  MySQL / MongoDB   │    │
│              │ (Events)  │    │  / Redis           │    │
│              └─────┬─────┘    └───────────────────┘    │
│                    │ NotificationEvent                   │
│              ┌─────▼─────┐                              │
│              │  Resend   │  (Email Service)              │
│              │   API     │                              │
│              └───────────┘                              │
└─────────────────────────────────────────────────────────┘
          │ Webhook                        │ QR
          ▼                               ▼
    ┌───────────┐                  ┌─────────────┐
    │  SePay    │                  │  SePay QR   │
    │ (Payment) │                  │   API       │
    └───────────┘                  └─────────────┘
```

---

## ✨ Tính năng chính

### 🔐 Xác thực & Phân quyền
- **Đăng ký / Đăng nhập** bằng username + password
- **Đăng nhập Google OAuth2** (Outbound Authentication)
- **JWT Access Token** (HS512, hiệu lực 7 ngày) + **Refresh Token** (10 ngày)
- **OTP xác thực tài khoản** qua email sau đăng ký
- **Quên mật khẩu** → gửi link đặt lại qua email
- **Đổi mật khẩu** → tự động vô hiệu hóa tất cả token cũ (Token Blacklist với Redis)
- **Logout** → invalidate token (lưu vào MySQL + Redis)
- **Phân quyền RBAC**: Role (ADMIN / USER) + Permission (CRUD_USER, CRUD_ROLE, CRUD_PERMISSION)
- **Khởi tạo tự động** tài khoản admin mặc định khi ứng dụng khởi động

### 🛍 Quản lý sản phẩm
- CRUD sản phẩm với **upload ảnh** (tối đa 100MB, hỗ trợ jpg/jpeg/png/gif/webp)
- Thông tin kỹ thuật chi tiết: màn hình, CPU, RAM, storage, pin, camera, OS, GPU,...
- Quản lý **danh mục** (Category) và **thương hiệu** (Brand)
- **Phân trang** sản phẩm theo danh mục
- Quản lý **tồn kho** (stockQuantity, minStockLevel)
- **Sản phẩm nổi bật** (isFeatured)

### 🛒 Giỏ hàng & Đơn hàng
- CRUD giỏ hàng theo user
- Tạo đơn hàng từ giỏ hàng hoặc trực tiếp
- **Áp dụng mã giảm giá** (Coupon) vào đơn hàng
- Hủy coupon đã áp dụng
- Hủy đơn hàng
- **Xác nhận đơn hàng** (confirm)
- Quản lý trạng thái đơn hàng (pending, processing, shipped, delivered, cancelled,...)
- Phân trang & lọc đơn hàng của user theo trạng thái
- Đếm số lượng đơn theo loại

### 💳 Thanh toán (SePay Integration)
- Tạo **QR Code thanh toán** VPBank (số tài khoản thực)
- Kiểm tra trạng thái QR Code
- **SePay Webhook**: tự động xác nhận thanh toán khi nhận callback
- Lưu lịch sử giao dịch SePay vào MongoDB
- QR Code có thông tin: số tài khoản, tên ngân hàng, số tiền, nội dung chuyển khoản

### 📧 Thông báo Email (Kafka + Resend)
- Gửi email **bất đồng bộ** qua Kafka message broker
- Sử dụng **Resend API** để gửi email thực tế
- Các loại email: xác thực tài khoản (OTP), đặt lại mật khẩu
- Domain email: `noreply@dev.duytran.store`

### 🎫 Mã giảm giá (Coupon)
- CRUD mã giảm giá (Admin)
- Loại giảm giá: FIXED (số tiền cố định) / PERCENT (phần trăm)
- Giới hạn số lần dùng tổng & theo user
- Thời hạn sử dụng (startDate, endDate)
- Giá đơn tối thiểu để áp dụng (minOrderAmount)
- Giảm tối đa (maxDiscountAmount)

### ⭐ Đánh giá sản phẩm
- Thêm / xem / xóa đánh giá (Review) lưu trong **MongoDB**
- Điểm đánh giá từ 1.0 đến 5.0 sao
- Xem đánh giá theo sản phẩm (public, không cần đăng nhập)

### 🖼 Banner & Media
- Quản lý banner quảng cáo (Admin) lưu trong **MongoDB**
- Upload/download file media (ảnh sản phẩm, avatar)
- Phục vụ static file qua `/file/media/download/**`

### 👤 Quản lý người dùng (Admin)
- CRUD người dùng
- Xem profile public của user
- Quản lý Role & Permission

---

## 🗄 Cơ sở dữ liệu

### MySQL — Dữ liệu nghiệp vụ quan hệ
| Bảng | Mô tả |
|---|---|
| `user` | Người dùng (username, email, phone, address, roles,...) |
| `product` | Sản phẩm với thông số kỹ thuật chi tiết |
| `category` | Danh mục sản phẩm |
| `brand` | Thương hiệu |
| `orders` | Đơn hàng |
| `order_details` | Chi tiết đơn hàng (sản phẩm, số lượng, giá) |
| `cart` | Giỏ hàng |
| `coupon` | Mã giảm giá |
| `use_coupon` | Lịch sử dùng coupon |
| `payment_method` | Phương thức thanh toán |
| `product_images` | Ảnh sản phẩm |
| `role` | Vai trò |
| `permission` | Quyền hạn |
| `invalidated_token` | Token đã logout/hết hạn |
| `otp` | OTP xác thực |
| `file_management` | Quản lý file media |

### MongoDB — Dữ liệu NoSQL
| Collection | Mô tả |
|---|---|
| `banner` | Banner quảng cáo |
| `qr_code` | QR Code thanh toán |
| `sepay_transaction` | Lịch sử giao dịch SePay |
| `review` | Đánh giá sản phẩm |

### Redis — Cache
| Key | Mục đích |
|---|---|
| Token blacklist | Quản lý token sau khi đổi mật khẩu |
| Cache layer | Spring Cache với type redis |

---

## 📁 Cấu trúc project

```
ShopAppBE/
├── src/main/java/
│   ├── com/duytranth28_38/ShopApp/
│   │   ├── ShopAppApplication.java       # Entry point
│   │   ├── configuration/                # Cấu hình ứng dụng
│   │   │   ├── ApplicationInitConfig.java    # Khởi tạo dữ liệu mặc định
│   │   │   ├── RedisConfig.java              # Cấu hình Redis
│   │   │   ├── SepayConfig.java              # Cấu hình SePay & webhook filter
│   │   │   └── security/
│   │   │       ├── SecurityConfig.java           # Spring Security + JWT
│   │   │       ├── CustomJwtDecoder.java         # Custom JWT decoder
│   │   │       ├── CorsConfig.java               # CORS configuration
│   │   │       └── JwtAuthenticationEntryPoint.java
│   │   ├── controller/
│   │   │   ├── common/                   # API dùng chung (user & admin)
│   │   │   │   ├── AuthenticationController.java
│   │   │   │   ├── ProductController.java
│   │   │   │   ├── CategoryController.java
│   │   │   │   ├── BrandController.java
│   │   │   │   ├── CartController.java
│   │   │   │   ├── OrderController.java
│   │   │   │   ├── PaymentController.java
│   │   │   │   ├── ReviewController.java
│   │   │   │   └── FileController.java
│   │   │   ├── admin/                    # API chỉ dành cho Admin
│   │   │   │   ├── UserController.java
│   │   │   │   ├── BannerController.java
│   │   │   │   ├── CouponController.java
│   │   │   │   ├── PaymentMethodController.java
│   │   │   │   ├── RoleController.java
│   │   │   │   └── PermissionController.java
│   │   │   └── event/                    # Xử lý Kafka event
│   │   │       ├── EmailController.java
│   │   │       └── NotificationController.java
│   │   ├── entity/                       # JPA & MongoDB entities
│   │   ├── dto/                          # Request & Response DTOs
│   │   ├── service/
│   │   │   ├── interfaces/               # Service contracts
│   │   │   └── impl/                     # Service implementations
│   │   ├── repository/                   # JPA & MongoDB repositories
│   │   │   ├── httpClient/               # Feign clients (Google OAuth2, SePay)
│   │   │   └── file/                     # File storage repository
│   │   ├── mapper/                       # MapStruct mappers
│   │   ├── enums/                        # Enumerations
│   │   │   ├── Role.java                 # ADMIN, USER
│   │   │   ├── Status.java               # Trạng thái đơn hàng
│   │   │   ├── DiscountType.java         # FIXED, PERCENT
│   │   │   ├── PaymentStatus.java
│   │   │   └── OwnerType.java
│   │   ├── exception/                    # Custom exceptions & error codes
│   │   ├── utils/                        # Utility classes
│   │   │   ├── JwtUtil.java              # JWT generate/verify
│   │   │   ├── SecurityUtils.java        # Lấy thông tin user hiện tại
│   │   │   ├── CouponUtil.java           # Logic tính toán giảm giá
│   │   │   ├── PageUtils.java            # Phân trang
│   │   │   └── email/                    # Email utilities
│   │   └── validator/                    # Custom Bean Validation
│   └── event/dto/
│       └── NotificationEvent.java        # Kafka event DTO
├── src/main/resources/
│   ├── application.yaml                  # Cấu hình chính
│   ├── kafka/                            # Kafka SSL certificates
│   ├── static/img/                       # Lưu trữ ảnh upload
│   └── templates/                        # Email templates
├── logs/                                 # Log files
├── pom.xml                               # Maven dependencies
└── run.bat                               # Script chạy ứng dụng
```

---

## 🔌 API Endpoints

> Base URL: `http://localhost:15555/shop`

### 🔓 Public Endpoints (không cần xác thực)

#### Authentication
| Method | Endpoint | Mô tả |
|---|---|---|
| `POST` | `/auth/login` | Đăng nhập |
| `POST` | `/auth/register` | Đăng ký tài khoản |
| `POST` | `/auth/logout` | Đăng xuất |
| `POST` | `/auth/introspect` | Kiểm tra token |
| `POST` | `/auth/refresh-token` | Làm mới token |
| `POST` | `/auth/forgot-password` | Quên mật khẩu |
| `GET` | `/auth/reset-password` | Đặt lại mật khẩu |
| `POST` | `/auth/verify-account` | Xác thực tài khoản bằng OTP |
| `POST` | `/auth/resend-otp` | Gửi lại OTP |
| `POST` | `/auth/outbound/authentication` | Đăng nhập Google OAuth2 |

#### Sản phẩm & Danh mục (Public)
| Method | Endpoint | Mô tả |
|---|---|---|
| `GET` | `/products/active?page=1&size=8` | Danh sách sản phẩm đang bán (phân trang) |
| `GET` | `/products/active/{id}` | Chi tiết sản phẩm |
| `GET` | `/products/active/category/{categoryId}` | Sản phẩm theo danh mục |
| `GET` | `/category/active/**` | Danh mục đang hoạt động |
| `GET` | `/brand/active/**` | Thương hiệu đang hoạt động |
| `GET` | `/banner/**` | Danh sách banner |
| `GET` | `/review/product/**` | Đánh giá theo sản phẩm |
| `GET` | `/file/media/download/**` | Download ảnh/media |

### 🔒 Protected Endpoints (yêu cầu JWT)

#### Authentication
| Method | Endpoint | Mô tả |
|---|---|---|
| `PUT` | `/auth/change-password` | Đổi mật khẩu |

#### Sản phẩm (Admin)
| Method | Endpoint | Mô tả |
|---|---|---|
| `POST` | `/products` | Thêm sản phẩm mới (multipart/form-data) |
| `PUT` | `/products/{id}` | Cập nhật sản phẩm |
| `DELETE` | `/products/{id}` | Xóa sản phẩm |
| `GET` | `/products` | Tất cả sản phẩm |
| `GET` | `/products/{id}` | Chi tiết sản phẩm (bao gồm inactive) |

#### Giỏ hàng
| Method | Endpoint | Mô tả |
|---|---|---|
| `POST` | `/cart` | Thêm vào giỏ hàng |
| `GET` | `/cart` | Xem giỏ hàng |
| `PUT` | `/cart/{id}` | Cập nhật giỏ hàng |
| `DELETE` | `/cart/{id}` | Xóa khỏi giỏ hàng |

#### Đơn hàng
| Method | Endpoint | Mô tả |
|---|---|---|
| `POST` | `/orders` | Tạo đơn hàng |
| `POST` | `/orders/base` | Tạo đơn hàng (mua trực tiếp) |
| `POST` | `/orders/carts` | Tạo đơn hàng từ giỏ hàng |
| `GET` | `/orders/{id}` | Chi tiết đơn hàng |
| `GET` | `/orders/user/all` | Đơn hàng của tôi (phân trang, lọc theo type) |
| `GET` | `/orders/user/all/count` | Đếm đơn hàng theo loại |
| `PUT` | `/orders/{id}` | Cập nhật đơn hàng |
| `PUT` | `/orders/cancel/{id}` | Hủy đơn hàng |
| `PUT` | `/orders/confirm/{id}` | Xác nhận đơn hàng |
| `POST` | `/orders/apply-coupon/{id}` | Áp dụng mã giảm giá |
| `POST` | `/orders/cancel-apply-coupon/{id}` | Hủy mã giảm giá |
| `POST` | `/orders/payment/{id}` | Tạo yêu cầu thanh toán |

#### Thanh toán
| Method | Endpoint | Mô tả |
|---|---|---|
| `POST` | `/payment/qr-code` | Tạo QR Code thanh toán |
| `POST` | `/payment/qr-code/check` | Kiểm tra trạng thái QR |
| `POST` | `/payment/sepay/webhooks` | Webhook nhận kết quả thanh toán |

#### Đánh giá
| Method | Endpoint | Mô tả |
|---|---|---|
| `POST` | `/review` | Thêm đánh giá |
| `DELETE` | `/review/{id}` | Xóa đánh giá |

#### Quản lý người dùng (Admin)
| Method | Endpoint | Mô tả |
|---|---|---|
| `GET` | `/users` | Danh sách users |
| `GET` | `/users/profile/{id}` | Xem profile user (public) |
| `PUT` | `/users/{id}` | Cập nhật thông tin user |
| `DELETE` | `/users/{id}` | Xóa user |

#### Quản lý khác (Admin)
| Method | Endpoint | Mô tả |
|---|---|---|
| `POST/GET/PUT/DELETE` | `/banner/**` | Quản lý banner |
| `POST/GET/PUT/DELETE` | `/coupon/**` | Quản lý mã giảm giá |
| `POST/GET/PUT/DELETE` | `/category/**` | Quản lý danh mục |
| `POST/GET/PUT/DELETE` | `/brand/**` | Quản lý thương hiệu |
| `POST/GET/PUT/DELETE` | `/payment-method/**` | Quản lý phương thức thanh toán |
| `POST/GET/PUT/DELETE` | `/role/**` | Quản lý role |
| `POST/GET/PUT/DELETE` | `/permission/**` | Quản lý permission |

---

## 🚀 Cài đặt & Chạy

### Yêu cầu hệ thống

- **JDK 21**
- **Maven 3.9+**
- **MySQL** (port 3307)
- **MongoDB** (port 27017)
- **Redis** (port 6379)
- **Apache Kafka** (port 9094)

### Bước 1: Clone project

```bash
git clone https://github.com/DuyTran12345/ShopAppBE.git
cd ShopAppBE
```

### Bước 2: Cấu hình cơ sở dữ liệu

Tạo database MySQL:
```sql
CREATE DATABASE kynghephanmem CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

Tạo database MongoDB và user:
```js
use shop_app
db.createUser({ user: "root", pwd: "root", roles: ["readWrite"] })
```

### Bước 3: Cấu hình biến môi trường

Tạo file `.env` tại thư mục gốc:

```env
SINGER-KEY=your-jwt-secret-key-min-512-bits
CLIENT-ID=your-google-oauth2-client-id
CLIENT-SECRET=your-google-oauth2-client-secret
RESEND-KEY=your-resend-api-key
SEPAY-KEY=your-sepay-api-key
```

### Bước 4: Chạy ứng dụng

```bash
# Dùng Maven Wrapper
./mvnw spring-boot:run

# Hoặc dùng script có sẵn (Windows)
run.bat

# Hoặc build và chạy jar
./mvnw clean package -DskipTests
java -jar target/ShopApp-0.0.1-SNAPSHOT.jar
```

Ứng dụng sẽ khởi động tại: **http://localhost:15555/shop**

### Tài khoản Admin mặc định

Ứng dụng tự động tạo tài khoản admin khi khởi động lần đầu:
```
Username: admin
Password: admin
```
> ⚠️ Vui lòng đổi mật khẩu ngay sau lần đăng nhập đầu tiên!

---

## 🔧 Biến môi trường

| Biến | Mô tả | Bắt buộc |
|---|---|---|
| `SINGER-KEY` | Secret key để ký JWT (tối thiểu 512-bit) | ✅ |
| `CLIENT-ID` | Google OAuth2 Client ID | ✅ |
| `CLIENT-SECRET` | Google OAuth2 Client Secret | ✅ |
| `RESEND-KEY` | API Key của Resend.com để gửi email | ✅ |
| `SEPAY-KEY` | API Key của SePay để xác thực webhook | ✅ |

---

## ⚙️ Cấu hình mặc định

| Thông số | Giá trị |
|---|---|
| Server port | `15555` |
| Context path | `/shop` |
| JWT valid duration | `7 ngày` (604800 giây) |
| JWT refreshable duration | `10 ngày` (864000 giây) |
| Max file upload | `100MB` |
| Định dạng ảnh cho phép | `jpg, jpeg, png, gif, webp` |
| Log file | `logs/duytrans-shop.log` |
| Log rotation | `50MB / file`, lưu `30 ngày`, tổng tối đa `500MB` |

---

## 📊 Sơ đồ quan hệ thực thể (ERD tóm tắt)

```
User ─────┬────── Role ──── Permission
          │
          ├────── Cart ─── Product ─── Category
          │                    └────── Brand
          │
          └────── Order ──── OrderDetails ─── Product
                    │
                    └────── Coupon
                    └────── PaymentMethod

[MongoDB]
Banner | QRCode | SepayTransaction | Review
```

---

## 🤝 Tác giả

**Trần Văn Duy**
- MSSV: 2823156498
- Lớp: TH28.38

---

## 📄 License

Project này được phát triển cho mục đích học tập và thực tập.
