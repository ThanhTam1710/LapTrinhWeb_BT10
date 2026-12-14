# BT10 - Spring Security 6 + Nimbus JOSE JWT + Refresh & Revoke Token

- **Sinh viên thực hiện:** Nguyễn Thanh Tâm
- **MSSV:** 24133052
- **Môn học:** Lập trình Web (WEPR330479) - HCMUTE
- **Cổng chạy mặc định:** `http://localhost:8005`

---

## 1. Nội dung đã hoàn thành theo yêu cầu BT10
1. **Bài tập ví dụ trong bài giảng JWT:**
   - Xác thực Stateless với Spring Security 6 + `OncePerRequestFilter` (`JwtAuthenticationFilter`).
   - API `/auth/signup`, `/auth/login`, `/users/me`, `/users/`, xử lý ngoại lệ tập trung `GlobalExceptionHandler`.
   - Giao diện Thymeleaf + Bootstrap 5 + jQuery AJAX (`login.html`, `profile.html`, `mainjs.js`).
2. **Sử dụng thư viện Nimbus (`nimbus-jose-jwt`) thay thế JJWT:**
   - Ký và xác thực JWT bằng `MACSigner`, `MACVerifier`, `SignedJWT`, `JWTClaimsSet` (`JWSAlgorithm.HS256`) trong `JwtService`.
   - Đã loại bỏ hoàn toàn các dependency của JJWT khỏi `pom.xml`.
3. **Quản lý Token (`Refresh Token` & `Revoke Token`) trong Database:**
   - Entity `Token` (`tokens` table) + `TokenRepository` lưu Access Token, Refresh Token, trạng thái `revoked` & `expired`, thời gian hết hạn.
   - `POST /auth/refresh-token`: Kiểm tra Refresh Token hợp lệ trong DB, thu hồi token cũ và cấp cặp Access Token + Refresh Token mới.
   - `POST /auth/revoke` & `POST /auth/logout`: Thu hồi token trong DB; `JwtAuthenticationFilter` kiểm tra trạng thái token trong DB nên token đã revoke bị từ chối ngay lập tức.
   - `GET /users/tokens`: Hiển thị lịch sử Token và trạng thái trực tiếp trên trang `/user/profile`.

---

## 2. Hướng dẫn chạy nhanh
```bash
mvn spring-boot:run
```
Mở trình duyệt tại: `http://localhost:8005`

*(Mặc định sử dụng **H2 In-Memory Database** để chạy ngay lập tức; có sẵn cấu hình SQL Server được comment trong `src/main/resources/application.properties`).*

---

## 3. Tài khoản kiểm thử nhanh (Mật khẩu: `123456`)
| Họ tên | Email | Mật khẩu |
|---|---|---|
| Nguyễn Thanh Tâm | `tamnt@hcmute.edu.vn` | `123456` |
| Quản Trị Viên (Admin) | `admin@hcmute.edu.vn` | `123456` |

## 4. Các bước kiểm thử dành cho giảng viên
1. Mở `http://localhost:8005` -> chuyển về `/login`.
2. Bấm nút điền nhanh **Nguyễn Thanh Tâm** -> bấm **Đăng nhập (Sinh JWT)** -> chuyển sang `/user/profile`.
3. Kiểm tra thông tin cá nhân, avatar, Access Token (Nimbus HS256), Refresh Token và bảng **Lịch sử Token trong Database**.
4. Bấm **Làm mới Token (Refresh)** -> quan sát token cũ chuyển sang *Đã thu hồi / Hết hạn* và token mới được cấp.
5. Bấm **Thu hồi Token (Revoke)** -> token bị đánh dấu thu hồi trong DB và request gọi `/users/me` ngay sau đó bị từ chối, chuyển về `/login`.
