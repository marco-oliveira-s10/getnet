package com.squirrelcode.getnet.service;

import com.squirrelcode.getnet.dto.CarRequestDTO;
import com.squirrelcode.getnet.dto.CarResponseDTO;
import com.squirrelcode.getnet.exception.DuplicateResourceException;
import com.squirrelcode.getnet.exception.ResourceNotFoundException;
import com.squirrelcode.getnet.model.Car;
import com.squirrelcode.getnet.repository.CarRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class CarService {

    private final CarRepository carRepository;

    public CarService(CarRepository carRepository) {
        this.carRepository = carRepository;
    }

    @Transactional(readOnly = true)
    public Page<CarResponseDTO> findAll(Pageable pageable) {
        return carRepository.findAll(pageable).map(CarResponseDTO::fromEntity);
    }

    @Transactional(readOnly = true)
    public CarResponseDTO findById(UUID id) {
        Car car = carRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Car not found with id: " + id));
        return CarResponseDTO.fromEntity(car);
    }

    @Transactional
    public CarResponseDTO create(CarRequestDTO request) {
        if (carRepository.existsByLicensePlate(request.licensePlate())) {
            throw new DuplicateResourceException("License plate already exists: " + request.licensePlate());
        }
        Car car = new Car(
                request.brand(),
                request.model(),
                request.year(),
                request.color(),
                request.licensePlate(),
                request.price()
        );
        Car saved = carRepository.save(car);
        return CarResponseDTO.fromEntity(saved);
    }

    @Transactional
    public CarResponseDTO update(UUID id, CarRequestDTO request) {
        Car car = carRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Car not found with id: " + id));
        if (!car.getLicensePlate().equals(request.licensePlate())
                && carRepository.existsByLicensePlate(request.licensePlate())) {
            throw new DuplicateResourceException("License plate already exists: " + request.licensePlate());
        }
        car.setBrand(request.brand());
        car.setModel(request.model());
        car.setYear(request.year());
        car.setColor(request.color());
        car.setLicensePlate(request.licensePlate());
        car.setPrice(request.price());
        Car updated = carRepository.save(car);
        return CarResponseDTO.fromEntity(updated);
    }

    @Transactional
    public void delete(UUID id) {
        Car car = carRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Car not found with id: " + id));
        carRepository.delete(car);
    }
}
