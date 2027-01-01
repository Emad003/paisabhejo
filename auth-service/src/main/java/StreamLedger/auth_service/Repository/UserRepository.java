package StreamLedger.auth_service.Repository;

import StreamLedger.auth_service.entity.User;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User,Long> {
    boolean existsByEmail(String email);
    @Lock(LockModeType.PESSIMISTIC_WRITE)   // counts parallel wrong guesses correctly
    Optional<User> findByEmail(String email);
}
