package StreamLedger.auth_service.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.Duration;
import java.time.Instant;

@Entity
    @Table(name = "users")
    public class User {

        @Id
        @GeneratedValue(strategy = GenerationType.IDENTITY)
        private Long id;

        private String email;

        private String passwordHash;

        @Enumerated(EnumType.STRING)
        @JdbcTypeCode(SqlTypes.VARCHAR)
        private Role role;

        private int failedAttempts;

        private Instant lockedUntil;

        protected User() {
        }

        public User(String email, String passwordHash) {
            this.email = email;
            this.passwordHash = passwordHash;
            this.role = Role.CUSTOMER;
        }

    public boolean isLocked() {
        return lockedUntil != null && lockedUntil.isAfter(Instant.now());
    }

    public void loginFailed() {
        if (++failedAttempts >= 5) {
            lockedUntil = Instant.now().plus(Duration.ofMinutes(15));
            failedAttempts = 0;
        }
    }

    public void loginSucceeded() {
        failedAttempts = 0;
        lockedUntil = null;
    }
    public void changePassword(String newHash) {
        this.passwordHash = newHash;
    }
        public Long getId() { return id; }
        public String getEmail() { return email; }
        public String getPasswordHash() { return passwordHash; }
        public Role getRole() { return role; }
        public int getFailedAttempts() { return failedAttempts; }
        public Instant getLockedUntil() { return lockedUntil; }
    }

