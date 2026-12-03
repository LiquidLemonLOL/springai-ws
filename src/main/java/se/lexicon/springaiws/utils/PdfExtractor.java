package se.lexicon.springaiws.utils;

import org.springframework.ai.reader.pdf.PagePdfDocumentReader;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.stereotype.Component;
import org.springframework.ai.document.Document;
import org.springframework.web.multipart.MultipartFile;
import se.lexicon.springaiws.exception.InvalidDocumentException;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.stream.Collectors;

import static java.util.Arrays.copyOf;

@Component
public class PdfExtractor {

    // used to identify PDF file format
    private static final byte[] PDF_IDENT = "%PDF-".getBytes(StandardCharsets.US_ASCII);

    public String extract(MultipartFile file, String fieldName) {
        byte[] bytes;
        try {
            bytes = file.getBytes();
        } catch (IOException e) {
            throw new InvalidDocumentException("Could not read file for " + fieldName + ".");
        }

        // check content
        if (bytes.length != PDF_IDENT.length || !Arrays.equals(copyOf(bytes, PDF_IDENT.length), PDF_IDENT))  {
            throw new InvalidDocumentException(fieldName + " is not a valid PDF file.");
        }


        // read document
        String text;
        try {
            text = new PagePdfDocumentReader(new ByteArrayResource(bytes)).get().stream()
                    .map(Document::getText)
                    .collect(Collectors.joining("\n"))
                    .strip();
        } catch (RuntimeException e) {
            throw new InvalidDocumentException(fieldName + " can not be read.");
        }

        if (text.isBlank()) {
            throw new InvalidDocumentException("No text can be found in " + fieldName + ".");
        }
        return text;
    }

    

}
