create table public.jobs (
	id uuid primary key default gen_random_uuid(),
	source text not null,
	external_id text not null,
	title text not null,
	company text,
	city text,
	min_salary numeric(12, 2),
	max_salary numeric(12, 2),
	summary text,
	url text not null,
	published_at timestamptz,
	updated_at timestamptz not null default now(),
	constraint jobs_source_external_id_unico unique (source, external_id)
);

create index jobs_published_at_idx on public.jobs (published_at desc);

alter table public.jobs enable row level security;
