package br.com.curriculostar.auth.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import jakarta.validation.constraints.NotBlank;

public record LoginGoogleRequest(@NotBlank @JsonProperty("id_token") String idToken) {
}
