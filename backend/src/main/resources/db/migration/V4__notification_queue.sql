create table notification_queue (
  id uuid primary key,
  site_id uuid not null references site(id) on delete cascade,
  order_id uuid unique references shop_order(id) on delete cascade,
  available_at timestamptz not null default now(),
  attempts int not null default 0
);
create index notification_due on notification_queue(available_at, id);
