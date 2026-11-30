package dk.kea.projekt3_gruppe_3.Service;

import dk.kea.projekt3_gruppe_3.Model.Car;
import dk.kea.projekt3_gruppe_3.Model.CarStatus;
import dk.kea.projekt3_gruppe_3.Repository.CarRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class DamageReportService {

    private final CarRepository carRepository;

    public DamageReportService(CarRepository carRepository) {
        this.carRepository = carRepository;
    }

    // Finder biler der er returneret og mangler gennemgang
    public List<Car> getReturnedCars() {
        return carRepository.findByStatus(CarStatus.RETURNED);
    }

    // Finder biler med skader om mangler at blive fixet
    public List<Car> getDamagedCars() {
        return carRepository.findByStatus(CarStatus.DAMAGED);
    }
}