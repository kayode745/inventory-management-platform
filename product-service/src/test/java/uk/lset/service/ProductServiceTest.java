package uk.lset.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import uk.lset.exception.ProductNotFoundException;
import uk.lset.model.Product;
import uk.lset.repository.ProductRepository;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

    @Mock
    private ProductRepository productRepository;

    @InjectMocks
    private ProductService productService;

    @Test
    void findById_returnsProduct_whenFound() {
        Product product = new Product();
        product.setId("abc-123");
        product.setName("Steel Shelving Unit");
        when(productRepository.findById("abc-123")).thenReturn(Optional.of(product));

        Product result = productService.findById("abc-123");

        assertEquals("Steel Shelving Unit", result.getName());
    }

    @Test
    void findById_throwsNotFoundException_whenMissing() {
        when(productRepository.findById("missing")).thenReturn(Optional.empty());

        assertThrows(ProductNotFoundException.class, () -> productService.findById("missing"));
    }

    @Test
    void addProduct_persistsProduct() {
        Product product = new Product();
        product.setName("Pallet Jack");
        when(productRepository.save(product)).thenReturn(product);

        Product result = productService.addProduct(product);

        assertEquals("Pallet Jack", result.getName());
        verify(productRepository).save(product);
    }
}
