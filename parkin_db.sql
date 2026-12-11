CREATE DATABASE IF NOT EXISTS parkin_db;
USE parkin_db;

CREATE TABLE IF NOT EXISTS parkir (
    id             INT PRIMARY KEY AUTO_INCREMENT,
    plat_nomor     VARCHAR(15) NOT NULL,
    jenis          VARCHAR(10) NOT NULL,
    waktu_masuk    DATETIME NOT NULL,
    waktu_keluar   DATETIME NULL,
    karcis_hilang  BOOLEAN DEFAULT FALSE,
    biaya          INT DEFAULT 0,
    status         VARCHAR(10) DEFAULT 'AKTIF'
);

INSERT INTO parkir (plat_nomor, jenis, waktu_masuk, waktu_keluar, karcis_hilang, biaya, status) VALUES
('DR1234AB', 'MOTOR', '2026-12-10 08:00:00', '2026-12-10 10:10:00', FALSE, 4000, 'SELESAI'),
('DR5678CD', 'MOBIL', '2026-12-10 08:15:00', '2026-12-10 11:40:00', TRUE, 39000, 'SELESAI');

INSERT INTO parkir (plat_nomor, jenis, waktu_masuk, status) VALUES
('DR9999EF', 'MOTOR', NOW(), 'AKTIF');
