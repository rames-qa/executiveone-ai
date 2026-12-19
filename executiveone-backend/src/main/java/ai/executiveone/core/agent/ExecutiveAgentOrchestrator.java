package ai.executiveone.core.agent;

import ai.executiveone.core.domain.ApprovalRequestEntity;
import ai.executiveone.core.domain.AuditLogEntity;
import ai.executiveone.core.integration.ExternalApiConnectors;
import ai.executiveone.core.integration.IntegrationResult;
import ai.executiveone.core.repo.ApprovalRequestRepository;
import ai.executiveone.core.repo.AuditLogRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.Instant;
import java.util.Map;
import java.util.Set;

@Service
public class ExecutiveAgentOrchestrator {
    private static final Set<String> SENSITIVE_ACTIONS = Set.of(
        "PAYMENT_INITIATE", "PURCHASE_ORDER", "BOOKING_CONFIRM", "SEND_WHATSAPP", "SEND_EMAIL", "DOCUMENT_SHARE"
    );

    private final ExternalApiConnectors connectors;
    private final ApprovalRequestRepository approvalRepo;
    private final AuditLogRepository auditRepo;

    public ExecutiveAgentOrchestrator(ExternalApiConnectors connectors,
                                        ApprovalRequestRepository approvalRepo,
                                        AuditLogRepository auditRepo) {
        this.connectors = connectors;
        this.approvalRepo = approvalRepo;
        this.auditRepo = auditRepo;
    }

    @Transactional
    public Map<String, Object> executeCommand(Long userId, String moduleCode, String actionType,
                                              Map<String, Object> params, boolean confirmedApprovalIdPresent) {
        if (SENSITIVE_ACTIONS.contains(actionType) && !confirmedApprovalIdPresent) {
            ApprovalRequestEntity req = new ApprovalRequestEntity();
            req.setUserId(userId);
            req.setModuleCode(moduleCode);
            req.setActionType(actionType);
            req.setPayloadJson(params.toString());
            req.setStatus("PENDING_APPROVAL");
            ApprovalRequestEntity saved = approvalRepo.save(req);
            audit(userId, moduleCode, actionType, "APPROVAL_GATE", "PENDING_APPROVAL", "Approval ID " + saved.getId());
            return Map.of("status", "PENDING_APPROVAL", "approvalId", saved.getId(), "actionType", actionType);
        }

        IntegrationResult<?> result = switch (actionType) {
            case "AI_CHAT" -> connectors.chatCompletion(String.valueOf(params.getOrDefault("prompt", "")));
            case "MAPS_DIRECTIONS" -> connectors.directions(
                String.valueOf(params.getOrDefault("origin", "")),
                String.valueOf(params.getOrDefault("destination", ""))
            );
            case "PAYMENT_INITIATE" -> connectors.createRazorpayOrder(
                Long.parseLong(String.valueOf(params.getOrDefault("amountPaise", "0"))),
                String.valueOf(params.getOrDefault("receipt", "rcpt"))
            );
            case "SEND_WHATSAPP" -> connectors.sendWhatsAppMessage(
                String.valueOf(params.getOrDefault("to", "")),
                String.valueOf(params.getOrDefault("text", ""))
            );
            case "DIGILOCKER_STATUS" -> connectors.digiLockerStatus();
            default -> IntegrationResult.notConnected(moduleCode, "Unsupported or unconfigured action: " + actionType);
        };

        audit(userId, moduleCode, actionType, result.dataSource(), result.status(), result.message());
        return Map.of(
            "provider", result.provider(),
            "status", result.status(),
            "dataSource", result.dataSource(),
            "syncedAt", result.syncedAt(),
            "message", result.message(),
            "data", result.data()
        );
    }

    @Transactional
    public ApprovalRequestEntity decideApproval(Long approvalId, boolean approve) {
        ApprovalRequestEntity req = approvalRepo.findById(approvalId)
            .orElseThrow(() -> new IllegalArgumentException("Approval not found: " + approvalId));
        req.setStatus(approve ? "APPROVED" : "REJECTED");
        req.setDecidedAt(Instant.now());
        return approvalRepo.save(req);
    }

    private void audit(Long userId, String moduleCode, String op, String source, String status, String detail) {
        AuditLogEntity log = new AuditLogEntity();
        log.setUserId(userId);
        log.setModuleCode(moduleCode);
        log.setOperation(op);
        log.setDataSource(source);
        log.setStatus(status);
        log.setDetail(detail);
        auditRepo.save(log);
    }
}
