package br.com.curriculostar.app.ui.resumes

val SKILL_SUGGESTIONS = listOf(
	"Atendimento ao cliente",
	"Trabalho em equipe",
	"Comunicação",
	"Organização",
	"Pontualidade",
	"Proatividade",
	"Resolução de problemas",
	"Gestão do tempo",
	"Informática básica",
	"Pacote Office",
	"Excel",
	"Vendas",
	"Operação de caixa",
	"Redes sociais",
	"Inglês básico",
)

fun skillSuggestionsFor(skills: List<String>): List<String> =
	SKILL_SUGGESTIONS.filterNot { suggestion -> skills.any { it.equals(suggestion, ignoreCase = true) } }
