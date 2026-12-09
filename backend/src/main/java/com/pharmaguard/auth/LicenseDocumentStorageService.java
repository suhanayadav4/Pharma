package com.pharmaguard.auth;

import com.pharmaguard.common.exception.BusinessRuleViolationException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.Locale;
import java.util.UUID;

@Service
public class LicenseDocumentStorageService {

    private static final long MAX_FILE_SIZE = 5 * 1024 * 1024;
    private final Path storageDirectory;

    public LicenseDocumentStorageService(
            @Value("${pharmaguard.storage.license-documents-path:./private/license-documents}") String path) {
        storageDirectory = Path.of(path).toAbsolutePath().normalize();
    }

    public String store(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new BusinessRuleViolationException("LICENSE_DOCUMENT_REQUIRED", "Upload a licence document");
        }
        if (file.getSize() > MAX_FILE_SIZE) {
            throw new BusinessRuleViolationException("LICENSE_DOCUMENT_TOO_LARGE", "Licence documents must be 5 MB or smaller");
        }

        String extension = extensionFor(file.getContentType());
        byte[] content;
        try {
            content = file.getBytes();
        } catch (IOException ex) {
            throw new UncheckedIOException("Could not read uploaded licence document", ex);
        }
        if (!hasExpectedSignature(content, extension)) {
            throw new BusinessRuleViolationException("INVALID_LICENSE_DOCUMENT", "Upload a valid PDF, JPEG, or PNG licence document");
        }

        String key = UUID.randomUUID() + extension;
        Path destination = storageDirectory.resolve(key).normalize();
        if (!destination.startsWith(storageDirectory)) {
            throw new IllegalStateException("Invalid licence document destination");
        }
        try {
            Files.createDirectories(storageDirectory);
            Files.write(destination, content, StandardOpenOption.CREATE_NEW, StandardOpenOption.WRITE);
        } catch (IOException ex) {
            throw new UncheckedIOException("Could not store uploaded licence document", ex);
        }
        return key;
    }

    public StoredLicenseDocument load(String key) {
        String extension = extensionFromKey(key);
        Path source = storageDirectory.resolve(key).normalize();
        if (!source.startsWith(storageDirectory)) {
            throw new IllegalArgumentException("Invalid licence document key");
        }
        try {
            return new StoredLicenseDocument(
                    Files.readAllBytes(source),
                    contentTypeFor(extension),
                    "licence-document" + extension
            );
        } catch (IOException ex) {
            throw new UncheckedIOException("Could not read stored licence document", ex);
        }
    }

    public void delete(String key) {
        if (key == null || key.isBlank()) return;
        extensionFromKey(key);
        try {
            Files.deleteIfExists(storageDirectory.resolve(key).normalize());
        } catch (IOException ex) {
            throw new UncheckedIOException("Could not remove stored licence document", ex);
        }
    }

    private String extensionFor(String contentType) {
        if (contentType == null) {
            throw new BusinessRuleViolationException("INVALID_LICENSE_DOCUMENT", "Only PDF, JPEG, and PNG licence documents are accepted");
        }
        return switch (contentType.toLowerCase(Locale.ROOT)) {
            case "application/pdf" -> ".pdf";
            case "image/jpeg" -> ".jpg";
            case "image/png" -> ".png";
            default -> throw new BusinessRuleViolationException(
                    "INVALID_LICENSE_DOCUMENT", "Only PDF, JPEG, and PNG licence documents are accepted");
        };
    }

    private String extensionFromKey(String key) {
        if (key == null || !key.matches("[0-9a-fA-F-]{36}\\.(pdf|jpg|png)")) {
            throw new IllegalArgumentException("Invalid licence document key");
        }
        return key.substring(key.lastIndexOf('.'));
    }

    private boolean hasExpectedSignature(byte[] content, String extension) {
        if (".pdf".equals(extension)) {
            return content.length >= 4
                    && content[0] == '%'
                    && content[1] == 'P'
                    && content[2] == 'D'
                    && content[3] == 'F';
        }
        if (".jpg".equals(extension)) {
            return content.length >= 3
                    && (content[0] & 0xff) == 0xff
                    && (content[1] & 0xff) == 0xd8
                    && (content[2] & 0xff) == 0xff;
        }
        return content.length >= 8
                && (content[0] & 0xff) == 0x89
                && content[1] == 'P'
                && content[2] == 'N'
                && content[3] == 'G'
                && (content[4] & 0xff) == 0x0d
                && (content[5] & 0xff) == 0x0a
                && (content[6] & 0xff) == 0x1a
                && (content[7] & 0xff) == 0x0a;
    }

    private String contentTypeFor(String extension) {
        return switch (extension) {
            case ".pdf" -> "application/pdf";
            case ".jpg" -> "image/jpeg";
            default -> "image/png";
        };
    }

    public record StoredLicenseDocument(byte[] content, String contentType, String filename) {}
}
