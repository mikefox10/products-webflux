package com.demo.webflux.repository;

import com.demo.webflux.model.entity.Product;
import org.springframework.data.r2dbc.repository.Query;
import org.springframework.data.r2dbc.repository.R2dbcRepository;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Repository
public interface ProductRepository extends R2dbcRepository<Product, Long> {

    // Buscar por categoría
    Flux<Product> findByCategory(String category);

    // Solo productos activos
    Flux<Product> findByActiveTrue();

    // Buscar por nombre (contiene, case-insensitive)
    @Query("SELECT * FROM products WHERE LOWER(name) LIKE LOWER(CONCAT('%', :name, '%'))")
    Flux<Product> findByNameContainingIgnoreCase(String name);

    // Productos con stock bajo
    @Query("SELECT * FROM products WHERE stock <= :threshold AND active = TRUE ORDER BY stock ASC")
    Flux<Product> findLowStockProducts(int threshold);

    // Verificar si existe por nombre (para validación de duplicados)
    Mono<Boolean> existsByNameIgnoreCase(String name);

    // Productos por categoría y activos
    Flux<Product> findByCategoryAndActiveTrue(String category);
}
