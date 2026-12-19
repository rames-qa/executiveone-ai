package ai.executiveone.core.domain;
import jakarta.persistence.*;
import java.time.Instant;
@Entity @Table(name = "audit_logs")
public class AuditLogEntity {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @Column(name = "user_id") private Long userId;
    @Column(name = "module_code", nullable = false) private String moduleCode;
    @Column(nullable = false) private String operation;
    @Column(name = "data_source", nullable = false) private String dataSource;
    @Column(nullable = false) private String status;
    @Column(columnDefinition = "TEXT") private String detail;
    @Column(name = "created_at", nullable = false) private Instant createdAt = Instant.now();
    public Long getId() { return id; }
    public void setUserId(Long userId) { this.userId = userId; }
    public void setModuleCode(String moduleCode) { this.moduleCode = moduleCode; }
    public void setOperation(String operation) { this.operation = operation; }
    public void setDataSource(String dataSource) { this.dataSource = dataSource; }
    public void setStatus(String status) { this.status = status; }
    public void setDetail(String detail) { this.detail = detail; }
}