# 🚀 Products WebFlux Demo — Spring Boot 3 + Gradle + Java 17+

## 1. Stack
- Spring Boot 3
- Gradle 8+
- Java 17+
- Swagger 
- R2DBC + H2
---

## 2. Build y ejecucion

### Dar permisos al wrapper de Gradle
```bash
chmod +x gradlew
```

### Descargar dependencias y compilar
```bash
./gradlew dependencies

./gradlew build

./gradlew build --stacktrace
```

### Ejecutar la aplicación
```bash
./gradlew bootRun
```


## Acceder a Swagger UI
Abre en el navegador:
```
http://localhost:8080/swagger-ui.html
```

---
## Prueba SSE (Server-Sent Events) WebFlux

```bash
# Terminal 1: Suscribirse al stream 
curl -N http://localhost:8080/api/v1/products/stream

# Terminal 2: Crear o modificar un producto
curl -X POST http://localhost:8080/api/v1/products \
  -H "Content-Type: application/json" \
  -d '{"name":"SSE Test","price":9.99,"stock":1,"category":"TEST"}'
```


## Mono y Flux

```java
// Mono = 0 o 1 elemento (como Optional pero reactivo)
Mono<Product> findById(Long id)     

// Flux = 0 a N elementos (como List pero reactivo + streaming)
Flux<Product> findAll()             
```

## Operadores reactivos usados en el proyecto

```java
// encadenar operaciones reactivas
productRepository.findById(id)
    .flatMap(product -> productRepository.save(product))

// si el Mono está vacío, lanzar error
.switchIfEmpty(Mono.error(new ProductNotFoundException(id)))

// transformar el elemento (síncrono)
.map(productMapper::toResponseDTO)

// efecto secundario cuando hay éxito (sin modificar el valor)
.doOnSuccess(saved -> eventSink.tryEmitNext(saved))

// then — ignorar el resultado y continuar
productRepository.delete(product).then(Mono.just("ok"))
```

## Sinks en SSE

```java
// Sinks es el "canal" que conecta el service con los clientes SSE
Sinks.Many<ProductResponseDTO> sink =
    Sinks.many().multicast().onBackpressureBuffer();

// Crear un producto → publicar al canal
sink.tryEmitNext(nuevoProducto);

// El controller expone el canal como stream HTTP
@GetMapping(value="/stream", produces=TEXT_EVENT_STREAM_VALUE)
public Flux<ProductResponseDTO> stream() {
    return sink.asFlux(); // envio de eventos a los suscriptores
}
```
