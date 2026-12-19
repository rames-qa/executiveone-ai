package ai.executiveone.core.repo;
import ai.executiveone.core.domain.AuditLogEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface AuditLogRepository extends JpaRepository<AuditLogEntity, Long> { List<AuditLogEntity> findTop100ByOrderByIdDesc(); }
