-- ============================================
-- SEED DATA SCRIPT FOR PATIENT SERVICE (PostgreSQL)
-- Database: patient_service
-- ============================================

-- Bước 1: TRUNCATE tất cả bảng (CASCADE để xóa foreign key constraints)
TRUNCATE TABLE comments CASCADE;
TRUNCATE TABLE test_results CASCADE;
TRUNCATE TABLE test_orders CASCADE;
TRUNCATE TABLE patient_access_log CASCADE;
TRUNCATE TABLE patients CASCADE;
TRUNCATE TABLE flagging_set CASCADE;
TRUNCATE TABLE audit_log CASCADE;

-- Reset sequence
ALTER SEQUENCE patients_patient_id_seq RESTART WITH 1;
ALTER SEQUENCE test_orders_test_order_id_seq RESTART WITH 1;
ALTER SEQUENCE test_results_id_seq RESTART WITH 1;
ALTER SEQUENCE flagging_set_parameter_id_seq RESTART WITH 1;
ALTER SEQUENCE audit_log_id_seq RESTART WITH 1;

-- ============================================
-- Bước 2: INSERT FLAGGING SETS (Danh mục xét nghiệm)
-- ============================================

-- HUYẾT HỌC (Hematology)
INSERT INTO flagging_set (code, name, description, unit, testing_machine, range_low_male, range_high_male, range_low_female, range_high_female, is_active, data_type) VALUES
('RBC', 'Red Blood Cell', 'Hồng cầu', 'M/uL', 'Hematology Analyzer', 4.5, 5.5, 3.5, 4.3, true, 'NUMERIC'),
('WBC', 'White Blood Cell', 'Bạch cầu', 'K/uL', 'Hematology Analyzer', 4.0, 10.0, 4.0, 10.0, true, 'NUMERIC'),
('HGB', 'Hemoglobin', 'Huyết sắc tố', 'g/dL', 'Hematology Analyzer', 13.5, 17.5, 12.0, 15.5, true, 'NUMERIC'),
('HCT', 'Hematocrit', 'Hematocrit', '%', 'Hematology Analyzer', 40.0, 50.0, 36.0, 44.0, true, 'NUMERIC'),
('PLT', 'Platelet', 'Tiểu cầu', 'K/uL', 'Hematology Analyzer', 150.0, 450.0, 150.0, 450.0, true, 'NUMERIC'),
('MCV', 'Mean Corpuscular Volume', 'Thể tích trung bình hồng cầu', 'fL', 'Hematology Analyzer', 80.0, 100.0, 80.0, 100.0, true, 'NUMERIC'),
('MCH', 'Mean Corpuscular Hemoglobin', 'Lượng huyết sắc tố trung bình', 'pg', 'Hematology Analyzer', 27.0, 33.0, 27.0, 33.0, true, 'NUMERIC'),
('MCHC', 'Mean Corpuscular Hemoglobin Concentration', 'Nồng độ huyết sắc tố trung bình', 'g/dL', 'Hematology Analyzer', 32.0, 36.0, 32.0, 36.0, true, 'NUMERIC');

