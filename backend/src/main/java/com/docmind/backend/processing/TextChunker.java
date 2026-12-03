package com.docmind.backend.processing;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
public class TextChunker {
	private final int chunkSize;
	private final int overlap;
	private final int maxChunks;

	public TextChunker(@Value("${app.chunk-size:1200}") int chunkSize,
			@Value("${app.chunk-overlap:150}") int overlap,
			@Value("${app.max-chunks-per-document:10000}") int maxChunks) {
		if (chunkSize < 1 || overlap < 0 || overlap >= chunkSize || maxChunks < 1) throw new IllegalArgumentException("Invalid chunking limits");
		this.chunkSize = chunkSize; this.overlap = overlap; this.maxChunks = maxChunks;
	}

	public List<String> split(String text) {
		String clean = text.replaceAll("\\u0000", "").replaceAll("[\\t\\x0B\\f\\r]+", " ")
				.replaceAll("[ ]{2,}", " ").replaceAll("\\n{3,}", "\\n\\n").strip();
		if (clean.isEmpty()) return List.of();
		List<String> chunks = new ArrayList<>();
		int start = 0;
		while (start < clean.length()) {
			int end = Math.min(start + chunkSize, clean.length());
			if (end < clean.length()) {
				int boundary = Math.max(clean.lastIndexOf('\n', end), clean.lastIndexOf(' ', end));
				if (boundary > start + chunkSize / 2) end = boundary;
			}
			String chunk = clean.substring(start, end).strip();
			if (!chunk.isEmpty()) chunks.add(chunk);
			if (chunks.size() > maxChunks) throw new IllegalArgumentException("Document exceeds the chunk limit");
			start = Math.max(end - overlap, start + 1);
		}
		return List.copyOf(chunks);
	}
}
