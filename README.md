# Sajha News - Spring Boot Backend

Simple Spring Boot REST API converted from the original PHP backend, connected to the existing MySQL `news_portal` database.

## Feature Folders (`src/main/java/com/sajhanews/api/`)
- `auth/` — `AuthController`, `User`, `UserRepository`, `PasswordReset`, `PasswordResetRepository`
- `categories/` — `CategoryController`, `Category`, `CategoryRepository`
- `news/` — `NewsController`, `News`, `NewsRepository`
- `gallery/` — `GalleryController`, `GalleryItem`, `GalleryRepository`
- `advertisements/` — `AdvertisementController`, `Advertisement`, `AdvertisementRepository`
- `settings/` — `SettingsController`, `SiteSettings`, `SiteSettingsRepository`
- `helpers/` — `JwtHelper` (JWT + BCrypt), `FileStorageHelper` (image upload/delete)
- `config/` — `WebConfig` (CORS + `/uploads/**` static files), `GlobalExceptionHandler`

## How to Run
Run `start-backend.bat` (or `mvn spring-boot:run`), which starts the API on `http://localhost:8081`.
Make sure MySQL is running in XAMPP with the `news_portal` database.
