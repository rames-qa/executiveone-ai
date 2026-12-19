package ai.executiveone.core.repo;
import ai.executiveone.core.domain.ModuleRecordEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface ModuleRecordRepository extends JpaRepository<ModuleRecordEntity, Long> { List<ModuleRecordEntity> findByUserIdAndModuleNumberOrderByIdDesc(Long userId, int moduleNumber); }
