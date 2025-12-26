-- phpMyAdmin SQL Dump
-- version 5.2.1
-- https://www.phpmyadmin.net/
--
-- Host: 127.0.0.1
-- Generation Time: Dec 26, 2025 at 03:30 PM
-- Server version: 10.4.32-MariaDB
-- PHP Version: 8.2.12

SET SQL_MODE = "NO_AUTO_VALUE_ON_ZERO";
START TRANSACTION;
SET time_zone = "+00:00";


/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!40101 SET NAMES utf8mb4 */;

--
-- Database: `db_ecommerce_desktop`
--

-- --------------------------------------------------------

--
-- Table structure for table `audit_logs`
--

CREATE TABLE `audit_logs` (
  `id` int(11) NOT NULL,
  `user_id` int(11) NOT NULL,
  `username` varchar(50) NOT NULL,
  `action` varchar(50) NOT NULL,
  `table_name` varchar(50) NOT NULL,
  `record_id` int(11) DEFAULT NULL,
  `old_values` text DEFAULT NULL,
  `new_values` text DEFAULT NULL,
  `description` text DEFAULT NULL,
  `ip_address` varchar(45) DEFAULT NULL,
  `created_at` timestamp NOT NULL DEFAULT current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `audit_logs`
--

INSERT INTO `audit_logs` (`id`, `user_id`, `username`, `action`, `table_name`, `record_id`, `old_values`, `new_values`, `description`, `ip_address`, `created_at`) VALUES
(1, 1, 'Admin', 'DELETE', 'products', 5, '{\"id\":5,\"category\":{\"id\":2,\"name\":\"Pakaian\",\"description\":\"Pakaian pria dan wanita\",\"active\":true},\"code\":\"PKN002\",\"name\":\"Celana Cargo\",\"price\":250000.0,\"stock\":25,\"status\":\"ACTIVE\"}', NULL, 'Hapus produk: Celana Cargo', NULL, '2025-12-26 12:26:27'),
(2, 1, 'Admin', 'INSERT', 'products', 11, NULL, '{\"id\":11,\"category\":{\"id\":2,\"name\":\"Pakaian\",\"description\":\"Pakaian pria dan wanita\",\"active\":true},\"code\":\"PKN001\",\"name\":\"Daster Wanita\",\"price\":240000.0,\"stock\":25,\"status\":\"ACTIVE\"}', 'Tambah produk: Daster Wanita', NULL, '2025-12-26 12:27:07'),
(3, 1, 'Admin', 'UPDATE', 'products', 6, '{\"id\":6,\"category\":{\"id\":3,\"name\":\"Makanan\",\"description\":\"Makanan dan minuman\",\"active\":true},\"code\":\"MKN001\",\"name\":\"Pizza Mozzarela\",\"price\":85000.0,\"stock\":100,\"status\":\"ACTIVE\"}', '{\"id\":6,\"category\":{\"id\":3,\"name\":\"Makanan\",\"description\":\"Makanan dan minuman\",\"active\":true},\"code\":\"MKN001\",\"name\":\"Cococranch Coklat\",\"price\":85000.0,\"stock\":100,\"status\":\"ACTIVE\"}', 'Update produk: Cococranch Coklat', NULL, '2025-12-26 12:27:35'),
(4, 1, 'Admin', 'UPDATE', 'products', 10, '{\"id\":10,\"category\":{\"id\":3,\"name\":\"Makanan\",\"description\":\"Makanan dan minuman\",\"active\":true},\"code\":\"MKN002\",\"name\":\"Sosis Hiu\",\"price\":35000.0,\"stock\":80,\"status\":\"ACTIVE\"}', '{\"id\":10,\"category\":{\"id\":3,\"name\":\"Makanan\",\"description\":\"Makanan dan minuman\",\"active\":true},\"code\":\"MKN002\",\"name\":\"Indomie Goreng\",\"price\":35000.0,\"stock\":80,\"status\":\"ACTIVE\"}', 'Update produk: Indomie Goreng', NULL, '2025-12-26 12:27:54'),
(5, 1, 'Admin', 'UPDATE', 'products', 8, '{\"id\":8,\"category\":{\"id\":4,\"name\":\"Buku\",\"description\":\"Buku dan alat tulis\",\"active\":true},\"code\":\"BKU001\",\"name\":\"Ciremai\",\"price\":95000.0,\"stock\":15,\"status\":\"ACTIVE\"}', '{\"id\":8,\"category\":{\"id\":4,\"name\":\"Buku\",\"description\":\"Buku dan alat tulis\",\"active\":true},\"code\":\"BKU001\",\"name\":\"Negeri Penyihir\",\"price\":95000.0,\"stock\":15,\"status\":\"ACTIVE\"}', 'Update produk: Negeri Penyihir', NULL, '2025-12-26 12:28:14'),
(6, 1, 'Admin', 'LOGIN', 'users', 1, NULL, NULL, 'User login ke sistem', NULL, '2025-12-26 13:02:53'),
(7, 2, 'Kasir1', 'LOGIN', 'users', 2, NULL, NULL, 'User login ke sistem', NULL, '2025-12-26 14:19:26'),
(8, 1, 'Admin', 'LOGIN', 'users', 1, NULL, NULL, 'User login ke sistem', NULL, '2025-12-26 14:26:44');

-- --------------------------------------------------------

--
-- Table structure for table `categories`
--

CREATE TABLE `categories` (
  `id` int(11) NOT NULL,
  `name` varchar(100) NOT NULL,
  `description` text DEFAULT NULL,
  `is_active` tinyint(1) DEFAULT 1,
  `created_at` timestamp NOT NULL DEFAULT current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `categories`
--

INSERT INTO `categories` (`id`, `name`, `description`, `is_active`, `created_at`) VALUES
(1, 'Elektronik', 'Produk elektronik dan gadget', 1, '2025-12-14 19:05:13'),
(2, 'Pakaian', 'Pakaian pria dan wanita', 1, '2025-12-14 19:05:13'),
(3, 'Makanan', 'Makanan dan minuman', 1, '2025-12-14 19:05:13'),
(4, 'Buku', 'Buku dan alat tulis', 1, '2025-12-14 19:05:13');

-- --------------------------------------------------------

--
-- Table structure for table `discounts`
--

CREATE TABLE `discounts` (
  `id` int(11) NOT NULL,
  `name` varchar(100) NOT NULL,
  `type` varchar(20) NOT NULL,
  `product_id` int(11) DEFAULT NULL,
  `category_id` int(11) DEFAULT NULL,
  `min_order_total` decimal(15,2) DEFAULT NULL,
  `percentage` decimal(5,2) NOT NULL,
  `start_date` date DEFAULT NULL,
  `end_date` date DEFAULT NULL,
  `is_active` tinyint(1) DEFAULT 1,
  `created_at` timestamp NOT NULL DEFAULT current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `discounts`
--

INSERT INTO `discounts` (`id`, `name`, `type`, `product_id`, `category_id`, `min_order_total`, `percentage`, `start_date`, `end_date`, `is_active`, `created_at`) VALUES
(1, 'Diskon Laptop 10%', 'PRODUCT', 1, NULL, NULL, 10.00, '2024-12-01', '2024-12-31', 1, '2025-12-14 19:05:13'),
(2, 'Diskon Elektronik 5%', 'CATEGORY', NULL, 1, NULL, 5.00, '2024-12-01', '2024-12-31', 1, '2025-12-14 19:05:13'),
(3, 'Diskon Belanja >500rb', 'ORDER', NULL, NULL, 500000.00, 7.50, '2024-12-01', '2025-01-31', 1, '2025-12-14 19:05:13'),
(4, 'Diskon Belanja >1jt', 'ORDER', NULL, NULL, 1000000.00, 12.00, '2024-12-01', '2025-01-31', 1, '2025-12-14 19:05:13');

-- --------------------------------------------------------

--
-- Table structure for table `orders`
--

CREATE TABLE `orders` (
  `id` int(11) NOT NULL,
  `user_id` int(11) NOT NULL,
  `order_date` datetime NOT NULL,
  `total_before_discount` decimal(15,2) NOT NULL,
  `total_discount` decimal(15,2) DEFAULT 0.00,
  `total_after_discount` decimal(15,2) NOT NULL,
  `payment_method` varchar(50) NOT NULL,
  `note` text DEFAULT NULL,
  `created_at` timestamp NOT NULL DEFAULT current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- --------------------------------------------------------

--
-- Table structure for table `order_items`
--

CREATE TABLE `order_items` (
  `id` int(11) NOT NULL,
  `order_id` int(11) NOT NULL,
  `product_id` int(11) NOT NULL,
  `quantity` int(11) NOT NULL,
  `unit_price` decimal(15,2) NOT NULL,
  `discount_percentage` decimal(5,2) DEFAULT 0.00,
  `line_total` decimal(15,2) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- --------------------------------------------------------

--
-- Table structure for table `products`
--

CREATE TABLE `products` (
  `id` int(11) NOT NULL,
  `category_id` int(11) NOT NULL,
  `code` varchar(50) NOT NULL,
  `name` varchar(200) NOT NULL,
  `price` decimal(15,2) NOT NULL,
  `stock` int(11) DEFAULT 0,
  `status` varchar(20) DEFAULT 'ACTIVE',
  `created_at` timestamp NOT NULL DEFAULT current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `products`
--

INSERT INTO `products` (`id`, `category_id`, `code`, `name`, `price`, `stock`, `status`, `created_at`) VALUES
(1, 1, 'ELK001', 'Laptop LOQ', 15000000.00, 3, 'ACTIVE', '2025-12-14 19:05:13'),
(2, 1, 'ELK002', 'Flashdisk 64gb', 500000.00, 20, 'ACTIVE', '2025-12-14 19:05:13'),
(6, 3, 'MKN001', 'Cococranch Coklat', 85000.00, 100, 'ACTIVE', '2025-12-14 19:05:13'),
(8, 4, 'BKU001', 'Negeri Penyihir', 95000.00, 15, 'ACTIVE', '2025-12-14 19:05:13'),
(9, 4, 'BKU002', 'Laskar Pelangi', 5000.00, 200, 'ACTIVE', '2025-12-14 19:05:13'),
(10, 3, 'MKN002', 'Indomie Goreng', 35000.00, 80, 'ACTIVE', '2025-12-14 19:11:54'),
(11, 2, 'PKN001', 'Daster Wanita', 240000.00, 25, 'ACTIVE', '2025-12-26 12:27:07');

-- --------------------------------------------------------

--
-- Table structure for table `users`
--

CREATE TABLE `users` (
  `id` int(11) NOT NULL,
  `username` varchar(50) NOT NULL,
  `password` varchar(100) NOT NULL,
  `full_name` varchar(100) NOT NULL,
  `role` varchar(20) NOT NULL,
  `is_active` tinyint(1) DEFAULT 1,
  `last_login` datetime DEFAULT NULL,
  `created_at` timestamp NOT NULL DEFAULT current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `users`
--

INSERT INTO `users` (`id`, `username`, `password`, `full_name`, `role`, `is_active`, `last_login`, `created_at`) VALUES
(1, 'Admin', 'admin123', 'Administrator', 'ADMIN', 1, '2025-12-26 21:26:43', '2025-12-14 19:05:13'),
(2, 'Kasir1', 'kasir1_123', 'Kasir Satu', 'CASHIER', 1, '2025-12-26 21:19:24', '2025-12-14 19:05:13'),
(3, 'kasir2', 'kasir2_123', 'Kasir Dua', 'CASHIER', 1, NULL, '2025-12-21 13:13:13');

--
-- Indexes for dumped tables
--

--
-- Indexes for table `audit_logs`
--
ALTER TABLE `audit_logs`
  ADD PRIMARY KEY (`id`),
  ADD KEY `user_id` (`user_id`),
  ADD KEY `action` (`action`),
  ADD KEY `table_name` (`table_name`),
  ADD KEY `created_at` (`created_at`),
  ADD KEY `idx_audit_user_date` (`user_id`,`created_at`),
  ADD KEY `idx_audit_table_action` (`table_name`,`action`);

--
-- Indexes for table `categories`
--
ALTER TABLE `categories`
  ADD PRIMARY KEY (`id`);

--
-- Indexes for table `discounts`
--
ALTER TABLE `discounts`
  ADD PRIMARY KEY (`id`),
  ADD KEY `product_id` (`product_id`),
  ADD KEY `category_id` (`category_id`);

--
-- Indexes for table `orders`
--
ALTER TABLE `orders`
  ADD PRIMARY KEY (`id`),
  ADD KEY `user_id` (`user_id`);

--
-- Indexes for table `order_items`
--
ALTER TABLE `order_items`
  ADD PRIMARY KEY (`id`),
  ADD KEY `order_id` (`order_id`),
  ADD KEY `product_id` (`product_id`);

--
-- Indexes for table `products`
--
ALTER TABLE `products`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `code` (`code`),
  ADD KEY `category_id` (`category_id`);

--
-- Indexes for table `users`
--
ALTER TABLE `users`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `username` (`username`);

--
-- AUTO_INCREMENT for dumped tables
--

--
-- AUTO_INCREMENT for table `audit_logs`
--
ALTER TABLE `audit_logs`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=9;

--
-- AUTO_INCREMENT for table `categories`
--
ALTER TABLE `categories`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=5;

--
-- AUTO_INCREMENT for table `discounts`
--
ALTER TABLE `discounts`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=5;

--
-- AUTO_INCREMENT for table `orders`
--
ALTER TABLE `orders`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=7;

--
-- AUTO_INCREMENT for table `order_items`
--
ALTER TABLE `order_items`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=7;

--
-- AUTO_INCREMENT for table `products`
--
ALTER TABLE `products`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=12;

--
-- AUTO_INCREMENT for table `users`
--
ALTER TABLE `users`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=7;

--
-- Constraints for dumped tables
--

--
-- Constraints for table `audit_logs`
--
ALTER TABLE `audit_logs`
  ADD CONSTRAINT `audit_logs_ibfk_1` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`);

--
-- Constraints for table `discounts`
--
ALTER TABLE `discounts`
  ADD CONSTRAINT `discounts_ibfk_1` FOREIGN KEY (`product_id`) REFERENCES `products` (`id`) ON DELETE CASCADE,
  ADD CONSTRAINT `discounts_ibfk_2` FOREIGN KEY (`category_id`) REFERENCES `categories` (`id`) ON DELETE CASCADE;

--
-- Constraints for table `orders`
--
ALTER TABLE `orders`
  ADD CONSTRAINT `orders_ibfk_1` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`);

--
-- Constraints for table `order_items`
--
ALTER TABLE `order_items`
  ADD CONSTRAINT `order_items_ibfk_1` FOREIGN KEY (`order_id`) REFERENCES `orders` (`id`) ON DELETE CASCADE,
  ADD CONSTRAINT `order_items_ibfk_2` FOREIGN KEY (`product_id`) REFERENCES `products` (`id`);

--
-- Constraints for table `products`
--
ALTER TABLE `products`
  ADD CONSTRAINT `products_ibfk_1` FOREIGN KEY (`category_id`) REFERENCES `categories` (`id`);
COMMIT;

/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
