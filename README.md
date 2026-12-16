# DSA Blog

Blog chia sẻ kiến thức về cấu trúc dữ liệu và giải thuật, xây dựng theo mô hình MVC bằng Java Servlet + JSP (Jakarta EE 10, Tomcat 10.1), SQL Server và Maven.

---

## 1. Yêu cầu môi trường

- **JDK 21**
- **Maven 3.9+**
- **Tomcat 10.1** (Bắt buộc dùng Tomcat 10.1+ do dự án sử dụng `jakarta.*`, không tương thích với Tomcat 9 / `javax.*`)
- **SQL Server** (bản Developer, Express hoặc Docker)

---

## 2. Hướng dẫn khởi chạy

### Bước 1: Khởi động SQL Server
Nếu dùng Docker:
```bash
docker run -e ACCEPT_EULA=Y -e MSSQL_SA_PASSWORD='DoiMatKhau_123' -p 1433:1433 -d mcr.microsoft.com/mssql/server:2022-latest
```

### Bước 2: Tạo CSDL và nạp dữ liệu mẫu
Mở file `database/setup.sql` trong SSMS / Azure Data Studio rồi Execute, hoặc dùng lệnh:
```bash
sqlcmd -S localhost -U sa -P "DoiMatKhau_123" -C -f 65001 -i database/setup.sql
```
*Lưu ý: Script sẽ tạo database `dsablog`, 4 bảng (`Users`, `Category`, `Post`, `Comment`) và nạp dữ liệu khởi tạo.*

### Bước 3: Cấu hình kết nối CSDL
Sao chép `src/main/resources/db.properties.example` thành `src/main/resources/db.properties` và điều chỉnh thông tin:
```properties
DB_HOST=localhost
DB_PORT=1433
DB_NAME=dsablog
DB_USER=sa
DB_PWD=DoiMatKhau_123
```
*(File này đã được cấu hình trong `.gitignore` để không bị lộ mật khẩu).*

### Bước 4: Đóng gói và chạy trên Tomcat
```bash
mvn clean package
```
Chép file WAR tại `target/dsa-blog.war` vào thư mục `webapps/` của Tomcat 10.1, khởi động Tomcat và truy cập:
<http://localhost:8080/dsa-blog/>

---

## 3. Tài khoản thử nghiệm

| Email | Mật khẩu | Vai trò | Ghi chú |
|---|---|---|---|
| `admin@example.com` | `ChangeMe123!` | `ADMIN` | Toàn quyền quản trị bài viết, danh mục, thống kê và bình luận |

*Bạn cũng có thể tự tạo thêm tài khoản mới tại trang Đăng ký (`/register`). Các tài khoản tự đăng ký sẽ có vai trò `AUTHOR`.*

---

## 4. Các chức năng chính

### Phân hệ công khai
- **Trang chủ (`/` hoặc `/home`)**: Giới thiệu blog, hiển thị 6 bài viết mới nhất kèm thẻ danh mục, độ khó, độ phức tạp thuật toán và lượt xem.
- **Danh sách bài viết (`/posts`)**: Tìm kiếm theo tiêu đề, lọc bài viết theo danh mục và mức độ khó (EASY, MEDIUM, HARD), phân trang giữ nguyên tham số lọc.
- **Chi tiết bài viết (`/post?id=`)**: Hiển thị chi tiết bài viết, link đề bài gốc (chỉ cho phép http/https), tự động tăng lượt xem.
- **Render Markdown an toàn**: Nội dung Markdown được render ở trình duyệt bằng `marked.js`, làm sạch mã độc bằng `DOMPurify` và tô màu cú pháp mã nguồn bằng `highlight.js`.

### Xác thực & Phân quyền
- **Đăng ký (`/register`)**: Kiểm tra định dạng email, độ dài mật khẩu (>=8 ký tự), băm mật khẩu bằng BCrypt cost 10, cấp quyền `AUTHOR`.
- **Đăng nhập (`/login`)**: Xác thực BCrypt, từ chối tài khoản vô hiệu hóa, thông báo lỗi chung chung (không tiết lộ sự tồn tại của email), bảo vệ chống Session Fixation (hủy session cũ, tạo session mới).
- **Hỗ trợ returnUrl**: Tự động chuyển hướng lại trang người dùng đang xem trước đó sau khi đăng nhập thành công, bảo vệ chống Open Redirect.
- **Đăng xuất (`/logout`)**: Chấp nhận phương thức POST kèm CSRF token, hủy bỏ session.
- **AuthFilter (`/admin/*`)**: Chặn người dùng chưa đăng nhập, chỉ cho phép ADMIN truy cập `/admin/category` và `/admin/stat`, trả lỗi 403 tùy biến khi không đủ quyền.

