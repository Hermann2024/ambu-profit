package com.profitambu.cpam.application;

import com.profitambu.cpam.domain.Invoice;
import com.profitambu.cpam.persistence.InvoiceRepository;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class InvoiceService {

    private final InvoiceRepository invoiceRepository;
    private final WebClient webClient;

    public InvoiceService(InvoiceRepository invoiceRepository, WebClient.Builder webClientBuilder) {
        this.invoiceRepository = invoiceRepository;
        this.webClient = webClientBuilder.baseUrl("https://api.cpam.fr").build();
    }

    public Invoice createInvoice(String claimId, BigDecimal amount) {
        Invoice invoice = new Invoice(claimId, amount);
        return invoiceRepository.save(invoice);
    }

    public Optional<Invoice> getInvoice(Long id) {
        return invoiceRepository.findById(id);
    }

    public List<Invoice> getAllInvoices() {
        return invoiceRepository.findAll();
    }

    public Invoice sendInvoice(Long id) {
        Optional<Invoice> optionalInvoice = invoiceRepository.findById(id);
        if (optionalInvoice.isPresent()) {
            Invoice invoice = optionalInvoice.get();
            invoice.setStatus("SENT");
            invoice.setSentAt(LocalDateTime.now());
            return invoiceRepository.save(invoice);
        }
        throw new RuntimeException("Invoice not found");
    }

    public String communicateWithCpam(Long invoiceId) {
        Optional<Invoice> optionalInvoice = invoiceRepository.findById(invoiceId);
        if (optionalInvoice.isPresent()) {
            Invoice invoice = optionalInvoice.get();
            // Communicate invoice data to CPAM API
            try {
                String response = webClient.post()
                        .uri("/communicate-invoice")
                        .bodyValue(invoice)
                        .retrieve()
                        .bodyToMono(String.class)
                        .block();
                return "Invoice " + invoiceId + " communicated to CPAM: " + response;
            } catch (Exception e) {
                return "Failed to communicate invoice " + invoiceId + " to CPAM: " + e.getMessage();
            }
        }
        return "Invoice not found";
    }
}