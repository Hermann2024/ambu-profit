package com.profitambu.ambulance.application;

import com.profitambu.ambulance.domain.AmbulanceStatus;
import com.profitambu.ambulance.persistence.AmbulanceEntity;
import com.profitambu.ambulance.persistence.AmbulanceRepository;
import com.profitambu.ambulance.web.dto.AmbulanceLocationUpdateRequest;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Service;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

@Service
public class AmbulanceService implements CommandLineRunner {

    private final AmbulanceRepository repository;
    private final Map<String, CopyOnWriteArrayList<SseEmitter>> emittersByTenant = new ConcurrentHashMap<>();

    public AmbulanceService(AmbulanceRepository repository) {
        this.repository = repository;
    }

    public List<Map<String, Object>> list(String tenantId) {
        List<AmbulanceEntity> ambulances = repository.findByTenantId(tenantId);
        return ambulances.stream().map(a -> Map.<String, Object>of(
                "id", a.getId(),
                "label", a.getLabel(),
                "status", a.getStatus(),
                "zone", a.getZone(),
                "latitude", a.getLatitude(),
                "longitude", a.getLongitude(),
                "profitabilityScore", a.getProfitabilityScore(),
                "updatedAt", a.getUpdatedAt()
        )).toList();
    }

    public Map<String, Object> upsertLocation(String ambulanceId, AmbulanceLocationUpdateRequest request) {
        AmbulanceEntity entity = repository.findById(ambulanceId).orElseGet(AmbulanceEntity::new);
        entity.setId(ambulanceId);
        entity.setTenantId(request.tenantId());
        entity.setLabel(request.label());
        entity.setStatus(request.status());
        entity.setZone(request.zone());
        entity.setLatitude(request.latitude());
        entity.setLongitude(request.longitude());
        entity.setProfitabilityScore(request.profitabilityScore());
        entity.setUpdatedAt(Instant.now());
        repository.save(entity);
        Map<String, Object> payload = Map.of(
                "id", ambulanceId,
                "tenantId", entity.getTenantId(),
                "label", entity.getLabel(),
                "status", entity.getStatus(),
                "zone", entity.getZone(),
                "latitude", entity.getLatitude(),
                "longitude", entity.getLongitude(),
                "profitabilityScore", entity.getProfitabilityScore(),
                "updatedAt", entity.getUpdatedAt()
        );
        broadcast(entity.getTenantId(), payload);
        return payload;
    }

    public List<AmbulanceEntity> findIdle(String tenantId) {
        return repository.findByTenantIdAndStatus(tenantId, AmbulanceStatus.IDLE);
    }

    public SseEmitter stream(String tenantId) {
        SseEmitter emitter = new SseEmitter(0L);
        CopyOnWriteArrayList<SseEmitter> emitters = emittersByTenant.computeIfAbsent(tenantId, ignored -> new CopyOnWriteArrayList<>());
        emitters.add(emitter);
        emitter.onCompletion(() -> removeEmitter(tenantId, emitter));
        emitter.onTimeout(() -> removeEmitter(tenantId, emitter));
        try {
            emitter.send(SseEmitter.event().name("fleet-snapshot").data(list(tenantId)));
        } catch (Exception ex) {
            emitter.complete();
        }
        return emitter;
    }

    @Override
    public void run(String... args) {
        if (repository.count() > 0) {
            return;
        }

        seed("ambu-01", "tenant-demo", "Ambulance Lille 01", AmbulanceStatus.ON_TRIP, "Lille Centre", 50.62925, 3.057256, 91);
        seed("ambu-02", "tenant-demo", "Ambulance Roubaix 02", AmbulanceStatus.IDLE, "Roubaix", 50.692705, 3.17456, 63);
        seed("ambu-03", "tenant-demo", "Ambulance Lens 03", AmbulanceStatus.IDLE, "Lens", 50.43194, 2.83394, 87);
    }

    private void seed(String id, String tenantId, String label, AmbulanceStatus status, String zone, double latitude, double longitude, int profitabilityScore) {
        AmbulanceEntity entity = new AmbulanceEntity();
        entity.setId(id);
        entity.setTenantId(tenantId);
        entity.setLabel(label);
        entity.setStatus(status);
        entity.setZone(zone);
        entity.setLatitude(latitude);
        entity.setLongitude(longitude);
        entity.setProfitabilityScore(profitabilityScore);
        entity.setUpdatedAt(Instant.now());
        repository.save(entity);
    }

    private void broadcast(String tenantId, Map<String, Object> payload) {
        List<SseEmitter> emitters = emittersByTenant.getOrDefault(tenantId, new CopyOnWriteArrayList<>());
        emitters.forEach(emitter -> {
            try {
                emitter.send(SseEmitter.event().name("ambulance-location").data(payload));
            } catch (Exception ex) {
                emitter.complete();
                removeEmitter(tenantId, emitter);
            }
        });
    }

    private void removeEmitter(String tenantId, SseEmitter emitter) {
        List<SseEmitter> emitters = emittersByTenant.get(tenantId);
        if (emitters == null) {
            return;
        }
        emitters.remove(emitter);
        if (emitters.isEmpty()) {
            emittersByTenant.remove(tenantId);
        }
    }
}
