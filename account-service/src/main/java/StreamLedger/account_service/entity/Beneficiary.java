package StreamLedger.account_service.entity;


import jakarta.persistence.*;

@Entity
@Table(name = "beneficiaries")
public class Beneficiary {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private Long userId;
    private String nickname;
    private String accountNumber;

    protected Beneficiary() { }
    public Beneficiary(Long userId, String nickname, String accountNumber) {
        this.userId = userId;
        this.nickname = nickname;
        this.accountNumber = accountNumber;
    }

    public Long getId() { return id; }
    public String getNickname() { return nickname; }
    public String getAccountNumber() { return accountNumber; }
}