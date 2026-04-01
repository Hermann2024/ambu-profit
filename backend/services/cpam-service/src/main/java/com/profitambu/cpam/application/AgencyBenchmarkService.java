package com.profitambu.cpam.application;

import com.profitambu.cpam.domain.AgencyBenchmark;
import com.profitambu.cpam.persistence.AgencyBenchmarkRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AgencyBenchmarkService {

    private final AgencyBenchmarkRepository agencyBenchmarkRepository;

    public AgencyBenchmarkService(AgencyBenchmarkRepository agencyBenchmarkRepository) {
        this.agencyBenchmarkRepository = agencyBenchmarkRepository;
    }

    public AgencyBenchmark createBenchmark(String tenantId, String agencyName) {
        AgencyBenchmark benchmark = new AgencyBenchmark(tenantId, agencyName);
        return agencyBenchmarkRepository.save(benchmark);
    }

    public AgencyBenchmark recordBenchmarkData(Long benchmarkId, Integer tripCount, Double marginRate, 
                                              Double utilizationRate, Double avgTripProfit) {
        var benchmark = agencyBenchmarkRepository.findById(benchmarkId);
        if (benchmark.isPresent()) {
            AgencyBenchmark b = benchmark.get();
            b.setTripCount(tripCount);
            b.setMarginRate(marginRate);
            b.setUtilizationRate(utilizationRate);
            b.setAvgTripProfit(avgTripProfit);
            calculatePerformanceRank(b);
            return agencyBenchmarkRepository.save(b);
        }
        throw new RuntimeException("Benchmark not found");
    }

    private void calculatePerformanceRank(AgencyBenchmark benchmark) {
        // Calculate rank based on margin rate and utilization
        Double score = (benchmark.getMarginRate() * 0.6) + (benchmark.getUtilizationRate() * 0.4);
        if (score > 25) {
            benchmark.setPerformanceRank("TOP_10");
        } else if (score > 20) {
            benchmark.setPerformanceRank("TOP_25");
        } else if (score > 15) {
            benchmark.setPerformanceRank("AVERAGE");
        } else {
            benchmark.setPerformanceRank("BELOW_AVERAGE");
        }
    }

    public List<AgencyBenchmark> getAllBenchmarks() {
        return agencyBenchmarkRepository.findAll();
    }

    public AgencyBenchmark compareToBenchmark(String tenantId) {
        List<AgencyBenchmark> benchmarks = getAllBenchmarks();
        return benchmarks.stream()
                .filter(b -> b.getTenantId().equals(tenantId))
                .findFirst()
                .orElse(null);
    }
}