package br.com.curriculostar.ai.service;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;

import org.junit.jupiter.api.Test;

import br.com.curriculostar.ai.dto.Criteria;
import br.com.curriculostar.ai.dto.Scores;
import br.com.curriculostar.resume.dto.ResumeData;

class ScoreCalculationTest {

	private static ResumeData complete() {
		return new ResumeData("Estágio em TI", "Ana Souza", "Campinas", "ana@email.com", "19 99999-0000",
				"linkedin.com/in/ana", "Busco estágio em desenvolvimento.",
				List.of("Kotlin", "SQL", "Git"), false);
	}

	private static ResumeData empty() {
		return new ResumeData("Estágio", "Ana Souza", null, "ana@email.com", null, null, null, List.of(), false);
	}

	private static final Criteria MAX_CRITERIA = new Criteria(25, 25, 25, 25);
	private static final Criteria ZEROED_CRITERIA = new Criteria(0, 0, 0, 0);

	@Test
	void completeResumeWithOneExperienceHasFullCompleteness() {
		assertThat(ScoreCalculation.calculate(MAX_CRITERIA, complete(), 1, 1)).isEqualTo(new Scores(100, 100, 100));
	}

	@Test
	void resumeWithNothingOptionalAndNoExperiencesHasZeroCompleteness() {
		assertThat(ScoreCalculation.calculate(ZEROED_CRITERIA, empty(), 0, 0)).isEqualTo(new Scores(0, 0, 0));
	}

	@Test
	void eachCompletenessItemIsWorthTwenty() {
		ResumeData base = empty();
		assertThat(ScoreCalculation.calculate(ZEROED_CRITERIA, base, 1, 0).completeness()).isEqualTo(20);
		assertThat(ScoreCalculation.calculate(ZEROED_CRITERIA, withObjective(base, "Quero estagiar."), 0, 0).completeness())
				.isEqualTo(20);
		assertThat(ScoreCalculation.calculate(ZEROED_CRITERIA, base, 0, 1).completeness())
				.isEqualTo(20);
		assertThat(ScoreCalculation.calculate(ZEROED_CRITERIA, withSkills(base, List.of("A", "B", "C")), 0, 0)
				.completeness()).isEqualTo(20);
		assertThat(ScoreCalculation.calculate(ZEROED_CRITERIA, withContact(base, "Campinas", "19 99999-0000"), 0, 0)
				.completeness()).isEqualTo(20);
	}

	@Test
	void incompleteItemsDoNotCount() {
		ResumeData base = empty();
		assertThat(ScoreCalculation.calculate(ZEROED_CRITERIA, withSkills(base, List.of("A", "B")), 0, 0)
				.completeness()).isZero();
		assertThat(ScoreCalculation.calculate(ZEROED_CRITERIA, withContact(base, "Campinas", null), 0, 0).completeness())
				.isZero();
		assertThat(ScoreCalculation.calculate(ZEROED_CRITERIA, withContact(base, null, "19 99999-0000"), 0, 0)
				.completeness()).isZero();
		assertThat(ScoreCalculation.calculate(ZEROED_CRITERIA, withObjective(base, "   "), 0, 0).completeness()).isZero();
	}

	@Test
	void atsScoreAndCriteriaSum() {
		assertThat(ScoreCalculation.calculate(new Criteria(20, 10, 15, 5), complete(), 1, 1).ats()).isEqualTo(50);
	}

	@Test
	void finalScoreCombinesSeventyPercentAtsAndThirtyCompleteness() {
		Scores scores = ScoreCalculation.calculate(new Criteria(20, 10, 15, 5), empty(), 1, 1);
		assertThat(scores).isEqualTo(new Scores(50, 40, 47));
	}

	@Test
	void finalScoreRoundsToTheNearestInteger() {
		Scores scores = ScoreCalculation.calculate(new Criteria(25, 25, 10, 1), empty(), 0, 0);
		assertThat(scores).isEqualTo(new Scores(61, 0, 43));
	}

	@Test
	void sayingThereIsNoFormalExperienceCompletesTheExperienceItem() {
		ResumeData d = empty();
		ResumeData withoutExperience = new ResumeData(d.title(), d.fullName(), d.city(), d.email(), d.phone(),
				d.linkedin(), d.objective(), d.skills(), true);

		assertThat(ScoreCalculation.calculate(ZEROED_CRITERIA, withoutExperience, 0, 0).completeness()).isEqualTo(20);
	}

	@Test
	void resumeWithoutExperiencesStillGetsScores() {
		Scores scores = ScoreCalculation.calculate(new Criteria(10, 0, 10, 10), complete(), 0, 1);
		assertThat(scores).isEqualTo(new Scores(30, 80, 45));
	}

	private static ResumeData withObjective(ResumeData d, String objective) {
		return new ResumeData(d.title(), d.fullName(), d.city(), d.email(), d.phone(), d.linkedin(),
				objective, d.skills(), false);
	}

	private static ResumeData withSkills(ResumeData d, List<String> skills) {
		return new ResumeData(d.title(), d.fullName(), d.city(), d.email(), d.phone(), d.linkedin(),
				d.objective(), skills, false);
	}

	private static ResumeData withContact(ResumeData d, String city, String phone) {
		return new ResumeData(d.title(), d.fullName(), city, d.email(), phone, d.linkedin(),
				d.objective(), d.skills(), false);
	}
}
