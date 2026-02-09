package com.squirrelcode.getnet.service;

import com.squirrelcode.getnet.dto.CarRequestDTO;
import com.squirrelcode.getnet.dto.CarResponseDTO;
import com.squirrelcode.getnet.exception.DuplicateResourceException;
import com.squirrelcode.getnet.exception.ResourceNotFoundException;
import com.squirrelcode.getnet.model.Car;
import com.squirrelcode.getnet.repository.CarRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CarServiceTest {

    @Mock
    private CarRepository carRepository;

    @InjectMocks
    private CarService carService;

    private Car car;
    private UUID carId;
    private CarRequestDTO requestDTO;

    @BeforeEach
    void setUp() {
        carId = UUID.randomUUID();
        car = new Car("Toyota", "Corolla", 2023, "White", "ABC-1234", new BigDecimal("95000.00"));
        car.setId(carId);
        requestDTO = new CarRequestDTO("Toyota", "Corolla", 2023, "White", "ABC-1234", new BigDecimal("95000.00"));
    }

    @Test
    void findAll_returnsPage() {
        Pageable pageable = PageRequest.of(0, 10);
        Page<Car> carPage = new PageImpl<>(List.of(car), pageable, 1);
        when(carRepository.findAll(pageable)).thenReturn(carPage);

        Page<CarResponseDTO> result = carService.findAll(pageable);

        assertThat(result.getContent()).hasSize(1);
        assertThat(result.getContent().get(0).brand()).isEqualTo("Toyota");
        verify(carRepository).findAll(pageable);
    }

    @Test
    void findById_found() {
        when(carRepository.findById(carId)).thenReturn(Optional.of(car));

        CarResponseDTO result = carService.findById(carId);

        assertThat(result.id()).isEqualTo(carId);
        assertThat(result.brand()).isEqualTo("Toyota");
        assertThat(result.model()).isEqualTo("Corolla");
        assertThat(result.licensePlate()).isEqualTo("ABC-1234");
        verify(carRepository).findById(carId);
    }

    @Test
    void findById_notFound() {
        when(carRepository.findById(carId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> carService.findById(carId))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Car not found with id: " + carId);
    }

    @Test
    void create_success() {
        when(carRepository.existsByLicensePlate("ABC-1234")).thenReturn(false);
        when(carRepository.save(any(Car.class))).thenReturn(car);

        CarResponseDTO result = carService.create(requestDTO);

        assertThat(result.brand()).isEqualTo("Toyota");
        assertThat(result.licensePlate()).isEqualTo("ABC-1234");
        verify(carRepository).existsByLicensePlate("ABC-1234");
        verify(carRepository).save(any(Car.class));
    }

    @Test
    void create_duplicatePlate() {
        when(carRepository.existsByLicensePlate("ABC-1234")).thenReturn(true);

        assertThatThrownBy(() -> carService.create(requestDTO))
                .isInstanceOf(DuplicateResourceException.class)
                .hasMessageContaining("License plate already exists: ABC-1234");

        verify(carRepository, never()).save(any());
    }

    @Test
    void update_success() {
        CarRequestDTO updateRequest = new CarRequestDTO("Honda", "Civic", 2024, "Black", "XYZ-9999", new BigDecimal("120000.00"));
        when(carRepository.findById(carId)).thenReturn(Optional.of(car));
        when(carRepository.existsByLicensePlate("XYZ-9999")).thenReturn(false);
        when(carRepository.save(any(Car.class))).thenAnswer(invocation -> invocation.getArgument(0));

        CarResponseDTO result = carService.update(carId, updateRequest);

        assertThat(result.brand()).isEqualTo("Honda");
        assertThat(result.model()).isEqualTo("Civic");
        assertThat(result.licensePlate()).isEqualTo("XYZ-9999");
        verify(carRepository).save(any(Car.class));
    }

    @Test
    void update_notFound() {
        when(carRepository.findById(carId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> carService.update(carId, requestDTO))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Car not found with id: " + carId);

        verify(carRepository, never()).save(any());
    }

    @Test
    void update_duplicatePlate() {
        CarRequestDTO updateRequest = new CarRequestDTO("Toyota", "Corolla", 2023, "White", "XYZ-9999", new BigDecimal("95000.00"));
        when(carRepository.findById(carId)).thenReturn(Optional.of(car));
        when(carRepository.existsByLicensePlate("XYZ-9999")).thenReturn(true);

        assertThatThrownBy(() -> carService.update(carId, updateRequest))
                .isInstanceOf(DuplicateResourceException.class)
                .hasMessageContaining("License plate already exists: XYZ-9999");

        verify(carRepository, never()).save(any());
    }

    @Test
    void update_samePlate() {
        when(carRepository.findById(carId)).thenReturn(Optional.of(car));
        when(carRepository.save(any(Car.class))).thenAnswer(invocation -> invocation.getArgument(0));

        CarResponseDTO result = carService.update(carId, requestDTO);

        assertThat(result.licensePlate()).isEqualTo("ABC-1234");
        verify(carRepository, never()).existsByLicensePlate(any());
        verify(carRepository).save(any(Car.class));
    }

    @Test
    void delete_success() {
        when(carRepository.findById(carId)).thenReturn(Optional.of(car));

        carService.delete(carId);

        verify(carRepository).delete(car);
    }

    @Test
    void delete_notFound() {
        when(carRepository.findById(carId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> carService.delete(carId))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Car not found with id: " + carId);

        verify(carRepository, never()).delete(any());
    }
}
