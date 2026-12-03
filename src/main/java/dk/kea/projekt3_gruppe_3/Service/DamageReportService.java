package dk.kea.projekt3_gruppe_3.Service;

import dk.kea.projekt3_gruppe_3.Model.*;
import dk.kea.projekt3_gruppe_3.Repository.RentalAgreementRepository;
import dk.kea.projekt3_gruppe_3.Repository.CarRepository;
import dk.kea.projekt3_gruppe_3.Repository.DamageReportRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import dk.kea.projekt3_gruppe_3.Model.RentalAgreement;
import dk.kea.projekt3_gruppe_3.Repository.RentalAgreementRepository;
import java.time.LocalDate;
import java.util.List;
import dk.kea.projekt3_gruppe_3.Model.RentalAgreement;
import java.util.ArrayList;
import java.util.Comparator;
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
    public void registerDamageReport(int vehicleNumber, int agreementId,
                                     List<String> descriptions, List<String> prices, User employee) {
        RentalAgreement selectedAgreement = null;

        for (RentalAgreement agreement : getAgreementsForCar(vehicleNumber)) {
            if (agreement.getAgreementId() == agreementId) {
                selectedAgreement = agreement;
                break;
            }
        }

        if (selectedAgreement == null) {
            throw new IllegalArgumentException("Vælg en lejeaftale for denne bil.");
        }

        if (descriptions == null || prices == null || descriptions.size() != prices.size()) {
            throw new IllegalArgumentException("Udfyld beskrivelse og pris for hver skade.");
        }

        DamageReport report = new DamageReport(0, selectedAgreement, LocalDate.now(), employee);

        for (int i = 0; i < descriptions.size(); i++) {
            String description = descriptions.get(i).trim();
            String priceText = prices.get(i).trim();

            if (description.isEmpty() && priceText.isEmpty()) {
                continue;
            }

            String error = "Indtast en beskrivelse og en gyldig pris for skade " + (i + 1) + ".";
            double price;
            try {
                price = Double.parseDouble(priceText);
            } catch (NumberFormatException e) {
                throw new IllegalArgumentException(error, e);
            }

            if (description.isEmpty() || description.length() > 255
                    || !Double.isFinite(price) || price < 0 || price > 99_999_999.99) {
                throw new IllegalArgumentException(error);
            }
            report.addDamage(new Damage(0, description, price));
        }

        if (report.getDamages().isEmpty()) {
            throw new IllegalArgumentException("Udfyld mindst én skade.");
        }

        createDamageReport(report);
    }
    public List<DamageReport> getReportsForCar(int vehicleNumber) {
        List<DamageReport> reports = new ArrayList<>();

        for (RentalAgreement agreement : getAgreementsForCar(vehicleNumber)) {
            DamageReport report =
                    damageReportRepository.findByAgreementId(agreement.getAgreementId());

            if (report != null) {
                reports.add(report);
            }
        }

        reports.sort(Comparator.comparing(DamageReport::getReportDate).reversed());
        return reports;
    }
}
