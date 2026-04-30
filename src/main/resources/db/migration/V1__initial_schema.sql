CREATE TABLE `roles` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `created_at` DATETIME(6) NOT NULL,
    `updated_at` DATETIME(6),
    `deleted_at` DATETIME(6),
    `name` VARCHAR(60) NOT NULL,
    `description` VARCHAR(255),
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_roles_name` (`name`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE `branches` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `created_at` DATETIME(6) NOT NULL,
    `updated_at` DATETIME(6),
    `deleted_at` DATETIME(6),
    `name` VARCHAR(120) NOT NULL,
    `address` VARCHAR(255),
    `city` VARCHAR(80),
    `phone` VARCHAR(30),
    `email` VARCHAR(120),
    `active` BIT NOT NULL,
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE `company_configs` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `created_at` DATETIME(6) NOT NULL,
    `updated_at` DATETIME(6),
    `business_name` VARCHAR(150) NOT NULL,
    `trade_name` VARCHAR(150),
    `ruc` VARCHAR(20) NOT NULL,
    `address` VARCHAR(255),
    `phone` VARCHAR(30),
    `email` VARCHAR(120),
    `currency` VARCHAR(10) NOT NULL,
    `tax_rate` DECIMAL(5,2) NOT NULL,
    `logo_url` VARCHAR(255),
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_company_configs_ruc` (`ruc`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE `customers` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `created_at` DATETIME(6) NOT NULL,
    `updated_at` DATETIME(6),
    `deleted_at` DATETIME(6),
    `first_name` VARCHAR(80) NOT NULL,
    `last_name` VARCHAR(100) NOT NULL,
    `document_number` VARCHAR(20),
    `phone` VARCHAR(30),
    `email` VARCHAR(120),
    `address` VARCHAR(255),
    `birth_date` DATE,
    `active` BIT NOT NULL,
    `notes` TEXT,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_customers_document_number` (`document_number`),
    KEY `idx_customers_name` (`last_name`, `first_name`),
    KEY `idx_customers_phone` (`phone`),
    KEY `idx_customers_email` (`email`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE `suppliers` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `created_at` DATETIME(6) NOT NULL,
    `updated_at` DATETIME(6),
    `deleted_at` DATETIME(6),
    `business_name` VARCHAR(150) NOT NULL,
    `ruc` VARCHAR(20),
    `contact_name` VARCHAR(120),
    `phone` VARCHAR(30),
    `email` VARCHAR(120),
    `address` VARCHAR(255),
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_suppliers_ruc` (`ruc`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE `product_categories` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `created_at` DATETIME(6) NOT NULL,
    `updated_at` DATETIME(6),
    `deleted_at` DATETIME(6),
    `name` VARCHAR(100) NOT NULL,
    `description` VARCHAR(255),
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_product_categories_name` (`name`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE `service_categories` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `created_at` DATETIME(6) NOT NULL,
    `updated_at` DATETIME(6),
    `deleted_at` DATETIME(6),
    `name` VARCHAR(100) NOT NULL,
    `description` VARCHAR(255),
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_service_categories_name` (`name`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE `vehicle_brands` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `created_at` DATETIME(6) NOT NULL,
    `updated_at` DATETIME(6),
    `deleted_at` DATETIME(6),
    `name` VARCHAR(80) NOT NULL,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_vehicle_brands_name` (`name`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE `vehicle_models` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `created_at` DATETIME(6) NOT NULL,
    `updated_at` DATETIME(6),
    `deleted_at` DATETIME(6),
    `brand_id` BIGINT NOT NULL,
    `name` VARCHAR(100) NOT NULL,
    `year_from` INT,
    `year_to` INT,
    PRIMARY KEY (`id`),
    KEY `idx_vehicle_models_brand` (`brand_id`),
    CONSTRAINT `fk_vehicle_models_brand` FOREIGN KEY (`brand_id`) REFERENCES `vehicle_brands` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE `services` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `created_at` DATETIME(6) NOT NULL,
    `updated_at` DATETIME(6),
    `deleted_at` DATETIME(6),
    `category_id` BIGINT NOT NULL,
    `name` VARCHAR(150) NOT NULL,
    `description` TEXT,
    `base_price` DECIMAL(12,2) NOT NULL,
    `estimated_minutes` INT,
    `active` BIT NOT NULL,
    PRIMARY KEY (`id`),
    KEY `idx_services_category` (`category_id`),
    CONSTRAINT `fk_services_category` FOREIGN KEY (`category_id`) REFERENCES `service_categories` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE `products` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `created_at` DATETIME(6) NOT NULL,
    `updated_at` DATETIME(6),
    `deleted_at` DATETIME(6),
    `category_id` BIGINT NOT NULL,
    `supplier_id` BIGINT,
    `sku` VARCHAR(60) NOT NULL,
    `name` VARCHAR(150) NOT NULL,
    `description` TEXT,
    `unit_price` DECIMAL(12,2) NOT NULL,
    `cost_price` DECIMAL(12,2),
    `minimum_stock` INT,
    `active` BIT NOT NULL,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_products_sku` (`sku`),
    KEY `idx_products_category` (`category_id`),
    KEY `idx_products_supplier` (`supplier_id`),
    CONSTRAINT `fk_products_category` FOREIGN KEY (`category_id`) REFERENCES `product_categories` (`id`),
    CONSTRAINT `fk_products_supplier` FOREIGN KEY (`supplier_id`) REFERENCES `suppliers` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE `warehouses` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `created_at` DATETIME(6) NOT NULL,
    `updated_at` DATETIME(6),
    `deleted_at` DATETIME(6),
    `branch_id` BIGINT,
    `name` VARCHAR(120) NOT NULL,
    `description` VARCHAR(255),
    `active` BIT NOT NULL,
    PRIMARY KEY (`id`),
    KEY `idx_warehouses_branch` (`branch_id`),
    CONSTRAINT `fk_warehouses_branch` FOREIGN KEY (`branch_id`) REFERENCES `branches` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE `users` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `created_at` DATETIME(6) NOT NULL,
    `updated_at` DATETIME(6),
    `deleted_at` DATETIME(6),
    `role_id` BIGINT NOT NULL,
    `branch_id` BIGINT,
    `first_name` VARCHAR(80) NOT NULL,
    `last_name` VARCHAR(100) NOT NULL,
    `document_number` VARCHAR(20),
    `phone` VARCHAR(30),
    `email` VARCHAR(120) NOT NULL,
    `password` VARCHAR(255) NOT NULL,
    `status` VARCHAR(20) NOT NULL,
    `hire_date` DATE,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_users_document_number` (`document_number`),
    UNIQUE KEY `uk_users_email` (`email`),
    KEY `idx_users_role` (`role_id`),
    KEY `idx_users_branch` (`branch_id`),
    CONSTRAINT `fk_users_role` FOREIGN KEY (`role_id`) REFERENCES `roles` (`id`),
    CONSTRAINT `fk_users_branch` FOREIGN KEY (`branch_id`) REFERENCES `branches` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE `vehicles` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `created_at` DATETIME(6) NOT NULL,
    `updated_at` DATETIME(6),
    `deleted_at` DATETIME(6),
    `customer_id` BIGINT NOT NULL,
    `model_id` BIGINT NOT NULL,
    `plate` VARCHAR(15) NOT NULL,
    `vin` VARCHAR(30),
    `color` VARCHAR(40),
    `manufacture_year` INT,
    `mileage` INT,
    `fuel_type` VARCHAR(20),
    `engine_number` VARCHAR(50),
    `notes` TEXT,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_vehicles_plate` (`plate`),
    UNIQUE KEY `uk_vehicles_vin` (`vin`),
    KEY `idx_vehicles_customer` (`customer_id`),
    KEY `idx_vehicles_model` (`model_id`),
    CONSTRAINT `fk_vehicles_customer` FOREIGN KEY (`customer_id`) REFERENCES `customers` (`id`),
    CONSTRAINT `fk_vehicles_model` FOREIGN KEY (`model_id`) REFERENCES `vehicle_models` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE `appointments` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `created_at` DATETIME(6) NOT NULL,
    `updated_at` DATETIME(6),
    `deleted_at` DATETIME(6),
    `branch_id` BIGINT,
    `customer_id` BIGINT NOT NULL,
    `vehicle_id` BIGINT NOT NULL,
    `service_id` BIGINT,
    `assigned_user_id` BIGINT,
    `scheduled_date` DATE NOT NULL,
    `start_time` TIME(6) NOT NULL,
    `end_time` TIME(6),
    `status` VARCHAR(20) NOT NULL,
    `reason` VARCHAR(255),
    `notes` TEXT,
    PRIMARY KEY (`id`),
    KEY `idx_appointments_branch` (`branch_id`),
    KEY `idx_appointments_customer` (`customer_id`),
    KEY `idx_appointments_vehicle` (`vehicle_id`),
    KEY `idx_appointments_service` (`service_id`),
    KEY `idx_appointments_user` (`assigned_user_id`),
    CONSTRAINT `fk_appointments_branch` FOREIGN KEY (`branch_id`) REFERENCES `branches` (`id`),
    CONSTRAINT `fk_appointments_customer` FOREIGN KEY (`customer_id`) REFERENCES `customers` (`id`),
    CONSTRAINT `fk_appointments_vehicle` FOREIGN KEY (`vehicle_id`) REFERENCES `vehicles` (`id`),
    CONSTRAINT `fk_appointments_service` FOREIGN KEY (`service_id`) REFERENCES `services` (`id`),
    CONSTRAINT `fk_appointments_user` FOREIGN KEY (`assigned_user_id`) REFERENCES `users` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE `work_orders` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `created_at` DATETIME(6) NOT NULL,
    `updated_at` DATETIME(6),
    `deleted_at` DATETIME(6),
    `branch_id` BIGINT,
    `customer_id` BIGINT NOT NULL,
    `vehicle_id` BIGINT NOT NULL,
    `assigned_user_id` BIGINT,
    `order_number` VARCHAR(40) NOT NULL,
    `reception_date` DATETIME(6) NOT NULL,
    `promised_date` DATETIME(6),
    `completed_at` DATETIME(6),
    `status` VARCHAR(20) NOT NULL,
    `odometer` INT,
    `customer_complaint` TEXT,
    `diagnosis` TEXT,
    `estimated_cost` DECIMAL(12,2),
    `final_cost` DECIMAL(12,2),
    `notes` TEXT,
    `labor_total` DECIMAL(12,2) NOT NULL,
    `products_total` DECIMAL(12,2) NOT NULL,
    `discount_total` DECIMAL(12,2) NOT NULL,
    `tax_total` DECIMAL(12,2) NOT NULL,
    `grand_total` DECIMAL(12,2) NOT NULL,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_work_orders_order_number` (`order_number`),
    KEY `idx_work_orders_branch` (`branch_id`),
    KEY `idx_work_orders_assigned_user` (`assigned_user_id`),
    KEY `idx_work_orders_status_completed` (`status`, `completed_at`),
    KEY `idx_work_orders_reception_date` (`reception_date`),
    KEY `idx_work_orders_vehicle_reception` (`vehicle_id`, `reception_date`),
    KEY `idx_work_orders_customer` (`customer_id`),
    CONSTRAINT `fk_work_orders_branch` FOREIGN KEY (`branch_id`) REFERENCES `branches` (`id`),
    CONSTRAINT `fk_work_orders_customer` FOREIGN KEY (`customer_id`) REFERENCES `customers` (`id`),
    CONSTRAINT `fk_work_orders_vehicle` FOREIGN KEY (`vehicle_id`) REFERENCES `vehicles` (`id`),
    CONSTRAINT `fk_work_orders_assigned_user` FOREIGN KEY (`assigned_user_id`) REFERENCES `users` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE `work_order_services` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `created_at` DATETIME(6) NOT NULL,
    `updated_at` DATETIME(6),
    `work_order_id` BIGINT NOT NULL,
    `service_id` BIGINT NOT NULL,
    `technician_id` BIGINT,
    `quantity` DECIMAL(10,2) NOT NULL,
    `unit_price` DECIMAL(12,2) NOT NULL,
    `discount` DECIMAL(12,2) NOT NULL,
    `subtotal` DECIMAL(12,2) NOT NULL,
    `notes` TEXT,
    PRIMARY KEY (`id`),
    KEY `idx_work_order_services_order` (`work_order_id`),
    KEY `idx_work_order_services_service` (`service_id`),
    KEY `idx_work_order_services_technician` (`technician_id`),
    CONSTRAINT `fk_work_order_services_order` FOREIGN KEY (`work_order_id`) REFERENCES `work_orders` (`id`),
    CONSTRAINT `fk_work_order_services_service` FOREIGN KEY (`service_id`) REFERENCES `services` (`id`),
    CONSTRAINT `fk_work_order_services_technician` FOREIGN KEY (`technician_id`) REFERENCES `users` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE `work_order_products` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `created_at` DATETIME(6) NOT NULL,
    `updated_at` DATETIME(6),
    `work_order_id` BIGINT NOT NULL,
    `product_id` BIGINT NOT NULL,
    `warehouse_id` BIGINT,
    `quantity` DECIMAL(10,2) NOT NULL,
    `unit_price` DECIMAL(12,2) NOT NULL,
    `discount` DECIMAL(12,2) NOT NULL,
    `subtotal` DECIMAL(12,2) NOT NULL,
    PRIMARY KEY (`id`),
    KEY `idx_work_order_products_order` (`work_order_id`),
    KEY `idx_work_order_products_product` (`product_id`),
    KEY `idx_work_order_products_warehouse` (`warehouse_id`),
    CONSTRAINT `fk_work_order_products_order` FOREIGN KEY (`work_order_id`) REFERENCES `work_orders` (`id`),
    CONSTRAINT `fk_work_order_products_product` FOREIGN KEY (`product_id`) REFERENCES `products` (`id`),
    CONSTRAINT `fk_work_order_products_warehouse` FOREIGN KEY (`warehouse_id`) REFERENCES `warehouses` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE `invoices` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `created_at` DATETIME(6) NOT NULL,
    `updated_at` DATETIME(6),
    `deleted_at` DATETIME(6),
    `work_order_id` BIGINT,
    `customer_id` BIGINT NOT NULL,
    `invoice_number` VARCHAR(40) NOT NULL,
    `issue_date` DATETIME(6) NOT NULL,
    `due_date` DATE,
    `status` VARCHAR(20) NOT NULL,
    `subtotal` DECIMAL(12,2) NOT NULL,
    `discount_total` DECIMAL(12,2) NOT NULL,
    `tax_total` DECIMAL(12,2) NOT NULL,
    `total` DECIMAL(12,2) NOT NULL,
    `notes` TEXT,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_invoices_invoice_number` (`invoice_number`),
    KEY `idx_invoices_work_order` (`work_order_id`),
    KEY `idx_invoices_customer` (`customer_id`),
    CONSTRAINT `fk_invoices_work_order` FOREIGN KEY (`work_order_id`) REFERENCES `work_orders` (`id`),
    CONSTRAINT `fk_invoices_customer` FOREIGN KEY (`customer_id`) REFERENCES `customers` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE `invoice_items` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `created_at` DATETIME(6) NOT NULL,
    `updated_at` DATETIME(6),
    `invoice_id` BIGINT NOT NULL,
    `product_id` BIGINT,
    `service_id` BIGINT,
    `description` VARCHAR(255) NOT NULL,
    `quantity` DECIMAL(10,2) NOT NULL,
    `unit_price` DECIMAL(12,2) NOT NULL,
    `discount` DECIMAL(12,2) NOT NULL,
    `tax_amount` DECIMAL(12,2) NOT NULL,
    `subtotal` DECIMAL(12,2) NOT NULL,
    PRIMARY KEY (`id`),
    KEY `idx_invoice_items_invoice` (`invoice_id`),
    KEY `idx_invoice_items_product` (`product_id`),
    KEY `idx_invoice_items_service` (`service_id`),
    CONSTRAINT `fk_invoice_items_invoice` FOREIGN KEY (`invoice_id`) REFERENCES `invoices` (`id`),
    CONSTRAINT `fk_invoice_items_product` FOREIGN KEY (`product_id`) REFERENCES `products` (`id`),
    CONSTRAINT `fk_invoice_items_service` FOREIGN KEY (`service_id`) REFERENCES `services` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE `payments` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `created_at` DATETIME(6) NOT NULL,
    `updated_at` DATETIME(6),
    `invoice_id` BIGINT NOT NULL,
    `payment_date` DATETIME(6) NOT NULL,
    `method` VARCHAR(20) NOT NULL,
    `status` VARCHAR(20) NOT NULL,
    `amount` DECIMAL(12,2) NOT NULL,
    `reference_number` VARCHAR(80),
    `notes` TEXT,
    PRIMARY KEY (`id`),
    KEY `idx_payments_invoice` (`invoice_id`),
    CONSTRAINT `fk_payments_invoice` FOREIGN KEY (`invoice_id`) REFERENCES `invoices` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE `inventory_items` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `created_at` DATETIME(6) NOT NULL,
    `updated_at` DATETIME(6),
    `product_id` BIGINT NOT NULL,
    `warehouse_id` BIGINT NOT NULL,
    `quantity` DECIMAL(12,2) NOT NULL,
    `reserved_quantity` DECIMAL(12,2) NOT NULL,
    `location` VARCHAR(80),
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_inventory_product_warehouse` (`product_id`, `warehouse_id`),
    KEY `idx_inventory_items_warehouse` (`warehouse_id`),
    CONSTRAINT `fk_inventory_items_product` FOREIGN KEY (`product_id`) REFERENCES `products` (`id`),
    CONSTRAINT `fk_inventory_items_warehouse` FOREIGN KEY (`warehouse_id`) REFERENCES `warehouses` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
