package StreamLedger.account_service.client;

import org.springframework.cloud.client.ServiceInstance;
import org.springframework.cloud.client.loadbalancer.LoadBalancerClient;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.server.ResponseStatusException;

@Component
public class CustomerClient {

    private record CustomerResponse(String kycStatus) { }

    private final LoadBalancerClient loadBalancer;
    private final RestClient rest = RestClient.create();

    public CustomerClient(LoadBalancerClient loadBalancer) {
        this.loadBalancer = loadBalancer;
    }

    public void requireVerified(Long userId, String token) {
        ServiceInstance instance = loadBalancer.choose("customer-service");
        if (instance == null) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE);
        }
        try {
            RestClient.RequestHeadersSpec<?> request = rest.get()
                    .uri(instance.getUri() + "/api/customers/admin/user/" + userId);
            request.header("Authorization", "Bearer " + token);

            CustomerResponse customer = request.retrieve().body(CustomerResponse.class);
            if (customer != null && "VERIFIED".equals(customer.kycStatus())) return;
        } catch (HttpClientErrorException.NotFound e) {
            // no profile, so not verified
        }
        throw new ResponseStatusException(HttpStatus.FORBIDDEN, "KYC not verified");
    }
}