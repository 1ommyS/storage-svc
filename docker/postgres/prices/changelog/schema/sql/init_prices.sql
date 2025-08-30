create schema "prices";

create table "prices"."prices"(
   good_foreign_id uuid not null,
   retailer_id uuid not null,
   warehouse_foreign_id uuid not null,
   base_price numeric(10,2) not null,
   discount numeric(10,2) not null check (discount < base_price),
   created_at timestamp default now(),
   updated_at timestamp default now(),
   currency varchar(3) not null,
   partition_key text not null,
   constraint pk_prices primary key (partition_key, retailer_id, warehouse_foreign_id, good_foreign_id)
) partition by list(partition_key);

create index idx_prices_good_partition_key on "prices"."prices"(partition_key, good_foreign_id);