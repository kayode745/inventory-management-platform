package uk.lset.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;
import uk.lset.exception.ProductLookupException;
import uk.lset.exception.UserNotFoundException;
import uk.lset.model.User;
import uk.lset.repository.UserRepository;
import uk.lset.response.ProductResponse;

@Service
public class UserService {

    private static final Logger logger = LoggerFactory.getLogger(UserService.class);

    private final UserRepository userRepository;
    private final RestTemplate restTemplate;

    @Value("${product-service.url:http://product-service:8000}")
    private String productServiceUrl;

    public UserService(RestTemplate restTemplate, UserRepository userRepository) {
        this.restTemplate = restTemplate;
        this.userRepository = userRepository;
    }

    public User findById(String id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new UserNotFoundException("No user found with id " + id));
    }

    public User addUser(User user) {
        return userRepository.save(user);
    }

    public User updateUser(User user) {
        return userRepository.save(user);
    }

    /**
     * Calls product-service directly by its Kubernetes Service DNS name
     * (no service registry involved — this platform relies on K8s-native
     * discovery rather than a client-side registry like Eureka).
     */
    public ProductResponse getProduct(String id) {
        String url = productServiceUrl + "/product/{id}";
        try {
            return restTemplate.getForObject(url, ProductResponse.class, id);
        } catch (RestClientException e) {
            logger.error("Failed to reach product-service for productId={}: {}", id, e.getMessage());
            throw new ProductLookupException("Could not retrieve product " + id + " — product-service is unavailable", e);
        }
    }
}
