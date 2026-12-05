drop index public.analyses_target_idx;

create unique index analyses_improvement_in_progress_idx on public.analyses (type, experience_id)
	where status in ('PENDING', 'PROCESSING') and experience_id is not null;
