alter table site add column domain varchar(253) unique;

create table listing (
  design text primary key,
  setup int not null check (setup > 0),
  monthly int not null check (monthly >= 0),
  active boolean not null default true
);
insert into listing(design,setup,monthly) values ('CAFE',39,3),('WEDDING',19,0),('SHOP',59,5);

create table inquiry (
  id uuid primary key,
  contact text not null,
  message text not null,
  handled boolean not null default false,
  created timestamptz not null default now()
);

create table site_image (
  id uuid primary key,
  site_id uuid not null references site(id) on delete cascade,
  content_type text not null,
  body bytea not null,
  created timestamptz not null default now()
);
create index site_image_owner on site_image(site_id);

create table site_views (
  site_id uuid references site(id) on delete cascade,
  day date not null,
  views bigint not null default 0,
  primary key(site_id,day)
);
