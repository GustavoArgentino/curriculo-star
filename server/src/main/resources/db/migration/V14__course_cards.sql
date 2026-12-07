create table public.courses (
	id uuid primary key default gen_random_uuid(),
	resume_id uuid not null,
	name text not null,
	institution text,
	year integer,
	hours integer,
	position integer not null,
	created_at timestamptz not null default now(),
	updated_at timestamptz not null default now(),
	constraint courses_year_valid check (year is null or year >= 1950),
	constraint courses_hours_positive check (hours is null or hours > 0),
	constraint fk_courses_resume foreign key (resume_id) references public.resumes (id) on delete cascade
);

create index courses_resume_id_idx on public.courses (resume_id);

alter table public.courses enable row level security;
