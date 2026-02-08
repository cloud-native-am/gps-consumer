package com.musabeli.gps_consumer.repositories;

import org.springframework.data.jpa.repository.JpaRepository;

import com.musabeli.gps_consumer.entities.LogGPS;

public interface LogGPSRepository extends JpaRepository<LogGPS, Long> {

}
