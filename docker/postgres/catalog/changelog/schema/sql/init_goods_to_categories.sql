create schema goods_to_categories;

create table goods_to_categories.goods_to_categories (
    category_id uuid not null,
    good_id uuid not null,

    primary key (category_id, good_id)
);
