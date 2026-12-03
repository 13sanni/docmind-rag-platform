package com.docmind.backend.processing;

import org.apache.tika.Tika;
import org.apache.tika.exception.TikaException;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.io.InputStream;

@Component
public class DocumentParser {
	private final Tika tika = new Tika();

	public String extract(InputStream input, String filename) throws IOException, TikaException {
		return tika.parseToString(input, new org.apache.tika.metadata.Metadata() {{ set("resourceName", filename); }});
	}
}
