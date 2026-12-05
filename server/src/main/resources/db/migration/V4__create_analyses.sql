create table public.analyses (
	id uuid primary key default gen_random_uuid(),
	profile_id uuid not null references public.profiles (id) on delete cascade,
	type text not null check (type in ('STAR_IMPROVEMENT', 'RESUME_SCORE', 'COMPATIBILITY')),
	status text not null check (status in ('PENDING', 'PROCESSING', 'COMPLETED', 'ERROR')),
	resume_id uuid references public.resumes (id) on delete cascade,
	experience_id uuid references public.experiences (id) on delete cascade,
	job_id uuid,
	result jsonb,
	error text,
	created_at timestamptz not null default now(),
	completed_at timestamptz
);

create index analyses_profile_id_idx on public.analyses (profile_id);
create index analyses_target_idx on public.analyses (type, resume_id, experience_id, job_id);

alter table public.analyses enable row level security;
