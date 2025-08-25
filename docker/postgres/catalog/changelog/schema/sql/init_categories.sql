create schema categories;

create table "categories"."categories"(
    id uuid not null primary key,
    title text not null,
    description text not null,
    image_url text not null
);

CREATE INDEX categories_title_idx
ON "categories"."categories" USING HASH (title);