package br.com.curriculostar.shared;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class StatusController {

	private final JdbcTemplate jdbc;

	public StatusController(JdbcTemplate jdbc) {
		this.jdbc = jdbc;
	}

	@GetMapping("/status")
	public StatusResponse status() {
		try {
			jdbc.queryForObject("select 1", Integer.class);
		} catch (RuntimeException e) {
			throw new ServiceUnavailableException("O banco de dados não está respondendo.", e);
		}
		return new StatusResponse("ok", "ok");
	}

	public record StatusResponse(String server, String database) {
	}
}
