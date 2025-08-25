create schema goods;

create table "goods"."goods" (
  id uuid not null primary key,
  title text not null,
  description text not null,
  image_urls text[] not null,
  rating numeric(3,2) not null default 0.00,
  created_at timestamp default now(),
  retailer_id uuid not null,
  options jsonb not null,
  is_active boolean default true
);

create index goods_retailer_id_idx on "goods"."goods"(retailer_id);