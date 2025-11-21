package com.project.url_shortner.service;

import com.project.url_shortner.dto.CustomRequest;
import com.project.url_shortner.dto.ShortRequest;
import com.project.url_shortner.model.UrlMapping;
import com.project.url_shortner.repository.UrlRepository;
import com.project.url_shortner.util.Base62;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;

@Service
public class UrlService {

	private final UrlRepository urlRepository;

	public UrlService(UrlRepository urlRepository) {
		this.urlRepository = urlRepository;
	}

	public String createShortUrl(ShortRequest request, String baseUrl) {
		int expiryDays = (request.getExpiryDays() != null) ? request.getExpiryDays() : 7;

		UrlMapping mapping = new UrlMapping();
		mapping.setLongUrl(request.getLongUrl());
		mapping.setCustom(false);
		mapping.setCreatedAt(Instant.now());
		mapping.setExpiryAt(Instant.now().plus(Duration.ofDays(expiryDays)));

		urlRepository.save(mapping);

		String shortCode = Base62.encode(mapping.getId());
		mapping.setShortCode(shortCode);
		urlRepository.save(mapping);

		return baseUrl + "/" + shortCode;
	}

	public String createCustomShortUrl(CustomRequest request, String baseUrl) {
		validateAlias(request.getCustomAlias());

		if (urlRepository.existsByShortCode(request.getCustomAlias())) {
			throw new IllegalArgumentException("already in use!");
		}

		int expiryDays = (request.getExpiryDays() != null) ? request.getExpiryDays() : 7;

		UrlMapping mapping = new UrlMapping();
		mapping.setShortCode(request.getCustomAlias());
		mapping.setLongUrl(request.getLongUrl());
		mapping.setCustom(true);
		mapping.setCreatedAt(Instant.now());
		mapping.setExpiryAt(Instant.now().plus(Duration.ofDays(expiryDays)));

		urlRepository.save(mapping);

		return baseUrl + "/" + mapping.getShortCode();
	}

	public String resolveUrl(String shortCode) {
		UrlMapping mapping = urlRepository.findByShortCode(shortCode)
				.orElseThrow(() -> new IllegalArgumentException("ShortURL not found!"));

		if (isExpired(mapping)) {
			urlRepository.delete(mapping);
			throw new IllegalArgumentException("URL expired!");
		}

		return mapping.getLongUrl();
	}

	private boolean isExpired(UrlMapping mapping) {
		return mapping.getExpiryAt() != null && mapping.getExpiryAt().isBefore(Instant.now());
	}

	private void validateAlias(String alias) {
		if (alias == null || alias.isBlank()) {
			throw new IllegalArgumentException("This cannot be empty! Write something here.");
		}

		if (!alias.matches("^[a-zA-Z0-9_-]{3,20}$")) {
			throw new IllegalArgumentException("It must be 3-20 characters!!");
		}
	}
}
