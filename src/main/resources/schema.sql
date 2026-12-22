#USE duck_store;

CREATE TABLE IF NOT EXISTS ducks (
    id INT AUTO_INCREMENT PRIMARY KEY,
    color VARCHAR(10) NOT NULL,
    size VARCHAR(10) NOT NULL,
    price DECIMAL(12,2) NOT NULL,
    quantity INT NOT NULL,
    deleted BOOLEAN NOT NULL DEFAULT FALSE,

    active_marker TINYINT GENERATED ALWAYS AS (
        CASE WHEN deleted = FALSE THEN 1 ELSE NULL END
    ) STORED,

    CONSTRAINT uq_active_duck
        UNIQUE (color, size, price, active_marker),

    CONSTRAINT chk_price CHECK (price > 0),
    CONSTRAINT chk_quantity CHECK (quantity >= 0),
    CONSTRAINT chk_deleted CHECK (deleted IN (0, 1))

) ENGINE=InnoDB;