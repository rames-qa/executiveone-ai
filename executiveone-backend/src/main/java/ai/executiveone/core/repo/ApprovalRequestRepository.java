package ai.executiveone.core.repo;
import ai.executiveone.core.domain.ApprovalRequestEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface ApprovalRequestRepository extends JpaRepository<ApprovalRequestEntity, Long> { List<ApprovalRequestEntity> findByUserIdOrderByIdDesc(Long userId); }
