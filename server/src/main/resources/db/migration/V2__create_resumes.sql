create table public.resumes (
	id uuid primary key default gen_random_uuid(),
	profile_id uuid not null references public.profiles (id) on delete cascade,
	title text not null,
	full_name text not null,
	city text,
	email text not null,
	phone text,
	linkedin text,
	objective text,
	education text,
	skills text[] not null default '{}',
	created_at timestamptz not null default now(),
	updated_at timestamptz not null default now()
);

create index resumes_profile_id_idx on public.resumes (profile_id);

alter table public.resumes enable row level security;
