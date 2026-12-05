package br.com.curriculostar.ai;

public interface LanguageModel {

	String respondInJson(String instructions, String userData, double temperature);
}
