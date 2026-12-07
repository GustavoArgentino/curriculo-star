package br.com.curriculostar.ai.client;

public interface LanguageModel {

	String respondInJson(String instructions, String userData, double temperature);
}
