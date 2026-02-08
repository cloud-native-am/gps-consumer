package com.musabeli.gps_consumer.dto;


import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CoordenadaDTO implements Serializable {
    private String patente;
    private BigDecimal latitud;
    private BigDecimal longitud;
    private LocalDateTime fecha;
}
