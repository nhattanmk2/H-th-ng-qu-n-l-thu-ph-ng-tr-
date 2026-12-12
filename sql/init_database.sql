-- ============================================================================
-- HỆ THỐNG QUẢN LÝ THUÊ PHÒNG TRỌ
-- Database Script cho MySQL Server 8.0
-- ============================================================================

CREATE DATABASE IF NOT EXISTS boarding_house_db
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE boarding_house_db;

DROP TABLE IF EXISTS rental_room;
DROP TABLE IF EXISTS payment_method;

-- Bảng phụ: Hình thức thanh toán (3 hình thức cố định theo đề bài)
CREATE TABLE payment_method (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(50) NOT NULL UNIQUE
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_unicode_ci;

-- Bảng chính: Thông tin thuê phòng trọ
CREATE TABLE rental_room (
    id INT AUTO_INCREMENT PRIMARY KEY,
    tenant_name VARCHAR(50) NOT NULL,
    phone_number VARCHAR(10) NOT NULL,
    start_date DATE NOT NULL,
    payment_method_id INT NOT NULL,
    note VARCHAR(200) DEFAULT NULL,
    CONSTRAINT fk_rental_room_payment_method
        FOREIGN KEY (payment_method_id) REFERENCES payment_method (id)
        ON UPDATE CASCADE
        ON DELETE RESTRICT,
    CONSTRAINT chk_tenant_name_length
        CHECK (CHAR_LENGTH(TRIM(tenant_name)) BETWEEN 5 AND 50),
    CONSTRAINT chk_phone_number_format
        CHECK (phone_number REGEXP '^[0-9]{10}$'),
    CONSTRAINT chk_note_length
        CHECK (note IS NULL OR CHAR_LENGTH(note) <= 200)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_unicode_ci;

-- Dữ liệu bắt buộc cho bảng phụ hình thức thanh toán
INSERT INTO payment_method (id, name) VALUES
    (1, 'Theo tháng'),
    (2, 'Theo quý'),
    (3, 'Theo năm');

-- Dữ liệu mẫu phòng trọ để kiểm thử hiển thị, tìm kiếm, xóa
INSERT INTO rental_room (tenant_name, phone_number, start_date, payment_method_id, note) VALUES
    ('Nguyễn Văn A', '0123456789', '2020-10-10', 1, 'Phòng có điều hòa'),
    ('Nguyễn Văn B', '0912345678', '2020-10-10', 2, NULL),
    ('Nguyễn Văn C', '0987654321', '2020-10-10', 3, 'Phòng có điều hòa'),
    ('Nguyễn Văn D', '0901234567', '2020-10-10', 1, 'Phòng có điều hòa');