-- SINH HÓA (Biochemistry)
INSERT INTO flagging_set (code, name, description, unit, testing_machine, range_low_male, range_high_male, range_low_female, range_high_female, is_active, data_type) VALUES
('GLU', 'Glucose', 'Đường huyết', 'mg/dL', 'Chemistry Analyzer', 70.0, 100.0, 70.0, 100.0, true, 'NUMERIC'),
('CHOL', 'Cholesterol', 'Cholesterol toàn phần', 'mg/dL', 'Chemistry Analyzer', 0.0, 200.0, 0.0, 200.0, true, 'NUMERIC'),
('HDL', 'HDL Cholesterol', 'HDL Cholesterol', 'mg/dL', 'Chemistry Analyzer', 40.0, 60.0, 50.0, 60.0, true, 'NUMERIC'),
('LDL', 'LDL Cholesterol', 'LDL Cholesterol', 'mg/dL', 'Chemistry Analyzer', 0.0, 100.0, 0.0, 100.0, true, 'NUMERIC'),
('TG', 'Triglyceride', 'Triglyceride', 'mg/dL', 'Chemistry Analyzer', 0.0, 150.0, 0.0, 150.0, true, 'NUMERIC'),
('UREA', 'Urea', 'Ure máu', 'mg/dL', 'Chemistry Analyzer', 15.0, 45.0, 15.0, 45.0, true, 'NUMERIC'),
('CREA', 'Creatinine', 'Creatinine', 'mg/dL', 'Chemistry Analyzer', 0.7, 1.3, 0.6, 1.1, true, 'NUMERIC'),
('SGOT', 'AST (GOT)', 'Aspartate Aminotransferase', 'U/L', 'Chemistry Analyzer', 10.0, 40.0, 10.0, 40.0, true, 'NUMERIC'),
('SGPT', 'ALT (GPT)', 'Alanine Aminotransferase', 'U/L', 'Chemistry Analyzer', 10.0, 40.0, 10.0, 40.0, true, 'NUMERIC'),
('BIL_T', 'Total Bilirubin', 'Bilirubin toàn phần', 'mg/dL', 'Chemistry Analyzer', 0.3, 1.2, 0.3, 1.2, true, 'NUMERIC'),
('BIL_D', 'Direct Bilirubin', 'Bilirubin trực tiếp', 'mg/dL', 'Chemistry Analyzer', 0.0, 0.3, 0.0, 0.3, true, 'NUMERIC'),
('ALB', 'Albumin', 'Albumin', 'g/dL', 'Chemistry Analyzer', 3.5, 5.0, 3.5, 5.0, true, 'NUMERIC'),
('TP', 'Total Protein', 'Protein toàn phần', 'g/dL', 'Chemistry Analyzer', 6.0, 8.3, 6.0, 8.3, true, 'NUMERIC');

-- MIỄN DỊCH (Immunology)
INSERT INTO flagging_set (code, name, description, unit, testing_machine, range_low_male, range_high_male, range_low_female, range_high_female, is_active, data_type) VALUES
('HBsAg', 'HBsAg', 'Kháng nguyên bề mặt viêm gan B', 'S/CO', 'Immunoassay Analyzer', NULL, NULL, NULL, NULL, true, 'STRING'),
('Anti-HCV', 'Anti-HCV', 'Kháng thể viêm gan C', 'S/CO', 'Immunoassay Analyzer', NULL, NULL, NULL, NULL, true, 'STRING'),
('HIV', 'HIV Antibody', 'Kháng thể HIV', 'S/CO', 'Immunoassay Analyzer', NULL, NULL, NULL, NULL, true, 'STRING'),
('TSH', 'TSH', 'Hormone kích thích tuyến giáp', 'mIU/L', 'Immunoassay Analyzer', 0.4, 4.0, 0.4, 4.0, true, 'NUMERIC'),
('FT3', 'Free T3', 'Triiodothyronine tự do', 'pg/mL', 'Immunoassay Analyzer', 2.3, 4.2, 2.3, 4.2, true, 'NUMERIC'),
('FT4', 'Free T4', 'Thyroxine tự do', 'ng/dL', 'Immunoassay Analyzer', 0.8, 1.8, 0.8, 1.8, true, 'NUMERIC');

-- ============================================
-- Bước 3: INSERT PATIENTS (Bệnh nhân)
-- Lưu ý: address, phone_number, identify_number để NULL (mã hóa)
-- ============================================

INSERT INTO patients (full_name, email, date_of_birth, gender, created_at, archived) VALUES
-- Trẻ em
('Nguyễn Văn An', 'an.nguyen@example.com', '2018-05-15 00:00:00', 'MALE', NOW() - INTERVAL '30 days', false),
('Trần Thị Bình', 'binh.tran@example.com', '2020-08-22 00:00:00', 'FEMALE', NOW() - INTERVAL '25 days', false),

-- Thanh niên
('Lê Văn Cường', 'cuong.le@example.com', '1995-03-10 00:00:00', 'MALE', NOW() - INTERVAL '20 days', false),
('Phạm Thị Dung', 'dung.pham@example.com', '1998-11-05 00:00:00', 'FEMALE', NOW() - INTERVAL '18 days', false),
('Hoàng Văn Em', 'em.hoang@example.com', '1992-07-18 00:00:00', 'MALE', NOW() - INTERVAL '15 days', false),

-- Trung niên
('Vũ Thị Phương', 'phuong.vu@example.com', '1985-09-25 00:00:00', 'FEMALE', NOW() - INTERVAL '12 days', false),
('Đặng Văn Giang', 'giang.dang@example.com', '1980-12-30 00:00:00', 'MALE', NOW() - INTERVAL '10 days', false),
('Bùi Thị Hoa', 'hoa.bui@example.com', '1988-04-14 00:00:00', 'FEMALE', NOW() - INTERVAL '8 days', false),

