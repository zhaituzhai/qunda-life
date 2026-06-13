-- 产品表
CREATE TABLE IF NOT EXISTS product (
    id          BIGINT       PRIMARY KEY,
    name        VARCHAR(200) NOT NULL,
    spec        VARCHAR(200),
    unit        VARCHAR(20)  NOT NULL DEFAULT '个',
    sale_price  DECIMAL(12,2) NOT NULL DEFAULT 0,
    type        VARCHAR(20)  NOT NULL DEFAULT 'PRODUCT',
    deleted     INTEGER      NOT NULL DEFAULT 0,
    create_time DATETIME     NOT NULL DEFAULT (datetime('now','localtime')),
    update_time DATETIME     NOT NULL DEFAULT (datetime('now','localtime'))
);

-- 客商表（客户+供应商）
CREATE TABLE IF NOT EXISTS partner (
    id          BIGINT       PRIMARY KEY,
    name        VARCHAR(200) NOT NULL,
    type        VARCHAR(20)  NOT NULL,
    contact     VARCHAR(100),
    phone       VARCHAR(50),
    deleted     INTEGER      NOT NULL DEFAULT 0,
    create_time DATETIME     NOT NULL DEFAULT (datetime('now','localtime')),
    update_time DATETIME     NOT NULL DEFAULT (datetime('now','localtime'))
);

-- 销售单主表
CREATE TABLE IF NOT EXISTS sale_order (
    id              BIGINT        PRIMARY KEY,
    order_no        VARCHAR(50)   NOT NULL,
    partner_id      BIGINT        NOT NULL,
    total_amount    DECIMAL(12,2) NOT NULL DEFAULT 0,
    paid_amount     DECIMAL(12,2) NOT NULL DEFAULT 0,
    status          VARCHAR(20)   NOT NULL DEFAULT 'UNPAID',
    remark          VARCHAR(500),
    deleted         INTEGER       NOT NULL DEFAULT 0,
    create_time     DATETIME      NOT NULL DEFAULT (datetime('now','localtime')),
    update_time     DATETIME      NOT NULL DEFAULT (datetime('now','localtime'))
);

-- 销售单明细
CREATE TABLE IF NOT EXISTS sale_order_item (
    id          BIGINT        PRIMARY KEY,
    order_id    BIGINT        NOT NULL,
    product_id  BIGINT        NOT NULL,
    quantity    DECIMAL(12,2) NOT NULL DEFAULT 0,
    unit_price  DECIMAL(12,2) NOT NULL DEFAULT 0,
    amount      DECIMAL(12,2) NOT NULL DEFAULT 0,
    deleted     INTEGER       NOT NULL DEFAULT 0,
    create_time DATETIME      NOT NULL DEFAULT (datetime('now','localtime')),
    update_time DATETIME      NOT NULL DEFAULT (datetime('now','localtime'))
);

-- 采购单主表
CREATE TABLE IF NOT EXISTS purchase_order (
    id              BIGINT        PRIMARY KEY,
    order_no        VARCHAR(50)   NOT NULL,
    partner_id      BIGINT        NOT NULL,
    total_amount    DECIMAL(12,2) NOT NULL DEFAULT 0,
    paid_amount     DECIMAL(12,2) NOT NULL DEFAULT 0,
    status          VARCHAR(20)   NOT NULL DEFAULT 'UNPAID',
    remark          VARCHAR(500),
    deleted         INTEGER       NOT NULL DEFAULT 0,
    create_time     DATETIME      NOT NULL DEFAULT (datetime('now','localtime')),
    update_time     DATETIME      NOT NULL DEFAULT (datetime('now','localtime'))
);

-- 采购单明细
CREATE TABLE IF NOT EXISTS purchase_order_item (
    id          BIGINT        PRIMARY KEY,
    order_id    BIGINT        NOT NULL,
    product_id  BIGINT        NOT NULL,
    quantity    DECIMAL(12,2) NOT NULL DEFAULT 0,
    unit_price  DECIMAL(12,2) NOT NULL DEFAULT 0,
    amount      DECIMAL(12,2) NOT NULL DEFAULT 0,
    deleted     INTEGER       NOT NULL DEFAULT 0,
    create_time DATETIME      NOT NULL DEFAULT (datetime('now','localtime')),
    update_time DATETIME      NOT NULL DEFAULT (datetime('now','localtime'))
);

-- 收付款记录
CREATE TABLE IF NOT EXISTS payment_record (
    id          BIGINT        PRIMARY KEY,
    type        VARCHAR(20)   NOT NULL,
    order_type  VARCHAR(20)   NOT NULL,
    order_id    BIGINT,
    partner_id  BIGINT        NOT NULL,
    amount      DECIMAL(12,2) NOT NULL DEFAULT 0,
    remark      VARCHAR(500),
    deleted     INTEGER       NOT NULL DEFAULT 0,
    create_time DATETIME      NOT NULL DEFAULT (datetime('now','localtime')),
    update_time DATETIME      NOT NULL DEFAULT (datetime('now','localtime'))
);

-- 日常支出
CREATE TABLE IF NOT EXISTS daily_expense (
    id          BIGINT        PRIMARY KEY,
    category    VARCHAR(100)  NOT NULL,
    amount      DECIMAL(12,2) NOT NULL DEFAULT 0,
    remark      VARCHAR(500),
    deleted     INTEGER       NOT NULL DEFAULT 0,
    create_time DATETIME      NOT NULL DEFAULT (datetime('now','localtime')),
    update_time DATETIME      NOT NULL DEFAULT (datetime('now','localtime'))
);

-- 库存表
CREATE TABLE IF NOT EXISTS inventory (
    id          BIGINT        PRIMARY KEY,
    product_id  BIGINT        NOT NULL,
    quantity    DECIMAL(12,2) NOT NULL DEFAULT 0,
    deleted     INTEGER       NOT NULL DEFAULT 0,
    create_time DATETIME      NOT NULL DEFAULT (datetime('now','localtime')),
    update_time DATETIME      NOT NULL DEFAULT (datetime('now','localtime'))
);
