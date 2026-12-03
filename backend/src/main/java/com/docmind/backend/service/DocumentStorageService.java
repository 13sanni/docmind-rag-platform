package com.docmind.backend.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.UUID;

@Service
public class DocumentStorageService {
	private final Path root;
	public DocumentStorageService(@Value("${app.document-storage-path:./data/documents}") String root) {
		this.root = Path.of(root).toAbsolutePath().normalize();
	}
	public void store(String key, MultipartFile file) throws IOException {
		Files.createDirectories(root);
		Path target = root.resolve(key).normalize();
		if (!target.getParent().equals(root)) throw new IOException("Invalid storage key");
		try (var input = file.getInputStream()) { Files.copy(input, target, StandardCopyOption.REPLACE_EXISTING); }
	}
	public void delete(String key) throws IOException {
		Path target = root.resolve(key).normalize();
		if (!target.getParent().equals(root)) throw new IOException("Invalid storage key");
		Files.deleteIfExists(target);
	}
	public java.io.InputStream open(String key) throws IOException {
		Path target = root.resolve(key).normalize();
		if (!target.getParent().equals(root)) throw new IOException("Invalid storage key");
		return Files.newInputStream(target);
	}
	public String newKey() { return UUID.randomUUID().toString(); }
}
