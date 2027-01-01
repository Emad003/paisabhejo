package StreamLedger.account_service.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

@Entity
@Table(name = "accounts")
public class Account {

    public enum Type { SAVINGS, CURRENT, SYSTEM }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String accountNumber;
    private Long userId;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    private Type type;

    private BigDecimal balance = BigDecimal.ZERO;

    protected Account() { }

    public Account(String accountNumber, Long userId, Type type) {
        this.accountNumber = accountNumber;
        this.userId = userId;
        this.type = type;
    }

    public Long getId() { return id; }
    public Long getUserId() { return userId; }

    public void apply(BigDecimal amount) {
        BigDecimal result = balance.add(amount);
        if (type != Type.SYSTEM && result.signum() < 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Insufficient balance");
        }
        balance = result;
    }
    public String getAccountNumber() { return accountNumber; }
    public Type getType() { return type; }
    public BigDecimal getBalance() { return balance; }
}