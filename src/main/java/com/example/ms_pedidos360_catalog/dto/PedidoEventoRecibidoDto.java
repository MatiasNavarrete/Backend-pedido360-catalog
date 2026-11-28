package com.example.ms_pedidos360_catalog.dto;

import java.time.Instant;

/** Cubre los dos formatos que llegan a pedidos-eventos: el del BFF y el de Orders. */
public record PedidoEventoRecibidoDto(
        String evento,
        String origen,
        Object payload,
        Long pedidoId,
        Long productoId,
        Integer cantidad,
        String estado,
        Instant timestamp
) {}
