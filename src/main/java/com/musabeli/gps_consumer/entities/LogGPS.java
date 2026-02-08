package com.musabeli.gps_consumer.entities;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "LOG_GPS")
public class LogGPS {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false, length = 10)
    private String patente;
    
    @Column(precision = 10, scale = 6)
    private BigDecimal latitud;
    
    @Column(precision = 10, scale = 6)
    private BigDecimal longitud;
    
    @Column(nullable = false)
    private LocalDateTime fecha;
    

}
