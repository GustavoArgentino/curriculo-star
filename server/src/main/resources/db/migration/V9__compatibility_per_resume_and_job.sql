alter table public.analyses
	add constraint analyses_job_id_fkey foreign key (job_id) references public.jobs (id) on delete cascade;

create unique index analyses_compatibility_in_progress_idx on public.analyses (resume_id, job_id)
	where status in ('PENDING', 'PROCESSING') and type = 'COMPATIBILITY';

create index analyses_latest_compatibility_idx on public.analyses (resume_id, job_id, completed_at desc)
	where status = 'COMPLETED' and type = 'COMPATIBILITY';