### Bình luận tương tác
- **Bình luận (`/comment`)**: Yêu cầu đăng nhập, kiểm tra độ dài nội dung (tối đa 2000 ký tự), áp dụng mô hình Post/Redirect/Get chống gửi lặp.
- **Xuất dữ liệu an toàn**: Nội dung bình luận được xuất hoàn toàn qua `<c:out>`, không biên dịch HTML/Markdown.
- **Ẩn bình luận (`/comment/hide`)**: Chỉ `ADMIN` hoặc chính tác giả bài viết mới có quyền ẩn bình luận.

### Khu quản trị (`/admin/*`)
- **Quản lý bài viết (`/admin/posts`)**:
  - `ADMIN` xem toàn bộ bài viết trên hệ thống; `AUTHOR` chỉ xem bài viết của mình.
  - Bảng quản lý gồm tiêu đề, danh mục, độ khó, trạng thái công khai/ẩn, lượt xem, ngày đăng.
- **Tạo & Sửa bài viết (`/admin/posts/new`, `/admin/posts/edit?id=`)**:
  - Form nhập tiêu đề, danh mục, độ khó, độ phức tạp thời gian/không gian, link đề bài, nội dung Markdown.
  - Kiểm tra tính hợp lệ dữ liệu ở phía máy chủ, giữ lại nội dung đã nhập nếu xảy ra lỗi.
  - Kiểm tra quyền sở hữu ở máy chủ: `AUTHOR` chỉ có thể sửa bài của chính mình.
- **Ẩn/Hiện bài viết (`/admin/posts/toggle-hidden`)**: Bật/tắt cờ `isHidden` để ẩn bài viết khỏi trang công khai.
- **Xóa bài viết (`/admin/posts/delete`)**: Xóa bài viết và toàn bộ bình luận liên quan bằng giao dịch transaction. `ADMIN` có thể xóa bất kỳ bài nào, `AUTHOR` chỉ có thể xóa bài viết do chính mình đăng (kiểm tra phân quyền nghiêm ngặt ở server).
- **Quản lý danh mục (`/admin/category`)**: Dành riêng cho `ADMIN`. Thêm mới, đổi tên, cập nhật mô tả và xóa danh mục (chặn xóa nếu danh mục vẫn còn bài viết).
- **Thống kê (`/admin/stat`)**: Dành riêng cho `ADMIN`. Thống kê tổng số bài viết, bình luận, người dùng; số lượng bài theo từng danh mục; top 5 bài viết nhiều lượt xem nhất.

---

## 5. Quy chuẩn kiến trúc & Bảo mật

1. **Không scriptlet**: Cấu hình `scripting-invalid=true` trong `web.xml`. 100% giao diện sử dụng thẻ JSTL và Expression Language (EL).
2. **Chống SQL Injection**: 100% câu truy vấn qua DAO sử dụng `PreparedStatement` với tham số hóa `?`, tuyệt đối không nối chuỗi SQL.
3. **Chống XSS (Cross-Site Scripting)**:
   - Dữ liệu người dùng luôn được escape qua `<c:out>`.
   - Nội dung Markdown được xử lý nghiêm ngặt qua `DOMPurify.sanitize()` trước khi đưa vào DOM.
   - Các đường link ngoại vi (`problemUrl`) được kiểm tra giao thức (`http://` hoặc `https://`), ngăn chặn `javascript:`.
4. **Chống CSRF (Cross-Site Request Forgery)**: Mọi thao tác ghi dữ liệu bằng phương thức POST đều được kiểm tra token ngẫu nhiên tạo từ session (`_csrf`) thông qua `CsrfFilter` và `CsrfUtil`.
5. **Chống Session Fixation & Open Redirect**: Làm mới session khi đăng nhập; kiểm tra chặt chẽ `returnUrl` (chỉ chấp nhận URL nội bộ bắt đầu bằng `/` và không phải `//`).
6. **Xử lý ngoại lệ**: Ném `SQLException` lên servlet, chuyển tiếp tới trang lỗi tùy biến `403.jsp`, `404.jsp`, `500.jsp`, không để lộ stack trace cho người dùng.

---

## 6. Cấu trúc mã nguồn

