package dk.kea.projekt3_gruppe_3.Service;

import dk.kea.projekt3_gruppe_3.Model.Car;
import dk.kea.projekt3_gruppe_3.Model.CarStatus;
import dk.kea.projekt3_gruppe_3.Model.RentalAgreement;
import dk.kea.projekt3_gruppe_3.Repository.CarRepository;
import dk.kea.projekt3_gruppe_3.Repository.RentalAgreementRepository;
import org.springframework.cglib.core.Local;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

// Ansvarlig: Owen
@Service
public class DashboardService {

    private final CarRepository carRepository;
    private final RentalAgreementRepository rentalAgreementRepository;

    public DashboardService(CarRepository carRepository, RentalAgreementRepository rentalAgreementRepository) {
        this.carRepository = carRepository;
        this.rentalAgreementRepository = rentalAgreementRepository;
    }

    public Map<CarStatus, Integer> countCarsByStatus() {
        Map<CarStatus, Integer> carCountByStatus = new LinkedHashMap<>();

        for (CarStatus status : CarStatus.values()) {
            List<Car> cars = carRepository.findByStatus(status);
            carCountByStatus.put(status, cars.size());
        }

        return carCountByStatus;
    }

    public int countTotalCars() {
        return carRepository.findAll().size();
    }

    public int countRentedCars() {
        return rentalAgreementRepository.findActive().size();
    }

    public double sumMonthlyPriceOfRentedCars() {
        List<RentalAgreement> activeRentalAgreements = rentalAgreementRepository.findActive();
        return sumMonthlyPrices(activeRentalAgreements);
    }

    public double sumMonthlyPrices(List<RentalAgreement> agreements){
        double sum = 0;
        for (RentalAgreement agreement : agreements){
            sum += agreement.getMonthlyPrice();
        }
        return sum;
    }

    public int countExpectedReturns(LocalDate localDate){
        return rentalAgreementRepository.findByEndDate(localDate).size();
    }
}
