package com.example.ms_pedidos360_catalog.controller;

import com.example.ms_pedidos360_catalog.entity.Producto;
import com.example.ms_pedidos360_catalog.repository.ProductoRepository;
import com.example.ms_pedidos360_catalog.service.CatalogoKafkaProducerService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/catalog/productos")
public class CatalogoController {

    @Autowired
    private ProductoRepository productoRepository;

    @Autowired
    private CatalogoKafkaProducerService catalogoKafkaProducerService;

    @GetMapping
    public List<Producto> listarProductos() {
        return productoRepository.findAll();
    }

    @PostMapping
    public Producto crearProducto(@RequestBody Producto producto) {
        Producto guardado = productoRepository.save(producto);
        catalogoKafkaProducerService.publicarEventoCatalogo(
                "PRODUCTO_CREADO",
                guardado.getId(),
                Map.of("nombre", guardado.getNombre(), "stock", guardado.getStock())
        );
        return guardado;
    }

    @PutMapping("/{id}/reducir-stock")
    public ResponseEntity<?> reducirStock(@PathVariable Long id, @RequestParam Integer cantidad) {
        return productoRepository.findById(id).map(producto -> {
            if (producto.getStock() >= cantidad) {
                int nuevoStock = producto.getStock() - cantidad;
                producto.setStock(nuevoStock);
                productoRepository.save(producto);
                catalogoKafkaProducerService.publicarEventoCatalogo(
                        "STOCK_REDUCIDO",
                        producto.getId(),
                        Map.of("cantidadDescontada", cantidad, "stockRestante", nuevoStock)
                );
                return ResponseEntity.ok().body("Stock actualizado");
            } else {
                return ResponseEntity.badRequest().body("Stock insuficiente");
            }
        }).orElse(ResponseEntity.notFound().build());
    }
}