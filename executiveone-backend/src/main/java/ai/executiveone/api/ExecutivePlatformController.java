package ai.executiveone.api;

import ai.executiveone.core.agent.ExecutiveAgentOrchestrator;
import ai.executiveone.core.domain.ModuleRecordEntity;
import ai.executiveone.core.repo.ApprovalRequestRepository;
import ai.executiveone.core.repo.AuditLogRepository;
import ai.executiveone.core.repo.ModuleRecordRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1")
public class ExecutivePlatformController {
    private final ExecutiveAgentOrchestrator agent;
    private final ModuleRecordRepository recordRepo;
    private final ApprovalRequestRepository approvalRepo;
    private final AuditLogRepository auditRepo;

    public ExecutivePlatformController(ExecutiveAgentOrchestrator agent,
                                       ModuleRecordRepository recordRepo,
                                       ApprovalRequestRepository approvalRepo,
                                       AuditLogRepository auditRepo) {
        this.agent = agent;
        this.recordRepo = recordRepo;
        this.approvalRepo = approvalRepo;
        this.auditRepo = auditRepo;
    }

    @GetMapping("/modules/{moduleNumber}/records")
    public List<ModuleRecordEntity> listRecords(@PathVariable int moduleNumber,
                                                @RequestHeader(value = "X-User-Id", defaultValue = "1") Long userId) {
        validateModule(moduleNumber);
        return recordRepo.findByUserIdAndModuleNumberOrderByIdDesc(userId, moduleNumber);
    }

    @PostMapping("/modules/{moduleNumber}/records")
    public ModuleRecordEntity createRecord(@PathVariable int moduleNumber,
                                           @RequestHeader(value = "X-User-Id", defaultValue = "1") Long userId,
                                           @RequestBody Map<String, String> body) {
        validateModule(moduleNumber);
        ModuleRecordEntity entity = new ModuleRecordEntity();
        entity.setUserId(userId);
        entity.setModuleNumber(moduleNumber);
        entity.setRecordType(body.getOrDefault("recordType", "ACTION"));
        entity.setTitle(body.getOrDefault("title", "Untitled"));
        entity.setPayloadJson(body.getOrDefault("payloadJson", "{}"));
        entity.setDataSource("POSTGRESQL_LIVE");
        return recordRepo.save(entity);
    }

    @PostMapping("/agent/execute")
    public Map<String, Object> execute(@RequestHeader(value = "X-User-Id", defaultValue = "1") Long userId,
                                       @RequestBody Map<String, Object> req) {
        String moduleCode = String.valueOf(req.getOrDefault("moduleCode", "M01"));
        String actionType = String.valueOf(req.getOrDefault("actionType", "AI_CHAT"));
        @SuppressWarnings("unchecked")
        Map<String, Object> params = (Map<String, Object>) req.getOrDefault("params", Map.of());
        boolean approved = Boolean.parseBoolean(String.valueOf(req.getOrDefault("approved", "false")));
        return agent.executeCommand(userId, moduleCode, actionType, params, approved);
    }

    @GetMapping("/approvals")
    public List<?> approvals(@RequestHeader(value = "X-User-Id", defaultValue = "1") Long userId) {
        return approvalRepo.findByUserIdOrderByIdDesc(userId);
    }

    @PostMapping("/approvals/{id}/decision")
    public ResponseEntity<?> decide(@PathVariable Long id, @RequestParam boolean approve) {
        return ResponseEntity.ok(agent.decideApproval(id, approve));
    }

    @GetMapping("/audit-logs")
    public List<?> auditLogs() {
        return auditRepo.findTop100ByOrderByIdDesc();
    }

    private void validateModule(int n) {
        if (n < 1 || n > 18) throw new IllegalArgumentException("Module must be between 1 and 18");
    }
}
