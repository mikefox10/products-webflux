package com.demo.webflux.controller;

import com.demo.webflux.model.dto.ApiResponseDTO;
import com.demo.webflux.model.dto.ProductRequestDTO;
import com.demo.webflux.model.dto.ProductResponseDTO;
import com.demo.webflux.service.ProductService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api/v1/products")
@RequiredArgsConstructor
@Tag(name = "Products", description = "API reactiva de gestión de productos con WebFlux")
public class ProductController {

    private final ProductService productService;

    // ─────────────────────────────────────────────────────────
    // GET - Consultas
    // ─────────────────────────────────────────────────────────

    @GetMapping
    @Operation(summary = "Listar todos los productos",
               description = "Retorna un Flux<Product> — respuesta reactiva no bloqueante")
    public Flux<ProductResponseDTO> findAll() {
        return productService.findAll();
    }

    @GetMapping("/active")
    @Operation(summary = "Listar productos activos")
    public Flux<ProductResponseDTO> findAllActive() {
        return productService.findAllActive();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtener producto por ID",
               responses = {
                   @ApiResponse(responseCode = "200", description = "Producto encontrado"),
                   @ApiResponse(responseCode = "404", description = "Producto no encontrado",
                       content = @Content(schema = @Schema(implementation = ApiResponseDTO.class)))
               })
    public Mono<ResponseEntity<ApiResponseDTO<ProductResponseDTO>>> findById(
            @PathVariable @Parameter(description = "ID del producto") Long id) {
        return productService.findById(id)
                .map(product -> ResponseEntity.ok(ApiResponseDTO.ok("Producto encontrado", product)));
    }

    @GetMapping("/category/{category}")
    @Operation(summary = "Buscar por categoría (solo activos)")
    public Flux<ProductResponseDTO> findByCategory(@PathVariable String category) {
        return productService.findByCategory(category);
    }

    @GetMapping("/search")
    @Operation(summary = "Buscar por nombre")
    public Flux<ProductResponseDTO> search(
            @RequestParam @Parameter(description = "Texto a buscar en nombre") String name) {
        return productService.search(name);
    }

    @GetMapping("/low-stock")
    @Operation(summary = "Productos con stock bajo",
               description = "Devuelve productos con stock <= threshold (default: 10)")
    public Flux<ProductResponseDTO> lowStock(
            @RequestParam(defaultValue = "10") int threshold) {
        return productService.findLowStock(threshold);
    }

    // ─────────────────────────────────────────────────────────
    // SSE - Streaming en tiempo real
    // ─────────────────────────────────────────────────────────

    @GetMapping(value = "/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    @Operation(summary = "Stream SSE de eventos de productos",
               description = "Conexión persistente: emite un evento cada vez que se crea/modifica un producto. " +
                             "Abre en browser o con curl: curl -N http://localhost:8080/api/v1/products/stream")
    public Flux<ProductResponseDTO> streamProducts() {
        return productService.getProductStream();
    }

    // ─────────────────────────────────────────────────────────
    // POST / PUT / DELETE
    // ─────────────────────────────────────────────────────────

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Crear producto",
               responses = {
                   @ApiResponse(responseCode = "201", description = "Producto creado"),
                   @ApiResponse(responseCode = "400", description = "Datos inválidos"),
                   @ApiResponse(responseCode = "409", description = "Nombre duplicado")
               })
    public Mono<ResponseEntity<ApiResponseDTO<ProductResponseDTO>>> create(
            @Valid @RequestBody ProductRequestDTO dto) {
        return productService.create(dto)
                .map(created -> ResponseEntity
                        .status(HttpStatus.CREATED)
                        .body(ApiResponseDTO.ok("Producto creado exitosamente", created)));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Actualizar producto completo")
    public Mono<ResponseEntity<ApiResponseDTO<ProductResponseDTO>>> update(
            @PathVariable Long id,
            @Valid @RequestBody ProductRequestDTO dto) {
        return productService.update(id, dto)
                .map(updated -> ResponseEntity.ok(ApiResponseDTO.ok("Producto actualizado", updated)));
    }

    @PatchMapping("/{id}/toggle-active")
    @Operation(summary = "Activar / desactivar producto")
    public Mono<ResponseEntity<ApiResponseDTO<ProductResponseDTO>>> toggleActive(@PathVariable Long id) {
        return productService.toggleActive(id)
                .map(updated -> ResponseEntity.ok(ApiResponseDTO.ok("Estado actualizado", updated)));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Eliminar producto",
               responses = {
                   @ApiResponse(responseCode = "204", description = "Eliminado"),
                   @ApiResponse(responseCode = "404", description = "No encontrado")
               })
    public Mono<ResponseEntity<ApiResponseDTO<Void>>> delete(@PathVariable Long id) {
        return productService.delete(id)
                .then(Mono.just(ResponseEntity
                        .<ApiResponseDTO<Void>>noContent()
                        .build()));
    }
}
