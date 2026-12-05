create table public.profiles (
	id uuid primary key,
	name text not null,
	email text not null,
	created_at timestamptz not null default now(),
	constraint fk_profiles_user foreign key (id) references auth.users (id) on delete cascade
);

alter table public.profiles enable row level security;
