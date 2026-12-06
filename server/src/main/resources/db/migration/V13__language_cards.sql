create table public.languages (
	id uuid primary key default gen_random_uuid(),
	resume_id uuid not null,
	name text not null,
	level text not null,
	position integer not null,
	created_at timestamptz not null default now(),
	updated_at timestamptz not null default now(),
	constraint languages_level_valid check (level in ('BASIC', 'INTERMEDIATE', 'ADVANCED', 'FLUENT', 'NATIVE')),
	constraint fk_languages_resume foreign key (resume_id) references public.resumes (id) on delete cascade
);

create index languages_resume_id_idx on public.languages (resume_id);

alter table public.languages enable row level security;
