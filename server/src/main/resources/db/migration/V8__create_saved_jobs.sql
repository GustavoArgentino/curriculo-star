create table public.saved_jobs (
	profile_id uuid not null references public.profiles (id) on delete cascade,
	job_id uuid not null references public.jobs (id) on delete cascade,
	saved_at timestamptz not null default now(),
	constraint saved_jobs_pk primary key (profile_id, job_id)
);

create index saved_jobs_profile_saved_at_idx on public.saved_jobs (profile_id, saved_at desc);

alter table public.saved_jobs enable row level security;
