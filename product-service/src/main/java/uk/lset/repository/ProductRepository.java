package uk.lset.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import uk.lset.model.Product;

@Repository
public interface ProductRepository extends JpaRepository<Product, String> {
}
