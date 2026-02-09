package com.squirrelcode.getnet.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.squirrelcode.getnet.dto.CarRequestDTO;
import com.squirrelcode.getnet.dto.CarResponseDTO;
import com.squirrelcode.getnet.exception.DuplicateResourceException;
import com.squirrelcode.getnet.exception.GlobalExceptionHandler;
import com.squirrelcode.getnet.exception.ResourceNotFoundException;
import com.squirrelcode.getnet.service.CarService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(CarController.class)
class CarControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private CarService carService;

    private static final String BASE_URL = "/api/v1/cars";

    private CarResponseDTO buildResponse() {
        return new CarResponseDTO(
                UUID.randomUUID(), "Toyota", "Corolla", 2023, "White", "ABC-1234", new BigDecimal("95000.00")
        );
    }

    private CarRequestDTO buildRequest() {
        return new CarRequestDTO("Toyota", "Corolla", 2023, "White", "ABC-1234", new BigDecimal("95000.00"));
    }

    @Test
    void findAll_returns200() throws Exception {
        CarResponseDTO response = buildResponse();
        Page<CarResponseDTO> page = new PageImpl<>(List.of(response));
        when(carService.findAll(any(Pageable.class))).thenReturn(page);

        mockMvc.perform(get(BASE_URL))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.content[0].brand").value("Toyota"))
                .andExpect(jsonPath("$.totalElements").value(1));
    }

    @Test
    void findById_returns200() throws Exception {
        CarResponseDTO response = buildResponse();
        UUID id = response.id();
        when(carService.findById(id)).thenReturn(response);

        mockMvc.perform(get(BASE_URL + "/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.brand").value("Toyota"))
                .andExpect(jsonPath("$.licensePlate").value("ABC-1234"));
    }

    @Test
    void findById_returns404() throws Exception {
        UUID id = UUID.randomUUID();
        when(carService.findById(id)).thenThrow(new ResourceNotFoundException("Car not found with id: " + id));

        mockMvc.perform(get(BASE_URL + "/{id}", id))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value("Car not found with id: " + id));
    }

    @Test
    void create_returns201() throws Exception {
        CarResponseDTO response = buildResponse();
        when(carService.create(any(CarRequestDTO.class))).thenReturn(response);

        mockMvc.perform(post(BASE_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(buildRequest())))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.brand").value("Toyota"))
                .andExpect(jsonPath("$.licensePlate").value("ABC-1234"));
    }

    @Test
    void create_returns400_validation() throws Exception {
        CarRequestDTO invalid = new CarRequestDTO("", null, -1, "", "", null);

        mockMvc.perform(post(BASE_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalid)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value("Validation failed"))
                .andExpect(jsonPath("$.fields").isNotEmpty());
    }

    @Test
    void create_returns409() throws Exception {
        when(carService.create(any(CarRequestDTO.class)))
                .thenThrow(new DuplicateResourceException("License plate already exists: ABC-1234"));

        mockMvc.perform(post(BASE_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(buildRequest())))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.message").value("License plate already exists: ABC-1234"));
    }

    @Test
    void update_returns200() throws Exception {
        UUID id = UUID.randomUUID();
        CarResponseDTO response = buildResponse();
        when(carService.update(eq(id), any(CarRequestDTO.class))).thenReturn(response);

        mockMvc.perform(put(BASE_URL + "/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(buildRequest())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.brand").value("Toyota"));
    }

    @Test
    void update_returns404() throws Exception {
        UUID id = UUID.randomUUID();
        when(carService.update(eq(id), any(CarRequestDTO.class)))
                .thenThrow(new ResourceNotFoundException("Car not found with id: " + id));

        mockMvc.perform(put(BASE_URL + "/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(buildRequest())))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }

    @Test
    void update_returns400_validation() throws Exception {
        UUID id = UUID.randomUUID();
        CarRequestDTO invalid = new CarRequestDTO("", null, -1, "", "", null);

        mockMvc.perform(put(BASE_URL + "/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalid)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.fields").isNotEmpty());
    }

    @Test
    void delete_returns204() throws Exception {
        UUID id = UUID.randomUUID();
        doNothing().when(carService).delete(id);

        mockMvc.perform(delete(BASE_URL + "/{id}", id))
                .andExpect(status().isNoContent());
    }

    @Test
    void delete_returns404() throws Exception {
        UUID id = UUID.randomUUID();
        doThrow(new ResourceNotFoundException("Car not found with id: " + id))
                .when(carService).delete(id);

        mockMvc.perform(delete(BASE_URL + "/{id}", id))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }
}
