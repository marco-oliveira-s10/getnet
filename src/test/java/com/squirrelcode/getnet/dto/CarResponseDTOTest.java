package com.squirrelcode.getnet.dto;

import com.squirrelcode.getnet.model.Car;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class CarResponseDTOTest {

    @Test
    void fromEntity_mapsCorrectly() {
        UUID id = UUID.randomUUID();
        Car car = new Car("Honda", "Civic", 2024, "Black", "XYZ-9999", new BigDecimal("120000.00"));
        car.setId(id);

        CarResponseDTO dto = CarResponseDTO.fromEntity(car);

        assertThat(dto.id()).isEqualTo(id);
        assertThat(dto.brand()).isEqualTo("Honda");
        assertThat(dto.model()).isEqualTo("Civic");
        assertThat(dto.year()).isEqualTo(2024);
        assertThat(dto.color()).isEqualTo("Black");
        assertThat(dto.licensePlate()).isEqualTo("XYZ-9999");
        assertThat(dto.price()).isEqualByComparingTo(new BigDecimal("120000.00"));
    }
}
