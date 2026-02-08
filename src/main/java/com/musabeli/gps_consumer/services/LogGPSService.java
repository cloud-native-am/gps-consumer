package com.musabeli.gps_consumer.services;

import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.musabeli.gps_consumer.dto.CoordenadaDTO;
import com.musabeli.gps_consumer.entities.LogGPS;
import com.musabeli.gps_consumer.repositories.LogGPSRepository;

import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class LogGPSService {

    @Autowired
    private LogGPSRepository logRepository;

    @RabbitListener(queues = "${rabbitmq.queue.name}")

    public void consumeGPSCoordenada(CoordenadaDTO coordenada) {
        log.info("========================================");
        log.info("MENSAJE RECIBIDO DE RABBITMQ");
        log.info("Patente: {}", coordenada.getPatente());
        log.info("Coordenadas: ({}, {})", coordenada.getLatitud(), coordenada.getLongitud());
        log.info("Fecha GPS: {}", coordenada.getFecha());
        log.info("========================================");

        try {
            LogGPS logGPS = new LogGPS();
            logGPS.setPatente(coordenada.getPatente());
            logGPS.setLatitud(coordenada.getLatitud());
            logGPS.setLongitud(coordenada.getLongitud());
            logGPS.setFecha(coordenada.getFecha());

            LogGPS saved = logRepository.save(logGPS);

            log.info("COORDENADA GUARDADA EN ORACLE BD ");
            log.info("ID en BD: {}", saved.getId());
            log.info("========================================");

        } catch (Exception e) {
            log.error("ERROR AL GUARDAR EN ORACLE: {}", e.getMessage(), e);
        }
    }

}
