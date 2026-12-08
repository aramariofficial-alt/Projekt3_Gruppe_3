package dk.kea.projekt3_gruppe_3.Service;

import dk.kea.projekt3_gruppe_3.Model.Car;
import dk.kea.projekt3_gruppe_3.Model.CarStatus;
import dk.kea.projekt3_gruppe_3.Repository.CarRepository;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class CarService {
    private final CarRepository carRepository;

    public CarService(CarRepository carRepository){
        this.carRepository = carRepository;
    }

    // Ansvarlig: Owen
    // Opretter en bil, hvis stelnummeret ikke findes i forvejen
    public void createCar(Car car) {
        if (carRepository.existsByChassisNumber(car.getChassisNumber())) {
            throw new IllegalArgumentException("Der findes allerede en bil med dette stelnummer.");
        }
        carRepository.saveCar(car);
    }
    // Marcus
    public List<Car> getAllCars() {
        return carRepository.findAll();
    }
    // Marcus
    public void deleteCar(int vehicleNumber) {
        carRepository.deleteCar(vehicleNumber);
    }
    // Marcus
    public List<Car> getFilteredCars(String status, String sort) {
        List<Car> cars;

        if (status != null && !status.isEmpty()) {
            cars = carRepository.findByStatus(CarStatus.valueOf(status));
        } else {
            cars = carRepository.findAll();
        }

        if ("brand".equals(sort)) {
            cars = cars.stream()
                    .sorted(Comparator.comparing(Car::getBrand))
                    .collect(Collectors.toList());
        }

        return cars;
    }
}
