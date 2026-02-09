package com.squirrelcode.getnet.repository;

import com.squirrelcode.getnet.model.Car;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface CarRepository extends JpaRepository<Car, UUID> {
    boolean existsByLicensePlate(String licensePlate);
}
