create table customer_account (
 id uuid primary key default gen_random_uuid(),
 login varchar(48) unique not null check (login <> 'staff'),
 password_hash varchar(100) not null
);

create table business (
 id uuid primary key default gen_random_uuid(),
 founder_id uuid unique not null references customer_account(id)
);

create table business_site (
 site_id uuid primary key references site(id),
 business_id uuid not null references business(id)
);
create index business_sites on business_site(business_id);

create table owner_membership (
 account_id uuid not null references customer_account(id),
 business_id uuid not null references business(id),
 created timestamptz not null default now(),
 primary key(account_id, business_id)
);

-- Use the same registration path for pre-V5 purchases and writes by a rolled-back API.
create function register_customer(s site) returns void language plpgsql as $$
declare
 customer uuid;
 company uuid;
begin
 if s.design = 'WEDDING' or s.secret is null then return; end if;
 insert into customer_account(login,password_hash) values(s.slug,s.secret) returning id into customer;
 insert into business(founder_id) values(customer) returning id into company;
 insert into business_site values(s.id,company);
 insert into owner_membership(account_id,business_id) values(customer,company);
end;
$$;

select register_customer(s) from site s;

create function register_purchase() returns trigger language plpgsql as $$
begin
 perform register_customer(new);
 return new;
end;
$$;
create trigger purchase_registration after insert on site
 for each row execute function register_purchase();

create view owner_site as
 select a.login, s.id as site_id, s.slug
 from customer_account a
 join owner_membership m on m.account_id=a.id
 join business_site bs on bs.business_id=m.business_id
 join site s on s.id=bs.site_id
 where s.design <> 'WEDDING';
