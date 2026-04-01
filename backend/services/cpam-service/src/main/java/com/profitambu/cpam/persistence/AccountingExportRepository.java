package com.profitambu.cpam.persistence;

import com.profitambu.cpam.domain.AccountingExport;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AccountingExportRepository extends JpaRepository<AccountingExport, Long> {
    List<AccountingExport> findByTenantId(String tenantId);
}
