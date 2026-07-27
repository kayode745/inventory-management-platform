package uk.lset.model;

import org.hibernate.annotations.UuidGenerator;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "products")
@Getter
@Setter
@NoArgsConstructor
public class Product {
    @Id
    @UuidGenerator
    @Column(name = "product_id")
    private String id;

    private String name;

    private String description;

    /** Package/unit size, e.g. weight or volume depending on product type. */
    private double size;

    private double price;
}
