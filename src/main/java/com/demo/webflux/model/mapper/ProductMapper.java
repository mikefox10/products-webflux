package com.demo.webflux.model.mapper;

import com.demo.webflux.model.dto.ProductRequestDTO;
import com.demo.webflux.model.dto.ProductResponseDTO;
import com.demo.webflux.model.entity.Product;
import org.mapstruct.*;

@Mapper(
    componentModel = "spring",
    nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE
)
public interface ProductMapper {

    ProductResponseDTO toResponseDTO(Product product);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    Product toEntity(ProductRequestDTO dto);

    /**
     * Actualización parcial: solo sobreescribe campos no nulos del DTO
     */
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    void updateEntityFromDTO(ProductRequestDTO dto, @MappingTarget Product product);
}
