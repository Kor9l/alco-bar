alter table product
    add column alcohol_type varchar(32),
    add column composition text,
    add column alcohol_by_volume double precision,
    add column bitterness_ibu integer,
    add column sugar_g_per_l double precision,
    add column aging_months integer,
    add column serving_temperature varchar(64),
    add column country_of_origin varchar(255);
