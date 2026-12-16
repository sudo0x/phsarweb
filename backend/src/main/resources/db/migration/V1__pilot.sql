create table site (
 id uuid primary key,
 slug varchar(48) not null unique,
 design varchar(20) not null,
 contact varchar(120) not null,
 secret varchar(100),
 status varchar(20) not null,
 content jsonb not null,
 setup int not null,
 monthly int not null,
 renewal date,
 payment_ref varchar(120) unique,
 chat varchar(32),
 created timestamptz not null,
 version bigint not null
);
create table shop_order (
 id uuid primary key,
 site_id uuid not null references site(id),
 contact varchar(120) not null,
 lines jsonb not null,
 status varchar(20) not null,
 notified boolean not null,
 created timestamptz not null,
 version bigint not null
);
create index orders_by_site on shop_order(site_id,created desc);
create table site_event (
 id bigserial primary key,
 site_id uuid not null references site(id),
 actor text not null,
 status text not null,
 created timestamptz default now()
);
