package br.com.curriculostar.app.ui.resumes

data class ListError(val list: String, val index: Int, val field: String, val message: String)

fun <F> List<ListError>.byCard(list: String, field: (String) -> F?): Map<Int, Map<F, String>> =
	filter { it.list == list }
		.mapNotNull { error -> field(error.field)?.let { Triple(error.index, it, error.message) } }
		.groupBy({ it.first }, { it.second to it.third })
		.mapValues { (_, errors) -> errors.toMap() }