-- Người già
('Ngô Văn Ích', 'ich.ngo@example.com', '1965-01-20 00:00:00', 'MALE', NOW() - INTERVAL '5 days', false),
('Đỗ Thị Khoa', 'khoa.do@example.com', '1970-06-08 00:00:00', 'FEMALE', NOW() - INTERVAL '3 days', false),

-- Case đặc biệt: Bệnh nhân có chỉ số bất thường (để test AI Review)
('Lý Văn Bất Thường', 'batthuong.ly@example.com', '1990-02-14 00:00:00', 'MALE', NOW() - INTERVAL '2 days', false);

-- ============================================
-- Bước 4: INSERT TEST ORDERS (Đơn xét nghiệm)
-- Lưu ý: creator_user_id và conductor_user_id phải là ID từ bảng users bên IAM
-- Giả sử: Doctor Strange (ID=3), Doctor House (ID=4), Tech A (ID=6), Tech B (ID=7)
-- ============================================

-- Test Order 1: PENDING - Chờ xử lý
INSERT INTO test_orders (patient_id, creator_user_id, status, sample_id, notes, is_active, created_at, updated_at)
SELECT 
    p.id,
    3, -- Doctor Strange
    'PENDING',
    'SAMPLE-2024-001',
    'Khám sức khỏe định kỳ',
    true,
    NOW() - INTERVAL '1 day',
    NOW() - INTERVAL '1 day'
FROM patients p WHERE p.full_name = 'Nguyễn Văn An'
LIMIT 1;

-- Test Order 2: COMPLETED - Đã hoàn thành (Kết quả bình thường)
INSERT INTO test_orders (patient_id, creator_user_id, conductor_user_id, status, sample_id, notes, is_active, created_at, updated_at)
SELECT 
    p.id,
    3, -- Doctor Strange
    6, -- Tech A
    'COMPLETED',
    'SAMPLE-2024-002',
    'Xét nghiệm máu tổng quát',
    true,
    NOW() - INTERVAL '2 days',
    NOW() - INTERVAL '1 day'
FROM patients p WHERE p.full_name = 'Trần Thị Bình'
LIMIT 1;

-- Test Order 3: COMPLETED - Đã hoàn thành (Có chỉ số bất thường - Case test AI Review)
INSERT INTO test_orders (patient_id, creator_user_id, conductor_user_id, status, sample_id, notes, is_active, created_at, updated_at)
SELECT 
    p.id,
    4, -- Doctor House
    7, -- Tech B
    'COMPLETED',
    'SAMPLE-2024-003',
    'Bệnh nhân có triệu chứng mệt mỏi, vàng da',
    true,
    NOW() - INTERVAL '1 day',
    NOW() - INTERVAL '6 hours'
FROM patients p WHERE p.full_name = 'Lý Văn Bất Thường'
LIMIT 1;

-- Test Order 4: REVIEWED - Đã xem xét
INSERT INTO test_orders (patient_id, creator_user_id, conductor_user_id, reviewer_user_id, status, sample_id, notes, is_active, created_at, updated_at)
SELECT 
    p.id,
    3, -- Doctor Strange
    6, -- Tech A
    3, -- Doctor Strange (reviewer)
    'REVIEWED',
    'SAMPLE-2024-004',
    'Khám sức khỏe định kỳ',
    true,
    NOW() - INTERVAL '3 days',
    NOW() - INTERVAL '2 days'
FROM patients p WHERE p.full_name = 'Lê Văn Cường'
LIMIT 1;

-- Test Order 5: AI_REVIEWED - Đã xem xét bởi AI
INSERT INTO test_orders (patient_id, creator_user_id, conductor_user_id, reviewer_user_id, status, sample_id, notes, is_active, created_at, updated_at)
SELECT 
    p.id,
    4, -- Doctor House
    7, -- Tech B
    4, -- Doctor House (reviewer)
    'AI_REVIEWED',
    'SAMPLE-2024-005',
    'Xét nghiệm chức năng gan',
    true,
    NOW() - INTERVAL '4 days',
    NOW() - INTERVAL '3 days'
FROM patients p WHERE p.full_name = 'Phạm Thị Dung'
LIMIT 1;

-- Test Order 6: CANCELLED - Đã hủy
INSERT INTO test_orders (patient_id, creator_user_id, status, sample_id, notes, is_active, created_at, updated_at)
SELECT 
    p.id,
    3, -- Doctor Strange
    'CANCELLED',
    'SAMPLE-2024-006',
    'Bệnh nhân không đến lấy mẫu',
    false,
    NOW() - INTERVAL '5 days',
    NOW() - INTERVAL '4 days'
