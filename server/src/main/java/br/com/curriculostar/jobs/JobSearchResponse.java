package br.com.curriculostar.jobs;

import java.util.List;

public record JobSearchResponse(List<JobResponse> jobs, boolean outdated) {
}
