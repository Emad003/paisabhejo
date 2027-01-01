package StreamLedger.customer_service.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.LocalDate;

@Entity
@Table(name = "customers")
public class Customer {

    public enum KycStatus { PENDING, VERIFIED, REJECTED }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private Long userId;
    private String fullName;
    private String phone;
    private LocalDate dateOfBirth;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    private KycStatus kycStatus;

    protected Customer() { }

    public Customer(Long userId, String fullName, String phone, LocalDate dateOfBirth) {
        this.userId = userId;
        this.fullName = fullName;
        this.phone = phone;
        this.dateOfBirth = dateOfBirth;
        this.kycStatus = KycStatus.PENDING;
    }

    public void decideKyc(KycStatus decision) {
        if (kycStatus != KycStatus.PENDING || decision == KycStatus.PENDING) {
            throw new IllegalStateException("Invalid KYC change");
        }
        this.kycStatus = decision;
    }

    public void changePhone(String phone) {
        this.phone = phone;
    }

    public Long getUserId() { return userId; }

    public Long getId() { return id; }
    public String getFullName() { return fullName; }
    public String getPhone() { return phone; }
    public LocalDate getDateOfBirth() { return dateOfBirth; }
    public KycStatus getKycStatus() { return kycStatus; }
}
