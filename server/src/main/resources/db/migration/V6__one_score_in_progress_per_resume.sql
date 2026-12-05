create unique index analyses_score_in_progress_idx on public.analyses (type, resume_id)
	where status in ('PENDING', 'PROCESSING') and type = 'RESUME_SCORE';

create index analyses_latest_score_idx on public.analyses (resume_id, completed_at desc)
	where status = 'COMPLETED' and type = 'RESUME_SCORE';
