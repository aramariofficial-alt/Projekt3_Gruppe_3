package dk.kea.projekt3_gruppe_3.Service;

import dk.kea.projekt3_gruppe_3.Model.Car;
import dk.kea.projekt3_gruppe_3.Repository.CarRepository;
import org.springframework.stereotype.Service;

import java.util.List;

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
    public List<Car> getAllCars() {
        return carRepository.findAll();
    }
    public void deleteCar(int vehicleNumber) {
        carRepository.deleteCar(vehicleNumber);
    }
}
