package com.squirrelcode.getnet.service;

import com.squirrelcode.getnet.dto.CarRequestDTO;
import com.squirrelcode.getnet.dto.CarResponseDTO;
import com.squirrelcode.getnet.exception.ResourceNotFoundException;
import com.squirrelcode.getnet.model.Car;
import com.squirrelcode.getnet.repository.CarRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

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
    public CarResponseDTO findById(Long id) {
        Car car = carRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Car not found with id: " + id));
        return CarResponseDTO.fromEntity(car);
    }

    @Transactional
    public CarResponseDTO create(CarRequestDTO request) {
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
    public CarResponseDTO update(Long id, CarRequestDTO request) {
        Car car = carRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Car not found with id: " + id));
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
    public void delete(Long id) {
        Car car = carRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Car not found with id: " + id));
        carRepository.delete(car);
    }
}
