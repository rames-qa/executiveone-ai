package ai.executiveone.core.domain;
import jakarta.persistence.*;
import java.time.Instant;
@Entity @Table(name = "module_records")
public class ModuleRecordEntity {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @Column(name = "user_id", nullable = false) private Long userId;
    @Column(name = "module_number", nullable = false) private int moduleNumber;
    @Column(name = "record_type", nullable = false) private String recordType;
    @Column(nullable = false) private String title;
    @Column(name = "payload_json", nullable = false, columnDefinition = "TEXT") private String payloadJson;
    @Column(name = "data_source", nullable = false) private String dataSource = "POSTGRESQL_LIVE";
    @Column(name = "created_at", nullable = false) private Instant createdAt = Instant.now();
    public Long getId() { return id; }
    public int getModuleNumber() { return moduleNumber; }
    public void setUserId(Long userId) { this.userId = userId; }
    public void setModuleNumber(int moduleNumber) { this.moduleNumber = moduleNumber; }
    public void setRecordType(String recordType) { this.recordType = recordType; }
    public void setTitle(String title) { this.title = title; }
    public void setPayloadJson(String payloadJson) { this.payloadJson = payloadJson; }
    public void setDataSource(String dataSource) { this.dataSource = dataSource; }
}