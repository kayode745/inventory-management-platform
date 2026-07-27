package uk.lset.controller;

import jakarta.validation.Valid;
import net.logstash.logback.argument.StructuredArguments;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import uk.lset.model.Product;
import uk.lset.request.ProductRequest;
import uk.lset.response.ProductResponse;
import uk.lset.service.ProductService;

@RestController
public class ProductController {

    @Autowired
    private ProductService productService;

    private static final Logger logger = LoggerFactory.getLogger(ProductController.class);

    @GetMapping("/product/{id}")
    public ResponseEntity<ProductResponse> findById(@PathVariable("id") String id) {
        logger.info("Fetching product: {}", StructuredArguments.keyValue("id", id));
        return ResponseEntity.ok(ProductResponse.from(productService.findById(id)));
    }

    @GetMapping("/ping")
    public String ping() {
        return "success";
    }

    @PostMapping(path = "/product/add", consumes = "application/json", produces = "application/json")
    public ResponseEntity<ProductResponse> addProduct(@Valid @RequestBody ProductRequest productRequest) {
        Product product = new Product();
        product.setName(productRequest.getName());
        product.setDescription(productRequest.getDescription());
        product.setSize(productRequest.getSize());
        product.setPrice(productRequest.getPrice());
        logger.info("Creating product: {}", StructuredArguments.keyValue("name", productRequest.getName()));

        Product saved = productService.addProduct(product);
        return ResponseEntity.status(HttpStatus.CREATED).body(ProductResponse.from(saved));
    }

    @PutMapping(path = "/product/update", consumes = "application/json", produces = "application/json")
    public ResponseEntity<ProductResponse> updateProduct(@Valid @RequestBody ProductRequest productRequest) {
        Product product = productService.findById(productRequest.getId());
        product.setName(productRequest.getName());
        product.setDescription(productRequest.getDescription());
        product.setSize(productRequest.getSize());
        product.setPrice(productRequest.getPrice());
        logger.info("Updating product: {}", StructuredArguments.keyValue("id", productRequest.getId()));

        return ResponseEntity.ok(ProductResponse.from(productService.updateProduct(product)));
    }
}
