package com.demo.webflux.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Respuesta con datos del producto")
public class ProductResponseDTO {

    @Schema(description = "ID del producto", example = "1")
    private Long id;

    @Schema(description = "Nombre del producto", example = "Laptop Pro 15")
    private String name;

    @Schema(description = "Descripción", example = "Laptop de alto rendimiento")
    private String description;

    @Schema(description = "Precio", example = "1299.99")
    private BigDecimal price;

    @Schema(description = "Stock disponible", example = "10")
    private Integer stock;

    @Schema(description = "Categoría", example = "ELECTRONICS")
    private String category;

    @Schema(description = "Estado activo", example = "true")
    private Boolean active;

    @Schema(description = "Fecha de creación")
    private LocalDateTime createdAt;
}
