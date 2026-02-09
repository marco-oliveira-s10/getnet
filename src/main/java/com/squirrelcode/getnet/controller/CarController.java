package com.squirrelcode.getnet.controller;

import com.squirrelcode.getnet.dto.CarRequestDTO;
import com.squirrelcode.getnet.dto.CarResponseDTO;
import com.squirrelcode.getnet.dto.PageResponseDTO;
import com.squirrelcode.getnet.service.CarService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/cars")
@Tag(name = "Cars", description = "Car management API")
public class CarController {

    private final CarService carService;

    public CarController(CarService carService) {
        this.carService = carService;
    }

    @GetMapping
    @Operation(summary = "List all cars", description = "Returns a paginated list of cars")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Cars retrieved successfully")
    })
    public ResponseEntity<PageResponseDTO<CarResponseDTO>> findAll(Pageable pageable) {
        Page<CarResponseDTO> page = carService.findAll(pageable);
        return ResponseEntity.ok(PageResponseDTO.fromPage(page));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Find car by ID", description = "Returns a single car by its ID")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Car found"),
            @ApiResponse(responseCode = "404", description = "Car not found")
    })
    public ResponseEntity<CarResponseDTO> findById(@PathVariable UUID id) {
        return ResponseEntity.ok(carService.findById(id));
    }

    @PostMapping
    @Operation(summary = "Create a new car", description = "Creates a new car and returns it")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Car created successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid input"),
            @ApiResponse(responseCode = "409", description = "License plate already exists")
    })
    public ResponseEntity<CarResponseDTO> create(@Valid @RequestBody CarRequestDTO request) {
        CarResponseDTO created = carService.create(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update a car", description = "Updates an existing car by its ID")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Car updated successfully"),
            @ApiResponse(responseCode = "404", description = "Car not found"),
            @ApiResponse(responseCode = "400", description = "Invalid input"),
            @ApiResponse(responseCode = "409", description = "License plate already exists")
    })
    public ResponseEntity<CarResponseDTO> update(@PathVariable UUID id, @Valid @RequestBody CarRequestDTO request) {
        return ResponseEntity.ok(carService.update(id, request));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a car", description = "Deletes a car by its ID")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Car deleted successfully"),
            @ApiResponse(responseCode = "404", description = "Car not found")
    })
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        carService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
