-- Prices are whole minor units (cents) and include VAT.
CREATE TABLE restaurant (
    id       uuid PRIMARY KEY,
    name     text NOT NULL,
    currency char(3) NOT NULL CHECK (currency ~ '^[A-Z]{3}$')
);

CREATE TABLE branch (
    id                     uuid PRIMARY KEY,
    restaurant_id          uuid NOT NULL REFERENCES restaurant,
    name                   text NOT NULL,
    address                text NOT NULL,
    phone                  text,
    latitude               double precision NOT NULL CHECK (latitude BETWEEN -90 AND 90),
    longitude              double precision NOT NULL CHECK (longitude BETWEEN -180 AND 180),
    time_zone              text NOT NULL,
    active                 boolean NOT NULL DEFAULT true,
    ordering_paused        boolean NOT NULL DEFAULT false,
    delivery_enabled       boolean NOT NULL DEFAULT false,
    delivery_fee_minor     bigint NOT NULL DEFAULT 0 CHECK (delivery_fee_minor >= 0),
    delivery_minimum_minor bigint NOT NULL DEFAULT 0 CHECK (delivery_minimum_minor >= 0),
    UNIQUE (restaurant_id, id)
);

CREATE TABLE menu_category (
    id            uuid PRIMARY KEY,
    restaurant_id uuid NOT NULL REFERENCES restaurant,
    name          text NOT NULL,
    sort_order    int NOT NULL DEFAULT 0,
    UNIQUE (restaurant_id, id)
);

CREATE TABLE menu_item (
    id            uuid PRIMARY KEY,
    restaurant_id uuid NOT NULL,
    category_id   uuid NOT NULL,
    name          text NOT NULL,
    description   text NOT NULL DEFAULT '',
    story         text,
    image_url     text,
    price_minor   bigint NOT NULL CHECK (price_minor >= 0),
    fasting       boolean NOT NULL DEFAULT false,
    spice_level   smallint NOT NULL DEFAULT 0 CHECK (spice_level BETWEEN 0 AND 3),
    -- NULL means nobody has confirmed the allergens yet; an empty array means none.
    allergens     text[],
    sort_order    int NOT NULL DEFAULT 0,
    active        boolean NOT NULL DEFAULT true,
    UNIQUE (restaurant_id, id),
    FOREIGN KEY (restaurant_id, category_id) REFERENCES menu_category (restaurant_id, id)
);
CREATE INDEX ON menu_item (restaurant_id, category_id);

CREATE TABLE option_group (
    id         uuid PRIMARY KEY,
    item_id    uuid NOT NULL REFERENCES menu_item ON DELETE CASCADE,
    name       text NOT NULL,
    min_select int NOT NULL DEFAULT 0 CHECK (min_select >= 0),
    max_select int NOT NULL DEFAULT 1 CHECK (max_select >= 1),
    sort_order int NOT NULL DEFAULT 0,
    CHECK (min_select <= max_select)
);
CREATE INDEX ON option_group (item_id);

CREATE TABLE menu_option (
    id                uuid PRIMARY KEY,
    group_id          uuid NOT NULL REFERENCES option_group ON DELETE CASCADE,
    name              text NOT NULL,
    price_delta_minor bigint NOT NULL DEFAULT 0 CHECK (price_delta_minor >= 0),
    available         boolean NOT NULL DEFAULT true,
    sort_order        int NOT NULL DEFAULT 0
);
CREATE INDEX ON menu_option (group_id);

-- No row means the branch sells the item at the shared price.
-- The composite keys stop one restaurant's branch from using another's item.
CREATE TABLE branch_menu_item (
    restaurant_id uuid NOT NULL,
    branch_id     uuid NOT NULL,
    item_id       uuid NOT NULL,
    price_minor   bigint CHECK (price_minor >= 0),
    available     boolean NOT NULL DEFAULT true,
    PRIMARY KEY (branch_id, item_id),
    FOREIGN KEY (restaurant_id, branch_id) REFERENCES branch (restaurant_id, id) ON DELETE CASCADE,
    FOREIGN KEY (restaurant_id, item_id) REFERENCES menu_item (restaurant_id, id) ON DELETE CASCADE
);
