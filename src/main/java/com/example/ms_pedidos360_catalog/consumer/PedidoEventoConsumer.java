package com.example.ms_pedidos360_catalog.consumer;

import com.example.ms_pedidos360_catalog.dto.PedidoEventoRecibidoDto;
import com.example.ms_pedidos360_catalog.service.PedidoEventoProcesadorService;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class PedidoEventoConsumer {

    private static final Logger log = LoggerFactory.getLogger(PedidoEventoConsumer.class);

    private final PedidoEventoProcesadorService procesador;

    public PedidoEventoConsumer(PedidoEventoProcesadorService procesador) {
        this.procesador = procesador;
    }

    @KafkaListener(topics = "${app.kafka.topicos.pedidos}", groupId = "${app.kafka.consumer.group-id}")
    public void consumir(ConsumerRecord<String, PedidoEventoRecibidoDto> record) {
        log.info("Evento de pedido recibido [topico={}, particion={}, offset={}, clave={}]",
                record.topic(), record.partition(), record.offset(), record.key());
        procesador.procesar(record.value());
    }
}
