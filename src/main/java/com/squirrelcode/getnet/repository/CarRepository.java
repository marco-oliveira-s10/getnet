package com.squirrelcode.getnet.repository;

import com.squirrelcode.getnet.model.Car;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CarRepository extends JpaRepository<Car, Long> {
    boolean existsByLicensePlate(String licensePlate);
}
