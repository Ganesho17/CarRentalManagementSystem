package com.carrental.service;

import com.carrental.model.Car;
import com.carrental.repository.CarRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * Database-backed service for managing the rental car inventory.
 */
@Service
public class CarService {

    private final CarRepository carRepository;

    public CarService(CarRepository carRepository) {
        this.carRepository = Objects.requireNonNull(carRepository, "carRepository must not be null");
    }

    @Transactional
    public void addCar(Car car) {
        Objects.requireNonNull(car, "car must not be null");
        if (carRepository.existsById(car.getCarId())) {
            throw new IllegalArgumentException("Duplicate car ID: " + car.getCarId());
        }
        carRepository.save(car);
    }

    public List<Car> getAllCars() {
        return carRepository.findAll();
    }

    public Optional<Car> findById(String carId) {
        if (carId == null || carId.isBlank()) {
            return Optional.empty();
        }
        return carRepository.findById(carId.trim());
    }

    public List<Car> searchByBrand(String brand) {
        if (brand == null || brand.isBlank()) {
            return List.of();
        }
        return carRepository.findByBrandContainingIgnoreCase(brand.trim());
    }

    public List<Car> getAvailableCars() {
        return carRepository.findByAvailableTrue();
    }

    @Transactional
    public void updateAvailability(String carId, boolean available) {
        Car car = findById(carId)
                .orElseThrow(() -> new IllegalArgumentException("Car not found: " + carId));
        car.setAvailable(available);
        carRepository.save(car);
    }
}
