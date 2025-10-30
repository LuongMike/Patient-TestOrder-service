# Patient-service (Dịch vụ Bệnh nhân)

Đây là project Spring Boot backend cho hệ thống Quản lý Phòng khám (Laboratory Management). Project này chịu trách nhiệm xử lý các nghiệp vụ liên quan đến thông tin bệnh nhân.

## Công nghệ sửâ dụng

* **Java 25** (Hoặc 17, 21 - hãy cập nhật theo phiên bản bạn đã chọn)
* **Spring Boot 3.5.7**
* **Maven** (Quản lý dự án và thư viện)
* **PostgreSQL** (Cơ sở dữ liệu)

## Các thư viện chính

* **Spring Web**: Dùng để xây dựng các RESTful API.
* **Spring Security**: Dùng để phân quyền và bảo mật hệ thống.
* **Spring Data JPA**: Dùng để tương tác với cơ sở dữ liệu.
* **PostgreSQL Driver**: Trình điều khiển kết nối đến CSDL PostgreSQL.
* **Lombok**: Giúp giảm thiểu code soạn sẵn (getter, setter...).
* **Validation**: Dùng để xác thực dữ liệu đầu vào.

## Hướng dẫn cài đặt và chạy dự án

1.  **Clone dự án:**
    ```bash
    git clone [URL_CỦA_PROJECT_GITLAB]
    cd Patient-service
    ```

2.  **Cấu hình Cơ sở dữ liệu:**
    * Mở file `src/main/resources/application.properties`.
    * Cập nhật các thông tin sau cho phù hợp với môi trường của bạn:
        ```properties
        spring.datasource.url=jdbc:postgresql://localhost:5432/ten_database_cua_ban
        spring.datasource.username=username_cua_ban
        spring.datasource.password=password_cua_ban
        
        # Cấu hình JPA
        spring.jpa.hibernate.ddl-auto=update
        spring.jpa.show-sql=true
        ```

3.  **Chạy ứng dụng:**
    * Bạn có thể chạy trực tiếp từ IDE (như IntelliJ, STS) bằng cách nhấn "Run" file `PatientServiceApplication.java`.
    * Hoặc chạy bằng Maven:
        ```bash
        mvn spring-boot:run
        ```

## API Endpoints (Ví dụ)

Khi hoàn thành, các API sẽ có dạng như:

* `GET /api/patients`: Lấy danh sách tất cả bệnh nhân.
* `GET /api/patients/{id}`: Lấy thông tin chi tiết một bệnh nhân.
* `POST /api/patients`: Tạo mới một bệnh nhân.

---
*Project thuộc HCM25_CPL_US_JAVA_03 - Group 04.*