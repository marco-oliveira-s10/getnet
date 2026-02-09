package com.squirrelcode.getnet.dto;

import com.squirrelcode.getnet.model.Car;

import java.math.BigDecimal;

public record CarResponseDTO(
        Long id,
        String brand,
        String model,
        Integer year,
        String color,
        String licensePlate,
        BigDecimal price
) {
    public static CarResponseDTO fromEntity(Car car) {
        return new CarResponseDTO(
                car.getId(),
                car.getBrand(),
                car.getModel(),
                car.getYear(),
                car.getColor(),
                car.getLicensePlate(),
                car.getPrice()
        );
    }
}
