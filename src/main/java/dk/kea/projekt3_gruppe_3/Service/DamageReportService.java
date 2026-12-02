package dk.kea.projekt3_gruppe_3.Service;

import dk.kea.projekt3_gruppe_3.Model.*;
import dk.kea.projekt3_gruppe_3.Repository.RentalAgreementRepository;
import dk.kea.projekt3_gruppe_3.Repository.CarRepository;
import dk.kea.projekt3_gruppe_3.Repository.DamageReportRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import dk.kea.projekt3_gruppe_3.Model.RentalAgreement;
import dk.kea.projekt3_gruppe_3.Repository.RentalAgreementRepository;
import dk.kea.projekt3_gruppe_3.Model.User;
import java.time.LocalDate;
import java.util.List;
import dk.kea.projekt3_gruppe_3.Model.RentalAgreement;
@Service
public class DamageReportService {

    private final CarRepository carRepository;
    private final DamageReportRepository damageReportRepository;
    private final RentalAgreementRepository rentalAgreementRepository;

    public DamageReportService(CarRepository carRepository, DamageReportRepository damageReportRepository, RentalAgreementRepository rentalAgreementRepository) {
        this.carRepository = carRepository;
        this.damageReportRepository = damageReportRepository;
        this.rentalAgreementRepository = rentalAgreementRepository;
    }

    // Finder biler der er returneret og mangler gennemgang
    public List<Car> getReturnedCars() {
        return carRepository.findByStatus(CarStatus.RETURNED);
    }

    // Finder biler med skader som mangler at blive fixet
    public List<Car> getDamagedCars() {
        return carRepository.findByStatus(CarStatus.DAMAGED);
    }

    public Car findCar(int vehicleNumber) {
        return carRepository.findById(vehicleNumber);
    }

    //gemmer én skadesrapport og alle de skader, der hører til den
    @Transactional
    public int createDamageReport(DamageReport report) {
        int reportId = damageReportRepository.saveReport(report);

        for (Damage damage : report.getDamages()) {
            damageReportRepository.saveDamage(reportId, damage);
        }

        return reportId;
    }
    public void registerDamage(int reportId, Damage damage) {

        // Finder lejeaftalens ID ud fra skadesrapportens ID
        int agreementId = damageReportRepository.findAgreementIdByReportId(reportId);

        // Finder lejeaftalen
        RentalAgreement agreement = rentalAgreementRepository.findById(agreementId);

        if (agreement == null) {
            throw new RuntimeException("Lejeaftalen blev ikke fundet");
        }

        // Finder bilens aktuelle status
        Car car = agreement.getCar();

        // Kontrollerer om bilen er RETURNED
        if (car.getStatus() != CarStatus.RETURNED) {
            throw new IllegalStateException(
                    "Der kan kun registreres skader på biler med status RETURNED"
            );
        }

        // Gemmer skaden, hvis bilen har den korrekte status
        damageReportRepository.saveDamage(reportId, damage);
    }

    public List<RentalAgreement> getAgreementsForCar(int vehicleNumber) {
        return rentalAgreementRepository.findByVehicleNumber(vehicleNumber);
    }

    @Transactional
    public void registerDamageReport(int vehicleNumber, int agreementId, String description1, double price1,
                                     String description2, Double price2, User employee) {
        RentalAgreement selectedAgreement = null;

        for (RentalAgreement agreement : getAgreementsForCar(vehicleNumber)) {
            if (agreement.getAgreementId() == agreementId) {
                selectedAgreement = agreement;
                break;
            }
        }

        if (selectedAgreement == null) {
            throw new IllegalArgumentException("Select a rental agreement for this car.");
        }

        if (description1.isBlank() || description1.trim().length() > 255
                || !Double.isFinite(price1) || price1 < 0 || price1 > 99_999_999.99) {
            throw new IllegalArgumentException("Enter a description and a valid price for the first damage.");
        }

        DamageReport report = new DamageReport(
                0, selectedAgreement, LocalDate.now(), employee
        );
        report.addDamage(new Damage(0, description1.trim(), price1));

        if (!description2.isBlank() || price2 != null) {
            if (description2.isBlank() || description2.trim().length() > 255
                    || price2 == null || !Double.isFinite(price2)
                    || price2 < 0 || price2 > 99_999_999.99) {
                throw new IllegalArgumentException("Enter a description and a valid price for the second damage.");
            }

            report.addDamage(new Damage(0, description2.trim(), price2));
        }

        createDamageReport(report);
    }
}
