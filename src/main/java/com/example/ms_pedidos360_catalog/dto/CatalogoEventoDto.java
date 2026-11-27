package com.example.ms_pedidos360_catalog.dto;

import java.time.Instant;

public record CatalogoEventoDto(
        String evento,
        Long productoId,
        Object detalle,
        Instant timestamp
) {}