package com.profitambu.cpam.application;

import com.profitambu.cpam.domain.CreditNote;
import com.profitambu.cpam.persistence.CreditNoteRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class CreditNoteService {

    private final CreditNoteRepository creditNoteRepository;

    public CreditNoteService(CreditNoteRepository creditNoteRepository) {
        this.creditNoteRepository = creditNoteRepository;
    }

    public CreditNote createCreditNote(Long invoiceId, String reason, BigDecimal amount) {
        CreditNote creditNote = new CreditNote(invoiceId, reason, amount);
        return creditNoteRepository.save(creditNote);
    }

    public Optional<CreditNote> getCreditNote(Long id) {
        return creditNoteRepository.findById(id);
    }

    public List<CreditNote> getCreditNotesByInvoice(Long invoiceId) {
        return creditNoteRepository.findByInvoiceId(invoiceId);
    }

    public CreditNote issueCreditNote(Long id) {
        Optional<CreditNote> optionalCreditNote = creditNoteRepository.findById(id);
        if (optionalCreditNote.isPresent()) {
            CreditNote creditNote = optionalCreditNote.get();
            creditNote.setStatus("ISSUED");
            creditNote.setIssuedAt(LocalDateTime.now());
            return creditNoteRepository.save(creditNote);
        }
        throw new RuntimeException("Credit note not found");
    }

    public CreditNote applyCreditNote(Long id) {
        Optional<CreditNote> optionalCreditNote = creditNoteRepository.findById(id);
        if (optionalCreditNote.isPresent()) {
            CreditNote creditNote = optionalCreditNote.get();
            creditNote.setStatus("APPLIED");
            creditNote.setAppliedAt(LocalDateTime.now());
            return creditNoteRepository.save(creditNote);
        }
        throw new RuntimeException("Credit note not found");
    }

    public void deleteCreditNote(Long id) {
        creditNoteRepository.deleteById(id);
    }
}