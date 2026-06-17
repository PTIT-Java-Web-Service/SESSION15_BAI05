# Báo Cáo Phân Tích: Xây Dựng Auth API Đăng Ký & Đăng Nhập JSON

---

## Phần 1 - Phân tích logic

Trong phát triển RESTful API với Spring Boot, các annotation `@RestController`, `@RequestBody` và lớp `ResponseEntity` đóng vai trò cốt lõi trong việc nhận diện, xử lý dữ liệu JSON và kiểm soát phản hồi HTTP.

### 1. Vai trò của `@RestController`
* **Khái niệm**: `@RestController` là sự kết hợp của hai annotation `@Controller` và `@ResponseBody`.
* **Vai trò & Chức năng**:
  * Đánh dấu một lớp là một bộ xử lý yêu cầu (Request Controller) trong mô hình MVC, biến nó thành một Spring Bean và quản lý vòng đời bởi Spring Container.
  * Tự động đính kèm `@ResponseBody` vào tất cả các phương thức xử lý request trong lớp. Nhờ vậy, dữ liệu trả về từ các phương thức (ví dụ: các đối tượng DTO, List, Map) sẽ được ghi trực tiếp vào HTTP Response Body thay vì chuyển hướng đến một trang HTML (view template).
  * Spring Boot sử dụng các thư viện chuyển đổi định dạng (mặc định là Jackson) để tự động tuần tự hóa (serialize) các đối tượng Java thành chuỗi JSON trả về cho các client (như Mobile App hoặc Web SPA).

### 2. Vai trò của `@RequestBody`
* **Khái niệm**: Được gắn trước một tham số trong phương thức của Controller để nhận dữ liệu từ request body.
* **Vai trò & Chức năng**:
  * Chỉ định cho Spring Boot lấy phần thân của HTTP Request (HTTP Request Body) dạng JSON từ client và chuyển đổi thành một đối tượng Java (DTO).
  * Quá trình chuyển đổi (deserialize) này được thực hiện tự động qua bộ chuyển đổi thông điệp `HttpMessageConverter` (mặc định sử dụng Jackson). Điều này giúp lập trình viên trực tiếp làm việc với các Object Java có đầy đủ kiểu dữ liệu mà không cần phải thực hiện phân tích cú pháp chuỗi JSON thủ công.

### 3. Vai trò của `ResponseEntity`
* **Khái niệm**: Là một lớp đại diện cho toàn bộ HTTP Response trả về cho client.
* **Vai trò & Chức năng**:
  * Cho phép lập trình viên kiểm soát và thiết lập một cách linh hoạt ba thành phần của phản hồi HTTP: **Mã trạng thái (HTTP Status Code)**, **HTTP Headers**, và **Phần thân phản hồi (Response Body)**.
  * **Tùy chỉnh Status Code**: Trong RESTful API, việc trả về đúng mã trạng thái HTTP là cực kỳ quan trọng để Client hiểu được kết quả xử lý. Bằng cách sử dụng `ResponseEntity`, chúng ta có thể dễ dàng trả về `201 Created` khi đăng ký tài khoản thành công, `409 Conflict` khi tên đăng nhập bị trùng lặp, `401 Unauthorized` khi thông tin đăng nhập bị sai, hay `200 OK` khi đăng nhập thành công.
  * **Đóng gói Response Body linh hoạt**: Giúp trả về các JSON Object tùy biến kèm theo mã lỗi hoặc thông điệp phản hồi tương ứng cho từng trạng thái HTTP khác nhau.
