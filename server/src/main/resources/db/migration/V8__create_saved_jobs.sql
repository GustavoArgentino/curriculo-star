create table public.saved_jobs (
	profile_id uuid not null,
	job_id uuid not null,
	saved_at timestamptz not null default now(),
	constraint saved_jobs_pk primary key (profile_id, job_id),
	constraint fk_saved_jobs_profile foreign key (profile_id) references public.profiles (id) on delete cascade,
	constraint fk_saved_jobs_job foreign key (job_id) references public.jobs (id) on delete cascade
);

create index saved_jobs_profile_saved_at_idx on public.saved_jobs (profile_id, saved_at desc);

alter table public.saved_jobs enable row level security;
