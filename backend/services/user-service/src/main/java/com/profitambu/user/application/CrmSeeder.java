package com.profitambu.user.application;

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
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.time.LocalDate;

@Component
public class CrmSeeder implements CommandLineRunner {

    private final PrescriberRepository prescriberRepository;
    private final OpportunityRepository opportunityRepository;
    private final InteractionRepository interactionRepository;
    private final TaskRepository taskRepository;

    public CrmSeeder(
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

    @Override
    public void run(String... args) {
        if (prescriberRepository.count() > 0) {
            return;
        }

        seedPrescriber("presc-roubaix", "Clinique Roubaix", "Clinique", "Roubaix", "Dr Emilie Roussel", "emilie.roussel@clinique-roubaix.fr", "06 18 24 70 51",
                PrescriberStatus.ACTIVE, "Sofia Martin", "Finaliser la proposition de garde de nuit", Instant.now().plusSeconds(3 * 86400L), Instant.now().minusSeconds(2 * 86400L), 18200.0d,
                "Compte chaud, bon historique de transports programmes.");
        seedPrescriber("presc-lille-centre", "Clinique Lille Centre", "Clinique", "Lille Centre", "Dr Malik Bernard", "malik.bernard@lille-centre.fr", "06 77 42 18 31",
                PrescriberStatus.WARM, "Nassim Benali", "Organiser une visite operationnelle", Instant.now().plusSeconds(5 * 86400L), Instant.now().minusSeconds(5 * 86400L), 12800.0d,
                "Besoin d'une meilleure couverture en fin d'apres-midi.");
        seedPrescriber("presc-lens", "Hopital Lens Artois", "Hopital", "Lens", "Mme Claire Duhamel", "claire.duhamel@lens-artois.fr", "07 80 12 43 55",
                PrescriberStatus.COLD, "Sofia Martin", "Relancer apres le devis CPAM", Instant.now().plusSeconds(7 * 86400L), Instant.now().minusSeconds(12 * 86400L), 9400.0d,
                "Cycle de vente plus lent, sensible au volet facturation.");

        seedOpportunity("opp-roubaix-night", "presc-roubaix", "Contrat garde de nuit", OpportunityStage.NEGOTIATION, 75, "Sofia Martin",
                "Envoyer la version finale de l'offre cadre", LocalDate.now().plusDays(10), 3200.0d);
        seedOpportunity("opp-lille-priority", "presc-lille-centre", "Priorite sorties bloc", OpportunityStage.PROPOSAL, 55, "Nassim Benali",
                "Presenter le plan de couverture 17h-19h", LocalDate.now().plusDays(14), 2100.0d);
        seedOpportunity("opp-lens-recurring", "presc-lens", "Transports recurrents dialyse", OpportunityStage.QUALIFICATION, 35, "Sofia Martin",
                "Reprendre le besoin avec la cellule admissions", LocalDate.now().plusDays(21), 1600.0d);

        seedInteraction("int-roubaix-1", "presc-roubaix", InteractionType.VISIT, "Sofia Martin",
                "Visite du service urgences pour cadrer les pics de demande.", "Accord de principe sur un test de 2 semaines.",
                "Envoyer l'offre avec astreinte de nuit", Instant.now().minusSeconds(2 * 86400L));
        seedInteraction("int-lille-1", "presc-lille-centre", InteractionType.CALL, "Nassim Benali",
                "Appel de qualification des sorties bloc.", "Interet confirme si le taux de ponctualite est documente.",
                "Partager les KPI de ponctualite", Instant.now().minusSeconds(5 * 86400L));
        seedInteraction("int-lens-1", "presc-lens", InteractionType.EMAIL, "Sofia Martin",
                "Relance du devis transports dialyse.", "Attente du retour de la direction financiere.",
                "Replanifier un point a J+7", Instant.now().minusSeconds(12 * 86400L));

        seedTask("task-roubaix-1", "presc-roubaix", "Envoyer l'offre finale garde de nuit", "Sofia Martin", TaskPriority.HIGH, TaskStatus.TODO, Instant.now().plusSeconds(2 * 86400L));
        seedTask("task-lille-1", "presc-lille-centre", "Programmer une visite terrain", "Nassim Benali", TaskPriority.MEDIUM, TaskStatus.TODO, Instant.now().plusSeconds(4 * 86400L));
        seedTask("task-lens-1", "presc-lens", "Relancer le dossier CPAM", "Sofia Martin", TaskPriority.MEDIUM, TaskStatus.TODO, Instant.now().plusSeconds(6 * 86400L));
    }

    private void seedPrescriber(
            String id,
            String name,
            String type,
            String zone,
            String contactName,
            String contactEmail,
            String contactPhone,
            PrescriberStatus status,
            String ownerName,
            String nextAction,
            Instant nextActionDueAt,
            Instant lastContactAt,
            double potentialMonthlyRevenue,
            String notes
    ) {
        PrescriberEntity entity = new PrescriberEntity();
        entity.setId(id);
        entity.setTenantId("tenant-demo");
        entity.setName(name);
        entity.setType(type);
        entity.setZone(zone);
        entity.setContactName(contactName);
        entity.setContactEmail(contactEmail);
        entity.setContactPhone(contactPhone);
        entity.setStatus(status);
        entity.setOwnerName(ownerName);
        entity.setNextAction(nextAction);
        entity.setNextActionDueAt(nextActionDueAt);
        entity.setLastContactAt(lastContactAt);
        entity.setPotentialMonthlyRevenue(potentialMonthlyRevenue);
        entity.setNotes(notes);
        prescriberRepository.save(entity);
    }

    private void seedOpportunity(
            String id,
            String prescriberId,
            String title,
            OpportunityStage stage,
            int probability,
            String ownerName,
            String nextStep,
            LocalDate closeTargetDate,
            double estimatedMonthlyRevenue
    ) {
        OpportunityEntity entity = new OpportunityEntity();
        entity.setId(id);
        entity.setTenantId("tenant-demo");
        entity.setPrescriberId(prescriberId);
        entity.setTitle(title);
        entity.setStage(stage);
        entity.setProbability(probability);
        entity.setOwnerName(ownerName);
        entity.setNextStep(nextStep);
        entity.setCloseTargetDate(closeTargetDate);
        entity.setEstimatedMonthlyRevenue(estimatedMonthlyRevenue);
        entity.setUpdatedAt(Instant.now());
        opportunityRepository.save(entity);
    }

    private void seedInteraction(
            String id,
            String prescriberId,
            InteractionType type,
            String authorName,
            String summary,
            String outcome,
            String nextStep,
            Instant createdAt
    ) {
        InteractionEntity entity = new InteractionEntity();
        entity.setId(id);
        entity.setTenantId("tenant-demo");
        entity.setPrescriberId(prescriberId);
        entity.setType(type);
        entity.setAuthorName(authorName);
        entity.setSummary(summary);
        entity.setOutcome(outcome);
        entity.setNextStep(nextStep);
        entity.setCreatedAt(createdAt);
        interactionRepository.save(entity);
    }

    private void seedTask(
            String id,
            String prescriberId,
            String title,
            String ownerName,
            TaskPriority priority,
            TaskStatus status,
            Instant dueAt
    ) {
        TaskEntity entity = new TaskEntity();
        entity.setId(id);
        entity.setTenantId("tenant-demo");
        entity.setPrescriberId(prescriberId);
        entity.setTitle(title);
        entity.setOwnerName(ownerName);
        entity.setPriority(priority);
        entity.setStatus(status);
        entity.setDueAt(dueAt);
        taskRepository.save(entity);
    }
}
