package com.profitambu.cpam.persistence;

import com.profitambu.cpam.domain.Document;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DocumentRepository extends JpaRepository<Document, Long> {
    List<Document> findByInvoiceId(Long invoiceId);
}