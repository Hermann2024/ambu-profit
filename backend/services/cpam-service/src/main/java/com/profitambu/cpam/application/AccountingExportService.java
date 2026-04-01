package com.profitambu.cpam.application;

import com.profitambu.cpam.domain.AccountingExport;
import com.profitambu.cpam.persistence.AccountingExportRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class AccountingExportService {

    private final AccountingExportRepository accountingExportRepository;

    public AccountingExportService(AccountingExportRepository accountingExportRepository) {
        this.accountingExportRepository = accountingExportRepository;
    }

    public AccountingExport createExport(String tenantId, String exportType) {
        AccountingExport export = new AccountingExport(tenantId, exportType);
        return accountingExportRepository.save(export);
    }

    public AccountingExport prepareExport(Long exportId, String fileName, String filePath, Integer recordCount, BigDecimal totalAmount) {
        var export = accountingExportRepository.findById(exportId);
        if (export.isPresent()) {
            AccountingExport e = export.get();
            e.setFileName(fileName);
            e.setFilePath(filePath);
            e.setRecordCount(recordCount);
            e.setTotalAmount(totalAmount);
            e.setStatus("READY");
            return accountingExportRepository.save(e);
        }
        throw new RuntimeException("Export not found");
    }

    public AccountingExport sendExport(Long exportId) {
        var export = accountingExportRepository.findById(exportId);
        if (export.isPresent()) {
            AccountingExport e = export.get();
            e.setStatus("SENT");
            e.setExportedAt(LocalDateTime.now());
            // TODO: Send to accounting software via API
            return accountingExportRepository.save(e);
        }
        throw new RuntimeException("Export not found");
    }

    public List<AccountingExport> getExportsByTenant(String tenantId) {
        return accountingExportRepository.findByTenantId(tenantId);
    }

    public AccountingExport markExportError(Long exportId, String errorMessage) {
        var export = accountingExportRepository.findById(exportId);
        if (export.isPresent()) {
            AccountingExport e = export.get();
            e.setStatus("ERROR");
            e.setErrorMessage(errorMessage);
            return accountingExportRepository.save(e);
        }
        throw new RuntimeException("Export not found");
    }
}