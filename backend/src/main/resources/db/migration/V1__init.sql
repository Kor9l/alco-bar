create table app_user (
    id bigserial primary key,
    email varchar(255) not null unique,
    display_name varchar(255) not null,
    google_subject varchar(255) unique
);

create table brand (
    id bigserial primary key,
    name varchar(255) not null,
    description text,
    created_by bigint not null references app_user(id)
);

create table product (
    id bigserial primary key,
    brand_id bigint not null references brand(id),
    name varchar(255) not null,
    description text
);

create table product_comment (
    id bigserial primary key,
    product_id bigint not null references product(id),
    author_id bigint not null references app_user(id),
    parent_comment_id bigint references product_comment(id),
    text text not null
);

create table brand_comment (
    id bigserial primary key,
    brand_id bigint not null references brand(id),
    author_id bigint not null references app_user(id),
    text text not null
);

create table rating (
    id bigserial primary key,
    target_type varchar(32) not null,
    target_id bigint not null,
    value int not null,
    user_id bigint not null references app_user(id),
    unique(user_id, target_type, target_id)
);

create table favorite (
    id bigserial primary key,
    user_id bigint not null references app_user(id),
    target_type varchar(32) not null,
    target_id bigint not null,
    unique(user_id, target_type, target_id)
);

create table notification_subscription (
    id bigserial primary key,
    user_id bigint not null references app_user(id),
    target_type varchar(32) not null,
    target_id bigint not null,
    unique(user_id, target_type, target_id)
);

create table photo (
    id bigserial primary key,
    target_type varchar(32) not null,
    target_id bigint not null,
    url text not null,
    created_by bigint not null references app_user(id)
);

create table notification_event (
    id bigserial primary key,
    event_type varchar(255) not null,
    payload text not null
);
