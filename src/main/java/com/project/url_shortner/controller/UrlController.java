package com.project.url_shortner.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.project.url_shortner.dto.CustomRequest;
import com.project.url_shortner.dto.ShortRequest;
import com.project.url_shortner.dto.ShortResponse;
import com.project.url_shortner.service.UrlService;

import jakarta.servlet.http.HttpServletRequest;

@RestController
public class UrlController {

	private final UrlService urlService;

	public UrlController(UrlService urlService) {
		this.urlService = urlService;
	}

	private String getBaseUrl(HttpServletRequest request) {
		return request.getScheme() + "://" + request.getServerName() + ":" + request.getServerPort();
	}

	@PostMapping("/api/short")
	public ResponseEntity<ShortResponse> createShortUrl(@RequestBody ShortRequest request,
			HttpServletRequest httpRequest) {
		String shortUrl = urlService.createShortUrl(request, getBaseUrl(httpRequest));
		return ResponseEntity.ok(new ShortResponse(shortUrl));
	}

	@PostMapping("/api/short/custom")
	public ResponseEntity<ShortResponse> createCustomShortUrl(@RequestBody CustomRequest request,
			HttpServletRequest httpRequest) {
		String shortUrl = urlService.createCustomShortUrl(request, getBaseUrl(httpRequest));
		return ResponseEntity.ok(new ShortResponse(shortUrl));
	}

	@GetMapping("/{shortCode}")
	public ResponseEntity<Void> redirect(@PathVariable String shortCode) {
		String longUrl = urlService.resolveUrl(shortCode);
		return ResponseEntity.status(302).header("Location", longUrl).build();
	}
}