```
src/main/java/dsablog/
  config/
    DBContext.java                  // Mở kết nối SQL Server (try-with-resources)
  controller/
    HomeServlet.java                // Trang chủ ("" và "/home")
    PostListServlet.java            // Danh sách bài viết (/posts)
    PostDetailServlet.java          // Chi tiết bài viết (/post)
    LoginServlet.java               // Đăng nhập (/login)
    LogoutServlet.java              // Đăng xuất (/logout)
    RegisterServlet.java            // Đăng ký (/register)
    CommentServlet.java             // Đăng và ẩn bình luận (/comment, /comment/hide)
    AdminPostListServlet.java       // Quản lý danh sách bài (/admin/posts)
    AdminPostCreateServlet.java     // Viết bài mới (/admin/posts/new)
    AdminPostEditServlet.java       // Sửa bài viết (/admin/posts/edit)
    AdminPostToggleServlet.java     // Ẩn/hiện bài viết (/admin/posts/toggle-hidden)
    AdminPostDeleteServlet.java     // Xóa bài viết (/admin/posts/delete)
    AdminCategoryServlet.java       // Quản lý danh mục (/admin/category)
    AdminStatServlet.java           // Thống kê hệ thống (/admin/stat)
  dao/
    PostDAO.java                    // Truy vấn bảng Post
    CategoryDAO.java                // Truy vấn bảng Category
    UserDAO.java                    // Truy vấn bảng Users
    CommentDAO.java                 // Truy vấn bảng Comment
  filter/
    EncodingFilter.java             // Đặt UTF-8 cho toàn bộ request/response
    CsrfFilter.java                 // Kiểm tra token CSRF cho mọi form POST
    AuthFilter.java                 // Xác thực và phân quyền /admin/*
  model/
    User.java                       // Thông tin người dùng trong session
    UserAuth.java                   // Dữ liệu phục vụ xác thực mật khẩu (nội bộ)
    Category.java                   // Danh mục chủ đề
    Post.java                       // Bài viết
    Comment.java                    // Bình luận
  util/
    CsrfUtil.java                   // Tiện ích tạo và kiểm tra CSRF token

src/main/webapp/
  WEB-INF/
    web.xml                         // Cấu hình filter, JSP rules, error pages
    views/
      home.jsp                      // Trang chủ
      posts.jsp                     // Danh sách bài viết & lọc & phân trang
      post-detail.jsp               // Chi tiết bài viết, Markdown & bình luận
      login.jsp                     // Form đăng nhập
      register.jsp                  // Form đăng ký
      admin/
        post-list.jsp               // Danh sách bài viết quản trị
        post-form.jsp               // Form tạo/sửa bài viết
        category-list.jsp           // Quản lý danh mục
        stat.jsp                    // Bảng thống kê hệ thống
      error/
        403.jsp                     // Trang lỗi 403 Forbidden
        404.jsp                     // Trang lỗi 404 Not Found
        500.jsp                     // Trang lỗi 500 Server Error
      layout/
        head.jspf                   // Thẻ <head>, Bootstrap CSS, site.css
        header.jspf                 // Thanh điều hướng chung & thông báo Flash
        footer.jspf                 // Chân trang & Bootstrap JS
        csrf.jspf                   // Thẻ hidden CSRF token cho form POST
  css/
    site.css                        // Style bổ sung (độ khó, thẻ bài, markdown)
database/
  setup.sql                         // Khởi tạo bảng và dữ liệu mẫu
```

---

## 7. Checklist kiểm thử thủ công (Manual Test)

