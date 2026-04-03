package com.profitambu.user.web;

import com.profitambu.user.domain.InteractionType;
import com.profitambu.user.domain.OpportunityStage;
import com.profitambu.user.domain.PrescriberStatus;
import com.profitambu.user.domain.TaskPriority;
import com.profitambu.user.domain.TaskStatus;
import com.profitambu.user.persistence.InteractionEntity;
import com.profitambu.user.persistence.InteractionRepository;
import com.profitambu.user.persistence.OpportunityEntity;
import com.profitambu.user.persistence.OpportunityRepository;
import com.profitambu.user.persistence.PrescriberEntity;
import com.profitambu.user.persistence.PrescriberRepository;
import com.profitambu.user.persistence.TaskEntity;
import com.profitambu.user.persistence.TaskRepository;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final PrescriberRepository prescriberRepository;
    private final OpportunityRepository opportunityRepository;
    private final InteractionRepository interactionRepository;
    private final TaskRepository taskRepository;

    public UserController(
            PrescriberRepository prescriberRepository,
            OpportunityRepository opportunityRepository,
            InteractionRepository interactionRepository,
            TaskRepository taskRepository
    ) {
        this.prescriberRepository = prescriberRepository;
        this.opportunityRepository = opportunityRepository;
        this.interactionRepository = interactionRepository;
        this.taskRepository = taskRepository;
    }

    @GetMapping
    public List<Map<String, Object>> listUsers(@RequestParam(name = "tenantId", defaultValue = "tenant-demo") String tenantId) {
        return prescriberRepository.findByTenantIdOrderByNameAsc(tenantId).stream()
                .collect(Collectors.groupingBy(PrescriberEntity::getOwnerName, Collectors.counting()))
                .entrySet().stream()
                .map(entry -> Map.<String, Object>of(
                        "id", entry.getKey().toLowerCase(Locale.ROOT).replace(" ", "-"),
                        "name", entry.getKey(),
                        "role", "Responsable comptes prescripteurs",
                        "missions", entry.getValue()
                ))
                .toList();
    }

    @GetMapping("/prescribers")
    public List<Map<String, Object>> prescribers(@RequestParam(name = "tenantId", defaultValue = "tenant-demo") String tenantId) {
        List<OpportunityEntity> opportunities = opportunityRepository.findByTenantIdOrderByUpdatedAtDesc(tenantId);
        return prescriberRepository.findByTenantIdOrderByNameAsc(tenantId).stream()
                .map(prescriber -> toPrescriberSummary(prescriber, opportunities))
                .sorted(Comparator.comparing((Map<String, Object> item) -> ((Number) item.get("monthlyProfit")).doubleValue()).reversed())
                .toList();
    }

    @GetMapping("/prescribers/{prescriberId}")
    public Map<String, Object> prescriberDetail(
            @PathVariable("prescriberId") String prescriberId,
            @RequestParam(name = "tenantId", defaultValue = "tenant-demo") String tenantId
    ) {
        PrescriberEntity prescriber = prescriberRepository.findById(prescriberId)
                .filter(entity -> tenantId.equals(entity.getTenantId()))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Prescriber not found"));
        List<OpportunityEntity> opportunities = opportunityRepository.findByTenantIdAndPrescriberIdOrderByUpdatedAtDesc(tenantId, prescriberId);
        return Map.of(
                "prescriber", toPrescriberSummary(prescriber, opportunities),
                "opportunities", opportunities.stream().map(this::toOpportunitySummary).toList(),
                "interactions", interactionRepository.findByTenantIdAndPrescriberIdOrderByCreatedAtDesc(tenantId, prescriberId).stream().map(this::toInteractionSummary).toList(),
                "tasks", taskRepository.findByTenantIdAndPrescriberIdOrderByDueAtAsc(tenantId, prescriberId).stream().map(this::toTaskSummary).toList()
        );
    }

    @PostMapping("/prescribers")
    @ResponseStatus(HttpStatus.CREATED)
    public Map<String, Object> createPrescriber(@Valid @RequestBody CreatePrescriberRequest request) {
        PrescriberEntity entity = new PrescriberEntity();
        entity.setId(UUID.randomUUID().toString());
        entity.setTenantId(request.tenantId());
        entity.setName(request.name());
        entity.setType(request.type());
        entity.setZone(request.zone());
        entity.setContactName(request.contactName());
        entity.setContactEmail(request.contactEmail());
        entity.setContactPhone(request.contactPhone());
        entity.setStatus(request.status());
        entity.setOwnerName(request.ownerName());
        entity.setNextAction(request.nextAction());
        entity.setNextActionDueAt(request.nextActionDueAt());
        entity.setLastContactAt(Instant.now());
        entity.setPotentialMonthlyRevenue(request.potentialMonthlyRevenue());
        entity.setNotes(request.notes());
        prescriberRepository.save(entity);
        return toPrescriberSummary(entity, List.of());
    }

    @GetMapping("/sales-opportunities")
    public List<Map<String, Object>> salesOpportunities(@RequestParam(name = "tenantId", defaultValue = "tenant-demo") String tenantId) {
        return opportunityRepository.findByTenantIdOrderByUpdatedAtDesc(tenantId).stream()
                .sorted(Comparator.comparing(OpportunityEntity::getProbability).reversed())
                .map(this::toOpportunitySummary)
                .toList();
    }

    @PostMapping("/sales-opportunities")
    @ResponseStatus(HttpStatus.CREATED)
    public Map<String, Object> createOpportunity(@Valid @RequestBody CreateOpportunityRequest request) {
        ensurePrescriber(request.tenantId(), request.prescriberId());
        OpportunityEntity entity = new OpportunityEntity();
        entity.setId(UUID.randomUUID().toString());
        entity.setTenantId(request.tenantId());
        entity.setPrescriberId(request.prescriberId());
        entity.setTitle(request.title());
        entity.setStage(request.stage());
        entity.setProbability(request.probability());
        entity.setOwnerName(request.ownerName());
        entity.setNextStep(request.nextStep());
        entity.setCloseTargetDate(request.closeTargetDate());
        entity.setEstimatedMonthlyRevenue(request.estimatedMonthlyRevenue());
        entity.setUpdatedAt(Instant.now());
        opportunityRepository.save(entity);
        return toOpportunitySummary(entity);
    }

    @GetMapping("/prescribers/{prescriberId}/interactions")
    public List<Map<String, Object>> interactions(
            @PathVariable("prescriberId") String prescriberId,
            @RequestParam(name = "tenantId", defaultValue = "tenant-demo") String tenantId
    ) {
        ensurePrescriber(tenantId, prescriberId);
        return interactionRepository.findByTenantIdAndPrescriberIdOrderByCreatedAtDesc(tenantId, prescriberId).stream()
                .map(this::toInteractionSummary)
                .toList();
    }

    @PostMapping("/prescribers/{prescriberId}/interactions")
    @ResponseStatus(HttpStatus.CREATED)
    public Map<String, Object> createInteraction(
            @PathVariable("prescriberId") String prescriberId,
            @Valid @RequestBody CreateInteractionRequest request
    ) {
        PrescriberEntity prescriber = ensurePrescriber(request.tenantId(), prescriberId);
        InteractionEntity entity = new InteractionEntity();
        entity.setId(UUID.randomUUID().toString());
        entity.setTenantId(request.tenantId());
        entity.setPrescriberId(prescriberId);
        entity.setType(request.type());
        entity.setAuthorName(request.authorName());
        entity.setSummary(request.summary());
        entity.setOutcome(request.outcome());
        entity.setNextStep(request.nextStep());
        entity.setCreatedAt(Instant.now());
        interactionRepository.save(entity);

        prescriber.setLastContactAt(entity.getCreatedAt());
        prescriber.setNextAction(request.nextStep());
        prescriber.setNextActionDueAt(request.nextActionDueAt());
        prescriberRepository.save(prescriber);
        return toInteractionSummary(entity);
    }

    @GetMapping("/prescribers/{prescriberId}/tasks")
    public List<Map<String, Object>> tasks(
            @PathVariable("prescriberId") String prescriberId,
            @RequestParam(name = "tenantId", defaultValue = "tenant-demo") String tenantId
    ) {
        ensurePrescriber(tenantId, prescriberId);
        return taskRepository.findByTenantIdAndPrescriberIdOrderByDueAtAsc(tenantId, prescriberId).stream()
                .map(this::toTaskSummary)
                .toList();
    }

    @PostMapping("/prescribers/{prescriberId}/tasks")
    @ResponseStatus(HttpStatus.CREATED)
    public Map<String, Object> createTask(
            @PathVariable("prescriberId") String prescriberId,
            @Valid @RequestBody CreateTaskRequest request
    ) {
        ensurePrescriber(request.tenantId(), prescriberId);
        TaskEntity entity = new TaskEntity();
        entity.setId(UUID.randomUUID().toString());
        entity.setTenantId(request.tenantId());
        entity.setPrescriberId(prescriberId);
        entity.setTitle(request.title());
        entity.setOwnerName(request.ownerName());
        entity.setPriority(request.priority());
        entity.setStatus(TaskStatus.TODO);
        entity.setDueAt(request.dueAt());
        taskRepository.save(entity);
        return toTaskSummary(entity);
    }

    private PrescriberEntity ensurePrescriber(String tenantId, String prescriberId) {
        return prescriberRepository.findById(prescriberId)
                .filter(entity -> tenantId.equals(entity.getTenantId()))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Prescriber not found"));
    }

    private Map<String, Object> toPrescriberSummary(PrescriberEntity prescriber, List<OpportunityEntity> opportunities) {
        double weightedRevenue = opportunities.stream()
                .filter(opportunity -> opportunity.getStage() != OpportunityStage.LOST)
                .mapToDouble(opportunity -> opportunity.getEstimatedMonthlyRevenue() * (opportunity.getProbability() / 100.0d))
                .sum();
        double monthlyRevenue = weightedRevenue > 0 ? weightedRevenue : prescriber.getPotentialMonthlyRevenue();
        double monthlyProfit = monthlyRevenue * 0.36d;
        long activeOpportunities = opportunities.stream().filter(opportunity -> opportunity.getStage() != OpportunityStage.LOST).count();
        String trend = switch (prescriber.getStatus()) {
            case ACTIVE -> "+18%";
            case WARM -> "+9%";
            case COLD -> "+3%";
        };
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("id", prescriber.getId());
        payload.put("name", prescriber.getName());
        payload.put("type", prescriber.getType());
        payload.put("zone", prescriber.getZone());
        payload.put("contactName", prescriber.getContactName());
        payload.put("contactEmail", prescriber.getContactEmail());
        payload.put("contactPhone", prescriber.getContactPhone());
        payload.put("ownerName", prescriber.getOwnerName());
        payload.put("status", prescriber.getStatus().name());
        payload.put("nextAction", prescriber.getNextAction());
        payload.put("nextActionDueAt", prescriber.getNextActionDueAt());
        payload.put("monthlyRevenue", round(monthlyRevenue));
        payload.put("monthlyProfit", round(monthlyProfit));
        payload.put("missions", Math.max(1L, activeOpportunities));
        payload.put("trend", trend);
        payload.put("notes", prescriber.getNotes());
        return payload;
    }

    private Map<String, Object> toOpportunitySummary(OpportunityEntity entity) {
        PrescriberEntity prescriber = prescriberRepository.findById(entity.getPrescriberId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Prescriber not found"));
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("id", entity.getId());
        payload.put("accountId", prescriber.getId());
        payload.put("account", prescriber.getName());
        payload.put("action", entity.getTitle());
        payload.put("impact", "+" + (int) round(entity.getEstimatedMonthlyRevenue()) + " EUR / mois");
        payload.put("stage", entity.getStage().name());
        payload.put("probability", entity.getProbability());
        payload.put("ownerName", entity.getOwnerName());
        payload.put("nextStep", entity.getNextStep());
        payload.put("closeTargetDate", entity.getCloseTargetDate());
        payload.put("zone", prescriber.getZone());
        return payload;
    }

    private Map<String, Object> toInteractionSummary(InteractionEntity entity) {
        return Map.of(
                "id", entity.getId(),
                "type", entity.getType().name(),
                "authorName", entity.getAuthorName(),
                "summary", entity.getSummary(),
                "outcome", entity.getOutcome(),
                "nextStep", entity.getNextStep(),
                "createdAt", entity.getCreatedAt()
        );
    }

    private Map<String, Object> toTaskSummary(TaskEntity entity) {
        return Map.of(
                "id", entity.getId(),
                "title", entity.getTitle(),
                "ownerName", entity.getOwnerName(),
                "priority", entity.getPriority().name(),
                "status", entity.getStatus().name(),
                "dueAt", entity.getDueAt()
        );
    }

    private double round(double value) {
        return Math.round(value * 10.0d) / 10.0d;
    }

    public record CreatePrescriberRequest(
            @NotBlank String tenantId,
            @NotBlank String name,
            @NotBlank String type,
            @NotBlank String zone,
            @NotBlank String contactName,
            @Email String contactEmail,
            @NotBlank String contactPhone,
            @NotNull PrescriberStatus status,
            @NotBlank String ownerName,
            @NotBlank String nextAction,
            @NotNull Instant nextActionDueAt,
            @Min(0) double potentialMonthlyRevenue,
            @NotBlank String notes
    ) {
    }

    public record CreateOpportunityRequest(
            @NotBlank String tenantId,
            @NotBlank String prescriberId,
            @NotBlank String title,
            @NotNull OpportunityStage stage,
            @Min(0) @Max(100) int probability,
            @NotBlank String ownerName,
            @NotBlank String nextStep,
            @NotNull LocalDate closeTargetDate,
            @Min(0) double estimatedMonthlyRevenue
    ) {
    }

    public record CreateInteractionRequest(
            @NotBlank String tenantId,
            @NotNull InteractionType type,
            @NotBlank String authorName,
            @NotBlank String summary,
            @NotBlank String outcome,
            @NotBlank String nextStep,
            @NotNull Instant nextActionDueAt
    ) {
    }

    public record CreateTaskRequest(
            @NotBlank String tenantId,
            @NotBlank String title,
            @NotBlank String ownerName,
            @NotNull TaskPriority priority,
            @NotNull Instant dueAt
    ) {
    }
}
