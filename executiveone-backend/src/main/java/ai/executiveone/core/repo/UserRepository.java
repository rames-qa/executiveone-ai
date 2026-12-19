package ai.executiveone.core.repo;
import ai.executiveone.core.domain.UserEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
public interface UserRepository extends JpaRepository<UserEntity, Long> { Optional<UserEntity> findByEmail(String email); }
