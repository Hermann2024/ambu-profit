package com.profitambu.cpam.persistence;

import com.profitambu.cpam.domain.AgencyBenchmark;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface AgencyBenchmarkRepository extends JpaRepository<AgencyBenchmark, Long> {
}
