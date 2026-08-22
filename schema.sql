-- Database schema for Sajha News Portal
-- news-management-system-api/schema.sql

CREATE DATABASE IF NOT EXISTS `news_portal` DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE `news_portal`;

-- 1. Users Table
CREATE TABLE IF NOT EXISTS `users` (
  `id` INT AUTO_INCREMENT PRIMARY KEY,
  `username` VARCHAR(50) UNIQUE NOT NULL,
  `password` VARCHAR(255) NOT NULL,
  `name` VARCHAR(100) NOT NULL,
  `email` VARCHAR(100) DEFAULT NULL,
  `created_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 2. Categories Table
CREATE TABLE IF NOT EXISTS `categories` (
  `id` INT AUTO_INCREMENT PRIMARY KEY,
  `name_en` VARCHAR(100) NOT NULL,
  `name_ne` VARCHAR(100) NOT NULL,
  `slug` VARCHAR(100) UNIQUE NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 3. News Table
CREATE TABLE IF NOT EXISTS `news` (
  `id` INT AUTO_INCREMENT PRIMARY KEY,
  `category_id` INT NOT NULL,
  `title_en` VARCHAR(255) NOT NULL,
  `title_ne` VARCHAR(255) NOT NULL,
  `summary_en` TEXT DEFAULT NULL,
  `summary_ne` TEXT DEFAULT NULL,
  `content_en` LONGTEXT NOT NULL,
  `content_ne` LONGTEXT NOT NULL,
  `featured_image` VARCHAR(255) DEFAULT NULL,
  `is_featured` TINYINT(1) DEFAULT 0,
  `is_breaking` TINYINT(1) DEFAULT 0,
  `published` TINYINT(1) DEFAULT 1,
  `published_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  `created_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  `updated_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  FOREIGN KEY (`category_id`) REFERENCES `categories` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 4. Gallery Table
CREATE TABLE IF NOT EXISTS `gallery` (
  `id` INT AUTO_INCREMENT PRIMARY KEY,
  `title_en` VARCHAR(255) NOT NULL,
  `title_ne` VARCHAR(255) NOT NULL,
  `alt_text_en` VARCHAR(255) DEFAULT NULL,
  `alt_text_ne` VARCHAR(255) DEFAULT NULL,
  `image_url` VARCHAR(255) NOT NULL,
  `created_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS `gallery_photos` (
  `id` INT AUTO_INCREMENT PRIMARY KEY,
  `gallery_id` INT NOT NULL,
  `image_url` VARCHAR(255) NOT NULL,
  `created_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  FOREIGN KEY (`gallery_id`) REFERENCES `gallery` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 5. Advertisements Table
CREATE TABLE IF NOT EXISTS `advertisements` (
  `id` INT AUTO_INCREMENT PRIMARY KEY,
  `title` VARCHAR(255) NOT NULL,
  `image_url` VARCHAR(255) NOT NULL,
  `link_url` VARCHAR(255) DEFAULT NULL,
  `position` ENUM('header', 'sidebar', 'footer', 'article') NOT NULL,
  `status` TINYINT(1) DEFAULT 1,
  `created_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 6. Settings Table
CREATE TABLE IF NOT EXISTS `settings` (
  `id` INT PRIMARY KEY DEFAULT 1,
  `site_name_en` VARCHAR(255) NOT NULL,
  `site_name_ne` VARCHAR(255) NOT NULL,
  `logo` VARCHAR(255) DEFAULT NULL,
  `logo_size` INT DEFAULT 110,
  `favicon` VARCHAR(255) DEFAULT NULL,
  `about_us_en` TEXT DEFAULT NULL,
  `about_us_ne` TEXT DEFAULT NULL,
  `privacy_policy_en` TEXT DEFAULT NULL,
  `privacy_policy_ne` TEXT DEFAULT NULL,
  `contact_email` VARCHAR(100) DEFAULT NULL,
  `contact_phone` VARCHAR(50) DEFAULT NULL,
  `address_en` VARCHAR(255) DEFAULT NULL,
  `address_ne` VARCHAR(255) DEFAULT NULL,
  `facebook` VARCHAR(255) DEFAULT NULL,
  `youtube` VARCHAR(255) DEFAULT NULL,
  `copyright` VARCHAR(255) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Seed default Administrator (username: admin, password: password_hash of 'admin123')
INSERT INTO `users` (`id`, `username`, `password`, `name`, `email`) 
VALUES (1, 'admin', '$2y$10$7vjT4b4jJ0xH7.X9zFzORe1T8C1l0xR1b5z4PqF2g6vT4Lp.oN9K2', 'Super Administrator', 'admin@sajhanews.com')
ON DUPLICATE KEY UPDATE id=id;

-- Seed default Categories
INSERT INTO `categories` (`id`, `name_en`, `name_ne`, `slug`) VALUES
(1, 'Politics', 'राजनीति', 'politics'),
(2, 'Sports', 'खेलकुद', 'sports'),
(3, 'Entertainment', 'मनोरञ्जन', 'entertainment'),
(4, 'Technology', 'प्रविधि', 'technology'),
(5, 'Business', 'अर्थतन्त्र', 'business')
ON DUPLICATE KEY UPDATE id=id;

-- Seed default Settings
INSERT INTO `settings` (`id`, `site_name_en`, `site_name_ne`, `about_us_en`, `about_us_ne`, `contact_email`, `contact_phone`, `address_en`, `address_ne`, `copyright`) 
VALUES (1, 'Sajha News', 'साझा समाचार', 'Sajha News is a premier bilingual news portal delivering timely and unbiased updates across politics, business, sports, and entertainment in both English and Nepali.', 'साझा समाचार एक अग्रणी द्विभाषी समाचार पोर्टल हो जसले अंग्रेजी र नेपाली दुवै भाषामा राजनीति, अर्थतन्त्र, खेलकुद र मनोरञ्जनका निष्पक्ष र ताजा समाचारहरू प्रदान गर्दछ।', 'info@sajhanews.com', '+977-1-4444444', 'New Baneshwor, Kathmandu, Nepal', 'नयाँ बानेश्वर, काठमाडौं, नेपाल', '© 2026 Sajha News. All Rights Reserved.')
ON DUPLICATE KEY UPDATE id=id;

-- Seed default News Articles
INSERT INTO `news` (`id`, `category_id`, `title_en`, `title_ne`, `summary_en`, `summary_ne`, `content_en`, `content_ne`, `featured_image`, `is_featured`, `is_breaking`, `published`) VALUES
(1, 1, 'Government Announces New Infrastructure Expansion Project', 'सरकारले नयाँ पूर्वाधार विस्तार परियोजनाको घोषणा गर्‍यो', 'The federal cabinet has approved a major highway and rail expansion plan to improve connectivity across major provinces.', 'सङ्घीय मन्त्रिपरिषद्ले प्रमुख प्रदेशहरूबीचको सम्पर्क सुधार गर्न ठूलो राजमार्ग र रेल विस्तार योजनालाई स्वीकृत गरेको छ।', '<p>The federal cabinet has approved a major highway and rail expansion plan to improve connectivity across major provinces. This project is expected to begin construction early next year and will bring multiple employment opportunities to local communities.</p>', '<p>सङ्घीय मन्त्रिपरिषद्ले प्रमुख प्रदेशहरूबीचको सम्पर्क सुधार गर्न ठूलो राजमार्ग र रेल विस्तार योजनालाई स्वीकृत गरेको छ। यो आयोजनाको निर्माण आगामी वर्षको सुरुमा सुरु हुने अपेक्षा गरिएको छ र यसले स्थानीय समुदायमा रोजगारीका अवसरहरू ल्याउनेछ।</p>', '', 1, 0, 1),
(2, 2, 'National Cricket Team Triumphs in International Series Finale', 'नेपाली राष्ट्रिय क्रिकेट टोलीले अन्तर्राष्ट्रिय श्रृंखलाको फाइनलमा जित हासिल गर्‍यो', 'A historic victory at the home ground as the national team clinches the trophy in a thrilling final match.', 'राष्ट्रिय टोलीले रोमाञ्चक फाइनल खेलमा उपाधि जितेपछि घरेलु मैदानमा ऐतिहासिक जित दर्ता भएको छ।', '<p>A historic victory at the home ground as the national team clinches the trophy in a thrilling final match. The team put up a commendable performance, beating the opponents by a comfortable margin in the final overs.</p>', '<p>राष्ट्रिय टोलीले रोमाञ्चक फाइनल खेलमा उपाधि जितेपछि घरेलु मैदानमा ऐतिहासिक जित दर्ता भएको छ। टोलीले प्रशंसनीय प्रदर्शन गर्दै अन्तिम ओभरमा प्रतिद्वन्द्वीलाई सहज अन्तरले पराजित गर्यो।</p>', '', 1, 1, 1),
(3, 5, 'Stock Market Reaches Record High Amid Economic Policy Reforms', 'आर्थिक नीति सुधारका बीच सेयर बजारले कीर्तिमानी उचाइ हासिल गर्‍यो', 'Investors show strong optimism as index points rise following the latest budget guidelines and policy easing.', 'पछिल्लो बजेट मार्गदर्शन र खुकुलो नीतिको घोषणापछि सूचकांक बिन्दुहरू बढेसँगै लगानीकर्ताहरूले बलियो उत्साह देखाएका छन्।', '<p>Investors show strong optimism as index points rise following the latest budget guidelines and policy easing. Market analysts predict that the bullish trend will continue in the coming quarters.</p>', '<p>पछिल्लो बजेट मार्गदर्शन र खुकुलो नीतिको घोषणापछि सूचकांक बिन्दुहरू बढेसँगै लगानीकर्ताहरूले बलियो उत्साह देखाएका छन्। बजार विश्लेषकहरूले आगामी त्रैमासिकमा पनि बढ्दो प्रवृत्ति जारी रहने प्रक्षेपण गरेका छन्।</p>', '', 0, 0, 1),
(4, 4, 'Local Startup Launches AI-Powered Bilingual Translation App', 'नेपाली स्टार्टअपले एआई-संचालित द्विभाषी अनुवाद एप सार्वजनिक गर्‍यो', 'A new mobile application aims to bridge the language gap by providing accurate real-time English-to-Nepali speech translation.', 'एक नयाँ मोबाइल अनुप्रयोगले वास्तविक समयमा अंग्रेजीबाट नेपालीमा सटीक बोली अनुवाद प्रदान गरेर भाषाको खाडललाई कम गर्ने लक्ष्य राखेको छ।', '<p>A new mobile application aims to bridge the language gap by providing accurate real-time English-to-Nepali speech translation. Users can speak in either language and receive instant translation outputs.</p>', '<p>एक नयाँ मोबाइल अनुप्रयोगले वास्तविक समयमा अंग्रेजीबाट नेपालीमा सटीक बोली अनुवाद प्रदान गरेर भाषाको खाडललाई कम गर्ने लक्ष्य राखेको छ। प्रयोगकर्ताहरूले दुवै भाषामा बोल्न सक्छन् र तत्काल अनुवाद परिणाम प्राप्त गर्न सक्छन्।</p>', '', 0, 0, 1)
ON DUPLICATE KEY UPDATE id=id;

-- Seed default Gallery Images
INSERT INTO `gallery` (`id`, `title_en`, `title_ne`, `alt_text_en`, `alt_text_ne`, `image_url`) VALUES
(1, 'Inauguration Ceremony', 'उद्घाटन समारोह', 'Dignitaries cutting ribbon at the launch event', 'उद्घाटन समारोहमा रिबन काट्दै विशिष्ट व्यक्तिहरू', 'https://images.unsplash.com/photo-1540575467063-178a50c2df87?auto=format&fit=crop&w=800&q=80'),
(2, 'Youth Cricket Training', 'युवा क्रिकेट प्रशिक्षण', 'Kids playing cricket in the local ground', 'स्थानीय मैदानमा क्रिकेट खेल्दै बच्चाहरू', 'https://images.unsplash.com/photo-1531415074968-036ba1b575da?auto=format&fit=crop&w=800&q=80')
ON DUPLICATE KEY UPDATE id=id;

