package com.example.ms_pedidos360_catalog.service;

import com.example.ms_pedidos360_catalog.dto.CatalogoEventoDto;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import java.time.Instant;

@Service
public class CatalogoKafkaProducerService {

    private static final Logger log = LoggerFactory.getLogger(CatalogoKafkaProducerService.class);

    private final KafkaTemplate<String, Object> kafkaTemplate;
    private final String topicoCatalogo;

    public CatalogoKafkaProducerService(
            KafkaTemplate<String, Object> kafkaTemplate,
            @Value("${app.kafka.topicos.catalogo}") String topicoCatalogo
    ) {
        this.kafkaTemplate = kafkaTemplate;
        this.topicoCatalogo = topicoCatalogo;
    }

    public void publicarEventoCatalogo(String evento, Long productoId, Object detalle) {
        CatalogoEventoDto mensaje = new CatalogoEventoDto(evento, productoId, detalle, Instant.now());
        kafkaTemplate.send(topicoCatalogo, String.valueOf(productoId), mensaje)
                .whenComplete((result, ex) -> {
                    if (ex != null) {
                        log.error("Error publicando en Kafka [topico={}, productoId={}]: {}", topicoCatalogo, productoId, ex.getMessage());
                    } else if (result != null) {
                        log.info("Evento de catálogo enviado a Kafka [topico={}, particion={}, offset={}, evento={}]",
                                topicoCatalogo,
                                result.getRecordMetadata().partition(),
                                result.getRecordMetadata().offset(),
                                evento);
                    }
                });
    }
}