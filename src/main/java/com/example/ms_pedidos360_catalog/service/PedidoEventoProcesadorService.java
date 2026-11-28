package com.example.ms_pedidos360_catalog.service;

import com.example.ms_pedidos360_catalog.dto.PedidoEventoRecibidoDto;
import com.example.ms_pedidos360_catalog.repository.ProductoRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
public class PedidoEventoProcesadorService {

    private static final Logger log = LoggerFactory.getLogger(PedidoEventoProcesadorService.class);
    private static final int UMBRAL_STOCK_BAJO = 5;

    private final ProductoRepository productoRepository;
    private final CatalogoKafkaProducerService catalogoKafkaProducerService;

    public PedidoEventoProcesadorService(ProductoRepository productoRepository,
                                         CatalogoKafkaProducerService catalogoKafkaProducerService) {
        this.productoRepository = productoRepository;
        this.catalogoKafkaProducerService = catalogoKafkaProducerService;
    }

    public void procesar(PedidoEventoRecibidoDto evento) {
        if (evento == null || evento.evento() == null || evento.evento().isBlank()) {
            throw new IllegalArgumentException("Evento de pedido inválido: sin tipo de evento");
        }
        switch (evento.evento()) {
            case "PEDIDO_CREADO" -> verificarStock(evento);
            case "ESTADO_ACTUALIZADO" ->
                    log.info("Pedido {} cambió a estado {}", evento.pedidoId(), evento.estado());
            default -> log.info("Evento '{}' (origen={}) registrado sin acción en catálogo",
                    evento.evento(), evento.origen());
        }
    }

    private void verificarStock(PedidoEventoRecibidoDto evento) {
        if (evento.pedidoId() == null || evento.productoId() == null
                || evento.cantidad() == null || evento.cantidad() <= 0) {
            throw new IllegalArgumentException("PEDIDO_CREADO inválido: faltan pedidoId, productoId o cantidad");
        }
        productoRepository.findById(evento.productoId()).ifPresentOrElse(producto -> {
            int stock = producto.getStock() == null ? 0 : producto.getStock();
            if (stock - evento.cantidad() < UMBRAL_STOCK_BAJO) {
                log.warn("Stock bajo para producto {}: stock={}, solicitado={}",
                        producto.getId(), stock, evento.cantidad());
                catalogoKafkaProducerService.publicarEventoCatalogo(
                        "ALERTA_STOCK_BAJO",
                        producto.getId(),
                        Map.of("stockActual", stock,
                                "cantidadSolicitada", evento.cantidad(),
                                "pedidoId", evento.pedidoId()));
            } else {
                log.info("Stock suficiente para pedido {} (producto {}, stock {})",
                        evento.pedidoId(), producto.getId(), stock);
            }
        }, () -> log.warn("Pedido {} referencia el producto {}, que no existe en el catálogo",
                evento.pedidoId(), evento.productoId()));
    }
}
