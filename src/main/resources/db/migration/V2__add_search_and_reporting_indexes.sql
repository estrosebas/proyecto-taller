DROP PROCEDURE IF EXISTS add_index_if_missing;

DELIMITER //

CREATE PROCEDURE add_index_if_missing(
    IN target_table VARCHAR(64),
    IN target_index VARCHAR(64),
    IN ddl_statement TEXT
)
BEGIN
    IF NOT EXISTS (
        SELECT 1
        FROM information_schema.statistics
        WHERE table_schema = DATABASE()
          AND table_name = target_table
          AND index_name = target_index
    ) THEN
        SET @ddl = ddl_statement;
        PREPARE stmt FROM @ddl;
        EXECUTE stmt;
        DEALLOCATE PREPARE stmt;
    END IF;
END//

DELIMITER ;

CALL add_index_if_missing(
    'customers',
    'idx_customers_name',
    'CREATE INDEX idx_customers_name ON customers (last_name, first_name)'
);

CALL add_index_if_missing(
    'customers',
    'idx_customers_phone',
    'CREATE INDEX idx_customers_phone ON customers (phone)'
);

CALL add_index_if_missing(
    'customers',
    'idx_customers_email',
    'CREATE INDEX idx_customers_email ON customers (email)'
);

CALL add_index_if_missing(
    'vehicles',
    'idx_vehicles_customer',
    'CREATE INDEX idx_vehicles_customer ON vehicles (customer_id)'
);

CALL add_index_if_missing(
    'vehicles',
    'idx_vehicles_model',
    'CREATE INDEX idx_vehicles_model ON vehicles (model_id)'
);

CALL add_index_if_missing(
    'work_orders',
    'idx_work_orders_status_completed',
    'CREATE INDEX idx_work_orders_status_completed ON work_orders (status, completed_at)'
);

CALL add_index_if_missing(
    'work_orders',
    'idx_work_orders_reception_date',
    'CREATE INDEX idx_work_orders_reception_date ON work_orders (reception_date)'
);

CALL add_index_if_missing(
    'work_orders',
    'idx_work_orders_vehicle_reception',
    'CREATE INDEX idx_work_orders_vehicle_reception ON work_orders (vehicle_id, reception_date)'
);

CALL add_index_if_missing(
    'work_orders',
    'idx_work_orders_customer',
    'CREATE INDEX idx_work_orders_customer ON work_orders (customer_id)'
);

DROP PROCEDURE add_index_if_missing;
