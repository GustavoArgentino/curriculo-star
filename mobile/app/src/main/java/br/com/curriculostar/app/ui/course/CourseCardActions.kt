package br.com.curriculostar.app.ui.course

interface CourseCardActions {
	fun removeCourse(key: Int)
	fun changeCourse(key: Int, field: CourseField, value: String)
}
