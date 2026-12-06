create table public.educations (
	id uuid primary key default gen_random_uuid(),
	resume_id uuid not null,
	institution text not null,
	course text not null,
	level text not null,
	start_date date,
	end_date date,
	position integer not null,
	created_at timestamptz not null default now(),
	updated_at timestamptz not null default now(),
	constraint educations_level_valid check (level in ('HIGH_SCHOOL', 'TECHNICAL', 'TECHNOLOGIST', 'BACHELOR', 'POSTGRADUATE')),
	constraint educations_period_valid check (start_date is null or end_date is null or end_date >= start_date),
	constraint fk_educations_resume foreign key (resume_id) references public.resumes (id) on delete cascade
);

create index educations_resume_id_idx on public.educations (resume_id);

alter table public.educations enable row level security;

alter table public.resumes drop column education;
