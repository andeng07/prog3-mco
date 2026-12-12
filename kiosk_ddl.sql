CREATE TABLE Location
(
    id   CHAR(36)     NOT NULL,
    name VARCHAR(255) NOT NULL,

    CONSTRAINT pk_location
        PRIMARY KEY (id),

    CONSTRAINT uq_location_name
        UNIQUE (name)
);


CREATE TABLE Eatery
(
    id             CHAR(36)     NOT NULL,
    name           VARCHAR(255) NOT NULL,
    email          VARCHAR(254) NOT NULL,
    contact_number VARCHAR(20)  NOT NULL,
    status         ENUM('OPEN', 'CLOSED') NOT NULL DEFAULT 'OPEN',

    CONSTRAINT pk_eatery
        PRIMARY KEY (id),

    CONSTRAINT uq_eatery_email
        UNIQUE (email)
);


CREATE TABLE EateryLocation
(
    eatery_id   CHAR(36) NOT NULL,
    location_id CHAR(36) NOT NULL,

    CONSTRAINT pk_eatery_location
        PRIMARY KEY (eatery_id, location_id),

    CONSTRAINT fk_el_eatery
        FOREIGN KEY (eatery_id)
            REFERENCES Eatery (id)
            ON UPDATE CASCADE
            ON DELETE CASCADE,

    CONSTRAINT fk_el_location
        FOREIGN KEY (location_id)
            REFERENCES Location (id)
            ON UPDATE CASCADE
            ON DELETE CASCADE
);


CREATE TABLE Account
(
    id          CHAR(36)     NOT NULL,
    eatery_id   CHAR(36),
    first_name  VARCHAR(255) NOT NULL,
    middle_name VARCHAR(255),
    last_name   VARCHAR(255) NOT NULL,
    email       VARCHAR(254) NOT NULL,
    password    VARCHAR(64)  NOT NULL,
    permission  INT          NOT NULL,

    CONSTRAINT pk_account
        PRIMARY KEY (id),

    CONSTRAINT uq_account_email
        UNIQUE (email),

    CONSTRAINT fk_account_eatery
        FOREIGN KEY (eatery_id)
            REFERENCES Eatery (id)
            ON UPDATE CASCADE
            ON DELETE CASCADE
);


CREATE TABLE Category
(
    id        CHAR(36)     NOT NULL,
    eatery_id CHAR(36)     NOT NULL,
    name      VARCHAR(255) NOT NULL,

    CONSTRAINT pk_category
        PRIMARY KEY (id),

    CONSTRAINT uq_category_eatery_name
        UNIQUE (eatery_id, name),

    CONSTRAINT uq_category_eatery_id
        UNIQUE (eatery_id, id),

    CONSTRAINT fk_category_eatery
        FOREIGN KEY (eatery_id)
            REFERENCES Eatery (id)
            ON UPDATE CASCADE
            ON DELETE CASCADE
);


CREATE TABLE MenuItem
(
    id          CHAR(36)     NOT NULL,
    eatery_id   CHAR(36)     NOT NULL,
    category_id CHAR(36)     NOT NULL,
    name        VARCHAR(255) NOT NULL,
    price       BIGINT       NOT NULL,
    status      ENUM('AVAILABLE', 'UNAVAILABLE') NOT NULL DEFAULT 'AVAILABLE',
    is_deleted  BOOL         NOT NULL DEFAULT FALSE,

    CONSTRAINT pk_menu_item
        PRIMARY KEY (id),

    CONSTRAINT uq_menu_item_eatery_id
        UNIQUE (eatery_id, id),

    CONSTRAINT fk_mi_eatery
        FOREIGN KEY (eatery_id)
            REFERENCES Eatery (id)
            ON UPDATE CASCADE
            ON DELETE CASCADE,

    CONSTRAINT fk_mi_category
        FOREIGN KEY (eatery_id, category_id)
            REFERENCES Category (eatery_id, id)
            ON UPDATE CASCADE
            ON DELETE CASCADE,

    CONSTRAINT chk_mi_price
        CHECK (price >= 0)
);


CREATE TABLE `Order`
(
    id          CHAR(36) NOT NULL,
    seq         INT      NOT NULL AUTO_INCREMENT,
    eatery_id   CHAR(36) NOT NULL,
    location_id CHAR(36) NOT NULL,
    fulfillment ENUM('DELIVERY', 'PICKUP') NOT NULL,
    status      ENUM(
            'PENDING',
            'CONFIRMED',
            'PREPARING',
            'READY',
            'COMPLETED',
            'REJECTED',
            'CANCELLED'
        ) NOT NULL DEFAULT 'PENDING',
    created_at  DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT pk_order
        PRIMARY KEY (id),

    CONSTRAINT uq_order_seq
        UNIQUE (seq),

    CONSTRAINT uq_order_eatery_id
        UNIQUE (eatery_id, id),

    CONSTRAINT fk_order_eatery
        FOREIGN KEY (eatery_id)
            REFERENCES Eatery (id)
            ON UPDATE CASCADE
            ON DELETE CASCADE,

    CONSTRAINT fk_order_location
        FOREIGN KEY (eatery_id, location_id)
            REFERENCES EateryLocation (eatery_id, location_id)
            ON UPDATE CASCADE
            ON DELETE CASCADE
);


CREATE TABLE OrderLine
(
    order_id     CHAR(36) NOT NULL,
    eatery_id    CHAR(36) NOT NULL,
    menu_item_id CHAR(36) NOT NULL,
    quantity     INT      NOT NULL,
    unit_price   BIGINT   NOT NULL,

    CONSTRAINT pk_order_line
        PRIMARY KEY (order_id, menu_item_id),

    CONSTRAINT fk_ol_order
        FOREIGN KEY (eatery_id, order_id)
            REFERENCES `Order` (eatery_id, id)
            ON UPDATE CASCADE
            ON DELETE CASCADE,

    CONSTRAINT fk_ol_menu_item
        FOREIGN KEY (eatery_id, menu_item_id)
            REFERENCES MenuItem (eatery_id, id)
            ON UPDATE CASCADE
            ON DELETE CASCADE,

    CONSTRAINT chk_ol_quantity
        CHECK (quantity > 0),

    CONSTRAINT chk_ol_unit_price
        CHECK (unit_price >= 0)
);


CREATE TABLE OrderEvent
(
    id          BIGINT   NOT NULL AUTO_INCREMENT,
    order_id    CHAR(36) NOT NULL,
    stage       ENUM(
            'PENDING',
            'CONFIRMED',
            'PREPARING',
            'READY',
            'COMPLETED',
            'REJECTED',
            'CANCELLED'
        ) NOT NULL,
    occurred_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT pk_order_event
        PRIMARY KEY (id),

    CONSTRAINT fk_oe_order
        FOREIGN KEY (order_id)
            REFERENCES `Order` (id)
            ON UPDATE CASCADE
            ON DELETE CASCADE,

    INDEX       idx_oe_order_history (order_id, occurred_at)
);