FROM patients p WHERE p.full_name = 'Hoàng Văn Em'
LIMIT 1;

-- Test Order 7-10: Thêm một số đơn khác
INSERT INTO test_orders (patient_id, creator_user_id, conductor_user_id, status, sample_id, notes, is_active, created_at, updated_at)
SELECT 
    p.id,
    3,
    6,
    'COMPLETED',
    'SAMPLE-2024-00' || (ROW_NUMBER() OVER () + 6),
    'Khám sức khỏe định kỳ',
    true,
    NOW() - INTERVAL '7 days' + (ROW_NUMBER() OVER () || ' days')::interval,
    NOW() - INTERVAL '6 days' + (ROW_NUMBER() OVER () || ' days')::interval
FROM patients p 
WHERE p.full_name IN ('Vũ Thị Phương', 'Đặng Văn Giang', 'Bùi Thị Hoa', 'Ngô Văn Ích')
LIMIT 4;

-- ============================================
-- Bước 5: INSERT TEST RESULTS (Kết quả xét nghiệm)
-- ============================================

-- Test Results cho Test Order 2 (Bình thường - Trần Thị Bình)
INSERT INTO test_results (test_order_id, flagging_set_id, value_numeric, value_string, unit, min_ref_value, max_ref_value, ref_range_display, flag_code, is_abnormal, is_manually_updated, is_active, created_at, updated_at, batch, lot_number)
SELECT 
    to.test_order_id,
    fs.parameter_id,
    CASE fs.code
        WHEN 'RBC' THEN 4.0
        WHEN 'WBC' THEN 6.5
        WHEN 'HGB' THEN 13.5
        WHEN 'HCT' THEN 40.0
        WHEN 'PLT' THEN 250.0
        WHEN 'GLU' THEN 85.0
        WHEN 'CHOL' THEN 180.0
        WHEN 'SGOT' THEN 25.0
        WHEN 'SGPT' THEN 22.0
    END,
    NULL,
    fs.unit,
    fs.range_low_female,
    fs.range_high_female,
    fs.range_low_female || ' - ' || fs.range_high_female || ' ' || fs.unit,
    NULL, -- Không có flag (bình thường)
    false,
    false,
    true,
    NOW() - INTERVAL '1 day',
    NOW() - INTERVAL '1 day',
    'BATCH-2024-001',
    'LOT-2024-001'
FROM test_orders to
CROSS JOIN flagging_set fs
WHERE to.sample_id = 'SAMPLE-2024-002'
AND fs.code IN ('RBC', 'WBC', 'HGB', 'HCT', 'PLT', 'GLU', 'CHOL', 'SGOT', 'SGPT');

-- Test Results cho Test Order 3 (BẤT THƯỜNG - Lý Văn Bất Thường)
-- Case: Glucose cao (150 mg/dL), WBC cao (15.0 K/uL), SGPT cao (95.0 U/L)
INSERT INTO test_results (test_order_id, flagging_set_id, value_numeric, value_string, unit, min_ref_value, max_ref_value, ref_range_display, flag_code, is_abnormal, is_manually_updated, is_active, created_at, updated_at, batch, lot_number)
SELECT 
    to.test_order_id,
    fs.parameter_id,
    CASE fs.code
        WHEN 'RBC' THEN 4.2
        WHEN 'WBC' THEN 15.0  -- CAO (Bất thường)
        WHEN 'HGB' THEN 14.0
        WHEN 'HCT' THEN 42.0
        WHEN 'PLT' THEN 280.0
        WHEN 'GLU' THEN 150.0  -- CAO (Bất thường)
        WHEN 'CHOL' THEN 220.0
        WHEN 'SGOT' THEN 35.0
        WHEN 'SGPT' THEN 95.0  -- CAO (Bất thường)
        WHEN 'BIL_T' THEN 2.5  -- CAO (Bất thường)
    END,
    NULL,
    fs.unit,
    fs.range_low_male,
    fs.range_high_male,
    fs.range_low_male || ' - ' || fs.range_high_male || ' ' || fs.unit,
    CASE fs.code
        WHEN 'WBC' THEN 'H'  -- High
        WHEN 'GLU' THEN 'H'   -- High
        WHEN 'SGPT' THEN 'H'  -- High
        WHEN 'BIL_T' THEN 'H' -- High
        ELSE NULL
    END,
    CASE fs.code
        WHEN 'WBC' THEN true
        WHEN 'GLU' THEN true
        WHEN 'SGPT' THEN true
        WHEN 'BIL_T' THEN true
        ELSE false
    END,
    false,
    true,
    NOW() - INTERVAL '6 hours',
    NOW() - INTERVAL '6 hours',
    'BATCH-2024-002',
    'LOT-2024-002'
