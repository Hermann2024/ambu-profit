package com.profitambu.cpam.application;

import com.profitambu.cpam.domain.Document;
import com.profitambu.cpam.persistence.DocumentRepository;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.Optional;

@Service
public class DocumentService {

    private final DocumentRepository documentRepository;
    private final Path uploadDir = Paths.get("uploads");

    public DocumentService(DocumentRepository documentRepository) {
        this.documentRepository = documentRepository;
        try {
            Files.createDirectories(uploadDir);
        } catch (IOException e) {
            throw new RuntimeException("Could not create upload directory", e);
        }
    }

    public Document uploadDocument(Long invoiceId, MultipartFile file) throws IOException {
        String fileName = file.getOriginalFilename();
        Path filePath = uploadDir.resolve(fileName);
        Files.copy(file.getInputStream(), filePath);
        Document document = new Document(invoiceId, fileName, filePath.toString(), file.getContentType());
        return documentRepository.save(document);
    }

    public Optional<Document> getDocument(Long id) {
        return documentRepository.findById(id);
    }

    public List<Document> getDocumentsByInvoice(Long invoiceId) {
        return documentRepository.findByInvoiceId(invoiceId);
    }

    public void deleteDocument(Long id) {
        Optional<Document> optionalDocument = documentRepository.findById(id);
        if (optionalDocument.isPresent()) {
            Document document = optionalDocument.get();
            try {
                Files.deleteIfExists(Paths.get(document.getFilePath()));
            } catch (IOException e) {
                // Log error
            }
            documentRepository.deleteById(id);
        }
    }
}