package br.com.curriculostar.auth.repository;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

import br.com.curriculostar.auth.model.Profile;

public interface ProfileRepository extends JpaRepository<Profile, UUID> {

	@Transactional
	@Modifying
	@Query(value = """
			insert into profiles (id, name, email) values (:id, :name, :email)
			on conflict (id) do update set name = excluded.name, email = excluded.email
			""", nativeQuery = true)
	void saveOrUpdate(@Param("id") UUID id, @Param("name") String name, @Param("email") String email);
}
