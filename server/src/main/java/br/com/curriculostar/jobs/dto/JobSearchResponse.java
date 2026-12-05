package br.com.curriculostar.jobs.dto;

import java.util.List;

public record JobSearchResponse(List<JobResponse> jobs, boolean outdated) {
}
