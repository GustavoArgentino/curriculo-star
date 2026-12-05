create table public.experiences (
	id uuid primary key default gen_random_uuid(),
	resume_id uuid not null references public.resumes (id) on delete cascade,
	type text not null check (type in ('JOB', 'INTERNSHIP', 'ACADEMIC_PROJECT', 'VOLUNTEERING', 'COURSE')),
	organization text not null,
	role text,
	start_date date not null,
	end_date date,
	situation text,
	task text,
	action text,
	result text,
	created_at timestamptz not null default now(),
	updated_at timestamptz not null default now(),
	constraint experiences_period_valid check (end_date is null or end_date >= start_date)
);

create index experiences_resume_id_idx on public.experiences (resume_id);

alter table public.experiences enable row level security;
