package com.project.url_shortner.repository;

import com.project.url_shortner.model.UrlMapping;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UrlRepository extends JpaRepository<UrlMapping, Long> {
	Optional<UrlMapping> findByShortCode(String shortCode);

	boolean existsByShortCode(String shortCode);
}
