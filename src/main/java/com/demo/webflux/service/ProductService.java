package com.demo.webflux.service;

import com.demo.webflux.exception.DuplicateProductException;
import com.demo.webflux.exception.ProductNotFoundException;
import com.demo.webflux.model.dto.ProductRequestDTO;
import com.demo.webflux.model.dto.ProductResponseDTO;
import com.demo.webflux.model.entity.Product;
import com.demo.webflux.model.mapper.ProductMapper;
import com.demo.webflux.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.core.publisher.Sinks;

import java.time.LocalDateTime;

@Slf4j
@Service
@RequiredArgsConstructor
public class ProductService {

    private final ProductRepository productRepository;
    private final ProductMapper productMapper;

    /**
     * Sink para streaming SSE: emite eventos a todos los suscriptores en tiempo real.
     * multicast() permite múltiples suscriptores; onBackpressureBuffer() evita pérdida de eventos.
     */
    private final Sinks.Many<ProductResponseDTO> productEventSink =
            Sinks.many().multicast().onBackpressureBuffer();

    // ─────────────────────────────────────────────────────────
    // CRUD
    // ─────────────────────────────────────────────────────────

    public Flux<ProductResponseDTO> findAll() {
        log.debug("Obteniendo todos los productos");
        return productRepository.findAll()
                .map(productMapper::toResponseDTO);
    }

    public Flux<ProductResponseDTO> findAllActive() {
        return productRepository.findByActiveTrue()
                .map(productMapper::toResponseDTO);
    }

    public Mono<ProductResponseDTO> findById(Long id) {
        return productRepository.findById(id)
                .map(productMapper::toResponseDTO)
                .switchIfEmpty(Mono.error(new ProductNotFoundException(id)));
    }

    public Flux<ProductResponseDTO> findByCategory(String category) {
        return productRepository.findByCategoryAndActiveTrue(category)
                .map(productMapper::toResponseDTO);
    }

    public Flux<ProductResponseDTO> search(String name) {
        return productRepository.findByNameContainingIgnoreCase(name)
                .map(productMapper::toResponseDTO);
    }

    public Flux<ProductResponseDTO> findLowStock(int threshold) {
        return productRepository.findLowStockProducts(threshold)
                .map(productMapper::toResponseDTO);
    }

    @Transactional
    public Mono<ProductResponseDTO> create(ProductRequestDTO dto) {
        return productRepository.existsByNameIgnoreCase(dto.getName())
                .flatMap(exists -> {
                    if (exists) {
                        return Mono.error(new DuplicateProductException(dto.getName()));
                    }
                    Product product = productMapper.toEntity(dto);
                    product.setCreatedAt(LocalDateTime.now());
                    return productRepository.save(product);
                })
                .map(productMapper::toResponseDTO)
                .doOnSuccess(saved -> {
                    log.debug("Producto creado: {}", saved.getId());
                    // Emite el evento al stream SSE
                    productEventSink.tryEmitNext(saved);
                });
    }

    @Transactional
    public Mono<ProductResponseDTO> update(Long id, ProductRequestDTO dto) {
        return productRepository.findById(id)
                .switchIfEmpty(Mono.error(new ProductNotFoundException(id)))
                .flatMap(existing -> {
                    // Validar duplicado de nombre (excluyendo el producto actual)
                    return productRepository.existsByNameIgnoreCase(dto.getName())
                            .flatMap(nameExists -> {
                                if (nameExists && !existing.getName().equalsIgnoreCase(dto.getName())) {
                                    return Mono.error(new DuplicateProductException(dto.getName()));
                                }
                                productMapper.updateEntityFromDTO(dto, existing);
                                return productRepository.save(existing);
                            });
                })
                .map(productMapper::toResponseDTO)
                .doOnSuccess(updated -> {
                    log.debug("Producto actualizado: {}", updated.getId());
                    productEventSink.tryEmitNext(updated);
                });
    }

    @Transactional
    public Mono<Void> delete(Long id) {
        return productRepository.findById(id)
                .switchIfEmpty(Mono.error(new ProductNotFoundException(id)))
                .flatMap(productRepository::delete)
                .doOnSuccess(v -> log.debug("Producto eliminado: {}", id));
    }

    @Transactional
    public Mono<ProductResponseDTO> toggleActive(Long id) {
        return productRepository.findById(id)
                .switchIfEmpty(Mono.error(new ProductNotFoundException(id)))
                .flatMap(product -> {
                    product.setActive(!product.getActive());
                    return productRepository.save(product);
                })
                .map(productMapper::toResponseDTO);
    }

    // ─────────────────────────────────────────────────────────
    // SSE - Server-Sent Events stream
    // ─────────────────────────────────────────────────────────

    /**
     * Expone el Flux del Sink para que el controller lo sirva como SSE.
     * Cualquier cliente suscrito recibirá eventos en tiempo real cada vez
     * que se cree o modifique un producto.
     */
    public Flux<ProductResponseDTO> getProductStream() {
        return productEventSink.asFlux();
    }
}
