package uk.lset.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;
import uk.lset.exception.ProductLookupException;
import uk.lset.exception.UserNotFoundException;
import uk.lset.model.User;
import uk.lset.repository.UserRepository;
import uk.lset.response.ProductResponse;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private RestTemplate restTemplate;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private UserService userService;

    @Test
    void findById_returnsUser_whenFound() {
        User user = new User();
        user.setId("u-1");
        user.setFirstName("Ada");
        when(userRepository.findById("u-1")).thenReturn(Optional.of(user));

        User result = userService.findById("u-1");

        assertEquals("Ada", result.getFirstName());
    }

    @Test
    void findById_throwsNotFoundException_whenMissing() {
        when(userRepository.findById("missing")).thenReturn(Optional.empty());

        assertThrows(UserNotFoundException.class, () -> userService.findById("missing"));
    }

    @Test
    void getProduct_returnsProduct_onSuccessfulCall() {
        ProductResponse product = new ProductResponse("p-1", "Pallet Jack", "Heavy duty", 1.2, 249.99);
        when(restTemplate.getForObject(any(String.class), eq(ProductResponse.class), eq("p-1")))
                .thenReturn(product);

        ProductResponse result = userService.getProduct("p-1");

        assertEquals("Pallet Jack", result.getName());
        assertEquals(249.99, result.getPrice());
    }

    @Test
    void getProduct_throwsProductLookupException_whenDownstreamCallFails() {
        when(restTemplate.getForObject(any(String.class), eq(ProductResponse.class), eq("p-1")))
                .thenThrow(new RestClientException("connection refused"));

        assertThrows(ProductLookupException.class, () -> userService.getProduct("p-1"));
    }
}
