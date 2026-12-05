delete from public.experiences where type = 'COURSE';

alter table public.experiences drop constraint experiences_type_check;

alter table public.experiences
	add constraint experiences_type_valid check (type in ('JOB', 'INTERNSHIP', 'ACADEMIC_PROJECT', 'VOLUNTEERING'));

alter table public.experiences add column position integer;

update public.experiences e
set position = ordered.position
from (
	select id,
		row_number() over (
			partition by resume_id
			order by case when end_date is null then 0 else 1 end, start_date desc, created_at desc
		) - 1 as position
	from public.experiences
) ordered
where e.id = ordered.id;

alter table public.experiences alter column position set not null;

alter table public.experiences add column description text;

update public.experiences
set description = nullif(concat_ws(E'\n\n', situation, task, action, result), '');

alter table public.experiences
	drop column situation,
	drop column task,
	drop column action,
	drop column result;
