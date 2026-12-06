package br.com.curriculostar.app.ui.resumes

import br.com.curriculostar.app.ui.course.CourseContent
import br.com.curriculostar.app.ui.education.EducationContent
import br.com.curriculostar.app.ui.experience.ExperienceContent
import br.com.curriculostar.app.ui.language.LanguageContent

data class SavedContent(
	val form: ResumeForm,
	val experiences: List<ExperienceContent>,
	val educations: List<EducationContent>,
	val languages: List<LanguageContent>,
	val courses: List<CourseContent>,
)
