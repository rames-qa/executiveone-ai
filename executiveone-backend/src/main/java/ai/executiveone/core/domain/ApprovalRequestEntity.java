package ai.executiveone.core.domain;
import jakarta.persistence.*;
import java.time.Instant;
@Entity @Table(name = "approval_requests")
public class ApprovalRequestEntity {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @Column(name = "user_id", nullable = false) private Long userId;
    @Column(name = "module_code", nullable = false) private String moduleCode;
    @Column(name = "action_type", nullable = false) private String actionType;
    @Column(name = "payload_json", nullable = false, columnDefinition = "TEXT") private String payloadJson;
    @Column(nullable = false) private String status = "PENDING_APPROVAL";
    @Column(name = "created_at", nullable = false) private Instant createdAt = Instant.now();
    @Column(name = "decided_at") private Instant decidedAt;
    public Long getId() { return id; }
    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }
    public String getModuleCode() { return moduleCode; }
    public void setModuleCode(String moduleCode) { this.moduleCode = moduleCode; }
    public String getActionType() { return actionType; }
    public void setActionType(String actionType) { this.actionType = actionType; }
    public String getPayloadJson() { return payloadJson; }
    public void setPayloadJson(String payloadJson) { this.payloadJson = payloadJson; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public void setDecidedAt(Instant decidedAt) { this.decidedAt = decidedAt; }
}