package com.carrental.controller;

import com.carrental.dto.CreateCarRequest;
import com.carrental.exception.ConflictException;
import com.carrental.exception.ResourceNotFoundException;
import com.carrental.model.Car;
import com.carrental.service.CarService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/cars")
public class CarController {

    private final CarService carService;

    public CarController(CarService carService) {
        this.carService = carService;
    }

    @GetMapping
    public List<Car> getAllCars() {
        return carService.getAllCars();
    }

    @GetMapping("/available")
    public List<Car> getAvailableCars() {
        return carService.getAvailableCars();
    }

    @GetMapping("/{id}")
    public Car getCarById(@PathVariable String id) {
        return carService.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Car not found: " + id));
    }

    @PostMapping
    public ResponseEntity<Car> createCar(@Valid @RequestBody CreateCarRequest request) {
        boolean available = request.available() == null || request.available();
        Car car = new Car(
                request.carId(),
                request.brand(),
                request.model(),
                request.registrationNumber(),
                request.dailyRate(),
                request.securityDeposit(),
                available
        );
        try {
            carService.addCar(car);
        } catch (IllegalArgumentException ex) {
            throw new ConflictException(ex.getMessage());
        }
        return ResponseEntity.status(HttpStatus.CREATED).body(car);
    }
}
