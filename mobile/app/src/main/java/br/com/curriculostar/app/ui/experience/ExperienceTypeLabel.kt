package br.com.curriculostar.app.ui.experience

import androidx.annotation.StringRes
import br.com.curriculostar.app.R
import br.com.curriculostar.app.data.experience.dto.ExperienceType

@get:StringRes
val ExperienceType.labelRes: Int
	get() = when (this) {
		ExperienceType.JOB -> R.string.experience_type_job
		ExperienceType.INTERNSHIP -> R.string.experience_type_internship
		ExperienceType.ACADEMIC_PROJECT -> R.string.experience_type_academic_project
		ExperienceType.VOLUNTEERING -> R.string.experience_type_volunteering
		ExperienceType.COURSE -> R.string.experience_type_course
	}
