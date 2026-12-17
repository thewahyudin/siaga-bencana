# Siaga Bencana

Sistem manajemen pelaporan bencana dan penugasan tim penyelamat berbasis microservices menggunakan Spring Boot dan PostgreSQL.

## Arsitektur

Proyek ini terdiri dari tiga service utama:

| Service | Port | Deskripsi |
| --- | --- | --- |
| `api-gateway` | `9100` | Pintu masuk utama API (`/api/reports/**`, `/api/teams/**`, `/api/assignments/**`) |
| `report-service` | `9101` | Mengelola laporan bencana, pembaruan status laporan, dan analisis tingkat keparahan (`report_db`). |
| `dispatch-service` | `9102` | Mengelola data tim penyelamat, penugasan (*assignment*), *auto-dispatch*, dan rating (`dispatch_db`). |

## Teknologi yang Digunakan

- **Java 21**
- **Spring Boot 3.5.6** (Spring Web, Spring JDBC, Validation)
- **PostgreSQL 16**
- **Springdoc OpenAPI / Swagger UI**
- **Docker & Docker Compose**
- **Maven**

## Cara Menjalankan

### 1. Menggunakan Docker Compose

Jalankan perintah berikut:

```bash
docker compose up --build
```

Perintah ini akan menjalankan PostgreSQL serta inisialisasi database (`report_db` dan `dispatch_db`), `report-service`, `dispatch-service`, dan `api-gateway`.

Untuk menghentikan seluruh service:

```bash
docker compose down
```

### 2. Menjalankan Service

1. Pastikan PostgreSQL berjalan di port `5432` dengan user/password default `postgres`/`postgres` (atau sesuaikan melalui environment variable `DB_HOST`, `DB_PORT`, `DB_USER`, `DB_PASSWORD`).
2. Buat dua database: `report_db` dan `dispatch_db` (lihat `postgres-init/init.sql`).
3. Jalankan masing-masing service menggunakan Maven dari direktori masing-masing:

```bash
# Terminal 1 - Report Service
cd report-service
mvn spring-boot:run

# Terminal 2 - Dispatch Service
cd dispatch-service
mvn spring-boot:run

# Terminal 3 - API Gateway
cd api-gateway
mvn spring-boot:run
```

## Dokumentasi & Pengujian API

- **Swagger UI (melalui API Gateway):**  
  `http://localhost:9100/swagger-ui.html`
- **Health Check Gateway:**  
  `GET http://localhost:9100/health_service`
- **Postman Collection:**  
  Impor file `siaga-bencana.postman_collection.json` ke Postman untuk mencoba seluruh endpoint yang tersedia.

## Ringkasan Endpoint Utama

Semua endpoint berikut dapat diakses melalui API Gateway (`http://localhost:9100`):

- **Laporan Bencana (`/api/reports`)**
  - `GET /api/reports/health_service` — Cek status `report-service`
  - `GET /api/reports/{id}` — Detail laporan
  - `POST /api/reports/{id}/status` — Perbarui status laporan
  - `GET /api/reports/analytics/severity` — Statistik laporan berdasarkan tingkat keparahan
  - `GET /api/reports/summary` — Ringkasan laporan
- **Tim Penyelamat (`/api/teams`)**
  - `GET /api/teams/health_service` — Cek status `dispatch-service`
  - `GET /api/teams/analytics` — analisis performa tim
  - `GET /api/teams/summary` — Ringkasan data tim
- **Penugasan (`/api/assignments`)**
  - `POST /api/assignments/auto-dispatch` — Penugasan otomatis tim terdekat ke lokasi bencana
  - `GET /api/assignments/{id}` — Detail penugasan
  - `POST /api/assignments/{id}/status` — Perbarui status penugasan
  - `POST /api/assignments/{id}/rating` — Beri rating pada penugasan

## Struktur Proyek

```text
siaga-bencana/
├── api-gateway/                         # Service API Gateway (port 9100)
├── report-service/                      # Service pelaporan bencana (port 9101)
├── dispatch-service/                    # Service tim & penugasan (port 9102)
├── postgres-init/                       # Script inisialisasi database PostgreSQL
├── docker-compose.yml                   # Konfigurasi Docker Compose
```
