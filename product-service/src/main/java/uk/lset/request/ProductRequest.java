package uk.lset.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ProductRequest {
    private String id;

    @NotBlank(message = "name is required")
    private String name;

    private String description;

    @PositiveOrZero(message = "size must be zero or greater")
    private double size;

    @Positive(message = "price must be greater than 0")
    private double price;
}