| STT | Luồng kiểm thử | Thao tác thực hiện | Kết quả mong đợi |
|---|---|---|---|
| 1 | **Xem trang chủ** | Mở <http://localhost:8080/dsa-blog/> | Hiển thị 3 bài viết mẫu, badge danh mục, độ khó, thông tin tác giả và số lượt xem. |
| 2 | **Lọc & Tìm kiếm bài viết** | Vào menu "Bài viết", nhập từ khóa "Two Sum", chọn độ khó "Dễ" | Hiển thị đúng bài "Two Sum: giải bằng HashMap". Các nút phân trang giữ nguyên tham số lọc. |
| 3 | **Xem chi tiết bài viết** | Bấm vào tiêu đề bài viết từ trang chủ hoặc danh sách | Mở trang `/post?id=1`. Lượt xem tăng thêm 1. Markdown hiển thị có cấu trúc, code block Java được tô màu cú pháp (highlight). Bảng Markdown có viền đẹp mắt. |
| 4 | **Xử lý bài không tồn tại** | Truy cập `/post?id=99999` hoặc `/post?id=abc` | Trả về trang 404 tùy biến, không lộ thông tin lỗi máy chủ. |
| 5 | **Đăng ký tài khoản mới** | Vào trang "Đăng ký", điền form (mật khẩu >= 8 ký tự) | Thông báo thành công, chuyển hướng về trang `/login`. Dữ liệu mật khẩu lưu trong CSDL đã được băm BCrypt. |
| 6 | **Đăng nhập thất bại** | Nhập sai mật khẩu hoặc email không tồn tại | Báo lỗi "Email hoặc mật khẩu không đúng", không phân biệt lỗi do email hay mật khẩu. |
| 7 | **Đăng nhập thành công** | Đăng nhập tài khoản `admin@example.com` / `ChangeMe123!` | Thanh điều hướng hiển thị "Xin chào, Quản trị viên" kèm các menu "Quản lý bài viết", "Danh mục", "Thống kê". |
| 8 | **Chống Session Fixation** | Kiểm tra Session ID trước và sau khi đăng nhập | Session ID được làm mới sau khi đăng nhập thành công. |
| 9 | **Bình luận bài viết** | Đăng nhập và gửi bình luận dưới bài viết | Bình luận xuất hiện ngay lập tức sau khi gửi (Post/Redirect/Get). Tải lại trang (F5) không bị gửi lặp. |
| 10 | **Ẩn bình luận** | Đăng nhập tài khoản Admin hoặc tác giả bài viết, bấm "Ẩn" cạnh bình luận | Bình luận biến mất khỏi trang công khai (cột `isHidden` chuyển thành 1). Người dùng không có quyền không thấy nút này. |
| 11 | **Phân quyền tác giả (AUTHOR)** | Đăng nhập tài khoản tác giả tự đăng ký, truy cập `/admin/posts` | Chỉ nhìn thấy các bài viết của chính tác giả đó. Không thấy menu "Danh mục" và "Thống kê". |
| 12 | **Bảo vệ AuthFilter (403)** | Dùng tài khoản AUTHOR truy cập trực tiếp `/admin/category` hoặc `/admin/stat` | Trả về mã lỗi 403 Forbidden với trang `403.jsp` tùy biến. |
| 13 | **Tạo bài viết mới** | Vào "Quản lý bài viết" -> "Viết bài mới", nhập bài viết Markdown | Bài viết mới xuất hiện trong danh sách quản trị và trang chủ. |
| 14 | **Sửa bài viết & phân quyền** | Thử sửa bài viết của tác giả khác bằng cách đổi ID trên URL `/admin/posts/edit?id=...` | Bị từ chối bằng lỗi 403 Forbidden. Chỉ sửa được bài của chính mình hoặc khi là ADMIN. |
| 15 | **Ẩn/Hiện bài viết** | Bấm nút "Ẩn" bài viết trong bảng quản trị | Trạng thái chuyển thành "Đã ẩn". Mở trang chủ hoặc danh sách bài viết công khai sẽ không thấy bài này nữa. |
| 16 | **Xóa bài viết & phân quyền** | Bấm nút "Xóa" bài viết trong bảng quản trị (thử với ADMIN và AUTHOR) | Hộp thoại xác nhận hiển thị. Xác nhận xóa -> bài viết và mọi bình luận kèm theo được xóa sạch khỏi CSDL. AUTHOR thử xóa bài của người khác bị trả 403. |
| 17 | **Quản lý danh mục** | Tạo danh mục mới, sửa mô tả, xóa danh mục không có bài | Danh mục tạo mới thành công. Thử xóa danh mục đang có bài viết ("Array") -> Báo lỗi thân thiện, không cho xóa. |
| 18 | **Thống kê hệ thống** | Vào menu "Thống kê" bằng tài khoản ADMIN | Hiển thị đầy đủ tổng số bài viết, bình luận, người dùng, bảng thống kê phân bổ theo danh mục và top 5 bài viết nhiều lượt xem nhất. |
| 19 | **Bảo vệ CSRF** | Gửi yêu cầu POST không kèm `_csrf` hoặc token giả mạo | Yêu cầu bị `CsrfFilter` chặn lại với mã lỗi 403. |
| 20 | **Đăng xuất** | Bấm nút "Đăng xuất" trên thanh điều hướng | Session bị hủy, thanh điều hướng quay về trạng thái chưa đăng nhập. |