FROM test_orders to
CROSS JOIN flagging_set fs
WHERE to.sample_id = 'SAMPLE-2024-003'
AND fs.code IN ('RBC', 'WBC', 'HGB', 'HCT', 'PLT', 'GLU', 'CHOL', 'SGOT', 'SGPT', 'BIL_T');

-- Test Results cho Test Order 4 (REVIEWED - Lê Văn Cường)
INSERT INTO test_results (test_order_id, flagging_set_id, value_numeric, value_string, unit, min_ref_value, max_ref_value, ref_range_display, flag_code, is_abnormal, is_manually_updated, is_active, created_at, updated_at, batch, lot_number)
SELECT 
    to.test_order_id,
    fs.parameter_id,
    CASE fs.code
        WHEN 'RBC' THEN 5.0
        WHEN 'WBC' THEN 7.0
        WHEN 'HGB' THEN 15.5
        WHEN 'HCT' THEN 45.0
        WHEN 'PLT' THEN 300.0
    END,
    NULL,
    fs.unit,
    fs.range_low_male,
    fs.range_high_male,
    fs.range_low_male || ' - ' || fs.range_high_male || ' ' || fs.unit,
    NULL,
    false,
    false,
    true,
    NOW() - INTERVAL '2 days',
    NOW() - INTERVAL '2 days',
    'BATCH-2024-003',
    'LOT-2024-003'
FROM test_orders to
CROSS JOIN flagging_set fs
WHERE to.sample_id = 'SAMPLE-2024-004'
AND fs.code IN ('RBC', 'WBC', 'HGB', 'HCT', 'PLT');

-- Test Results cho Test Order 5 (AI_REVIEWED - Phạm Thị Dung)
INSERT INTO test_results (test_order_id, flagging_set_id, value_numeric, value_string, unit, min_ref_value, max_ref_value, ref_range_display, flag_code, is_abnormal, is_manually_updated, is_active, created_at, updated_at, batch, lot_number)
SELECT 
    to.test_order_id,
    fs.parameter_id,
    CASE fs.code
        WHEN 'SGOT' THEN 28.0
        WHEN 'SGPT' THEN 30.0
        WHEN 'BIL_T' THEN 1.0
        WHEN 'BIL_D' THEN 0.2
        WHEN 'ALB' THEN 4.2
        WHEN 'TP' THEN 7.0
    END,
    NULL,
    fs.unit,
    fs.range_low_female,
    fs.range_high_female,
    fs.range_low_female || ' - ' || fs.range_high_female || ' ' || fs.unit,
    NULL,
    false,
    false,
    true,
    NOW() - INTERVAL '3 days',
    NOW() - INTERVAL '3 days',
    'BATCH-2024-004',
    'LOT-2024-004'
FROM test_orders to
CROSS JOIN flagging_set fs
WHERE to.sample_id = 'SAMPLE-2024-005'
AND fs.code IN ('SGOT', 'SGPT', 'BIL_T', 'BIL_D', 'ALB', 'TP');

-- ============================================
-- LƯU Ý QUAN TRỌNG:
-- ============================================
-- 1. creator_user_id, conductor_user_id, reviewer_user_id phải là ID thật từ bảng users bên IAM
--    Sau khi chạy seed_iam.sql, kiểm tra ID của các user và cập nhật lại script này
--
-- 2. Test Order 3 (SAMPLE-2024-003) có các chỉ số bất thường:
--    - WBC: 15.0 (cao) -> Flag 'H'
--    - Glucose: 150.0 (cao) -> Flag 'H'
--    - SGPT: 95.0 (cao) -> Flag 'H'
--    - Bilirubin Total: 2.5 (cao) -> Flag 'H'
--    Để test tính năng Flagging và AI Review
--
-- 3. Các trường address, phone_number, identify_number trong bảng patients để NULL
--    vì đang dùng AttributeEncryptor
--
-- 4. Để test AI Review, cần có notes trong test_order chứa "--- AI AUTO REVIEW"
--    hoặc trigger AI Review qua API
-- ============================================

