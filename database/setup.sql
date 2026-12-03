-- ============================================================
-- Setup database MySQL/MariaDB untuk FinSmart (XAMPP)
-- Jalankan melalui phpMyAdmin XAMPP, atau:
--   Get-Content database/setup.sql | mysql -u root
-- atau dari root proyek:
--   powershell -ExecutionPolicy Bypass -File scripts/setup-db.ps1
-- ============================================================

CREATE DATABASE IF NOT EXISTS finsmart
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

-- Database terpisah untuk pengujian round-trip, agar data asli tidak terhapus.
CREATE DATABASE IF NOT EXISTS finsmart_test
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

-- User khusus aplikasi. Jika sudah ada, password disamakan.
CREATE USER IF NOT EXISTS 'finsmart'@'localhost' IDENTIFIED BY 'finsmart123';
CREATE USER IF NOT EXISTS 'finsmart'@'127.0.0.1' IDENTIFIED BY 'finsmart123';
ALTER USER 'finsmart'@'localhost' IDENTIFIED BY 'finsmart123';
ALTER USER 'finsmart'@'127.0.0.1' IDENTIFIED BY 'finsmart123';

GRANT ALL PRIVILEGES ON finsmart.* TO 'finsmart'@'localhost';
GRANT ALL PRIVILEGES ON finsmart.* TO 'finsmart'@'127.0.0.1';
GRANT ALL PRIVILEGES ON finsmart_test.* TO 'finsmart'@'localhost';
GRANT ALL PRIVILEGES ON finsmart_test.* TO 'finsmart'@'127.0.0.1';
FLUSH PRIVILEGES;

USE finsmart;

-- Tabel dibuat otomatis oleh MySqlDataRepository saat aplikasi dijalankan.
