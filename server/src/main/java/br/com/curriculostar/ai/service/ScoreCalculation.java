package br.com.curriculostar.ai.service;

import java.util.List;
import java.util.stream.Stream;

import br.com.curriculostar.ai.dto.Criteria;
import br.com.curriculostar.ai.dto.Scores;
import br.com.curriculostar.resume.dto.ResumeData;

public final class ScoreCalculation {

	private static final int POINTS_PER_ITEM = 20;
	private static final int SKILLS_MIN = 3;
	private static final double ATS_WEIGHT = 0.7;
	private static final double COMPLETENESS_WEIGHT = 0.3;

	private ScoreCalculation() {
	}

	public static Scores calculate(Criteria criteria, ResumeData resume, int experienceCount, int educationCount) {
		int ats = criteria.sum();
		int completeness = completeness(resume, experienceCount, educationCount);
		int finalScore = (int) Math.round(ATS_WEIGHT * ats + COMPLETENESS_WEIGHT * completeness);
		return new Scores(ats, completeness, finalScore);
	}

	private static int completeness(ResumeData resume, int experienceCount, int educationCount) {
		long completeItems = Stream.of(
				filled(resume.objective()),
				educationCount > 0,
				skills(resume.skills()) >= SKILLS_MIN,
				filled(resume.city()) && filled(resume.email()) && filled(resume.phone()),
				experienceCount > 0 || resume.noFormalExperience())
				.filter(Boolean::booleanValue)
				.count();
		return (int) completeItems * POINTS_PER_ITEM;
	}

	private static long skills(List<String> skills) {
		return skills == null ? 0 : skills.stream().filter(ScoreCalculation::filled).count();
	}

	private static boolean filled(String text) {
		return text != null && !text.isBlank();
	}
}
