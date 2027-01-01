package StreamLedger.account_service;


import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import StreamLedger.account_service.service.OutboxPublisher;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:mysql://localhost:3306/StreamLedger_accountDb_test?createDatabaseIfNotExist=true",
        "eureka.client.enabled=false",
        "app.jwt-secret=${JWT_SECRET}"
})
@AutoConfigureMockMvc
class AccountSecurityTest {

    @Autowired MockMvc mvc;
    @MockitoBean OutboxPublisher publisher;

    private final SimpleGrantedAuthority customer = new SimpleGrantedAuthority("ROLE_CUSTOMER");

    @Test
    void noTokenIsRejected() throws Exception {
        mvc.perform(get("/api/accounts"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void customerCannotDeposit() throws Exception {
        mvc.perform(post("/api/accounts/deposit")
                        .with(jwt().authorities(customer))
                        .header("Idempotency-Key", UUID.randomUUID())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"to":"123456789012","amount":500}
                                """))
                .andExpect(status().isForbidden());
    }

    @Test
    void customerCannotOpenAccounts() throws Exception {
        mvc.perform(post("/api/accounts/admin?userId=1&type=SAVINGS")
                        .with(jwt().authorities(customer)))
                .andExpect(status().isForbidden());
    }

    @Test
    void customerCannotSeeSomeoneElsesHistory() throws Exception {
        mvc.perform(get("/api/accounts/000000000000/transactions")
                        .with(jwt().jwt(j -> j.subject("999999999")).authorities(customer)))
                .andExpect(status().isNotFound());
    }
}