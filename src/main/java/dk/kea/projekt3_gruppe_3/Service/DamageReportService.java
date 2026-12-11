package dk.kea.projekt3_gruppe_3.Service;

import dk.kea.projekt3_gruppe_3.Model.Car;
import dk.kea.projekt3_gruppe_3.Model.CarStatus;
import dk.kea.projekt3_gruppe_3.Model.Damage;
import dk.kea.projekt3_gruppe_3.Model.DamageReport;
import dk.kea.projekt3_gruppe_3.Model.RentalAgreement;
import dk.kea.projekt3_gruppe_3.Model.User;
import dk.kea.projekt3_gruppe_3.Repository.CarRepository;
import dk.kea.projekt3_gruppe_3.Repository.DamageReportRepository;
import dk.kea.projekt3_gruppe_3.Repository.RentalAgreementRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@Service
public class DamageReportService {

    private final CarRepository carRepository;
    private final DamageReportRepository damageReportRepository;
    private final RentalAgreementRepository rentalAgreementRepository;

    // Modtager de repositories, som servicen bruger.
    public DamageReportService(CarRepository carRepository, DamageReportRepository damageReportRepository, RentalAgreementRepository rentalAgreementRepository) {
        this.carRepository = carRepository;
        this.damageReportRepository = damageReportRepository;
        this.rentalAgreementRepository = rentalAgreementRepository;
    }

    // Henter returnerede biler, der venter på gennemgang.
    // Ansvarlig: Nico
    public List<Car> getReturnedCars() {
        return carRepository.findByStatus(CarStatus.RETURNED);
    }

    // Henter skadede biler, der venter på reparation.
    // Ansvarlig: Nico
    public List<Car> getDamagedCars() {
        return carRepository.findByStatus(CarStatus.DAMAGED);
    }

    // Finder en bil ud fra dens vognnummer.
    // Ansvarlig: Johan
    public Car findCar(int vehicleNumber) {
        return carRepository.findById(vehicleNumber);
    }

    // Ansvarlig: Owen
    // Markerer en skadet bil som udbedret, så den er klar til transport til køberen.
    public void markAsRepaired(int vehicleNumber) {
        Car car = carRepository.findById(vehicleNumber);

        // Kun skadede biler kan udbedres
        if (car != null && car.getStatus() == CarStatus.DAMAGED) {
            carRepository.updateStatus(vehicleNumber, CarStatus.READY_FOR_TRANSPORT);
        }
    }

    // Gemmer rapporten og dens skader i samme transaktion.
    // Ansvarlig: Johan
    @Transactional
    public int createDamageReport(DamageReport report) {
        int reportId = damageReportRepository.saveReport(report);

        for (Damage damage : report.getDamages()) {
            damageReportRepository.saveDamage(reportId, damage);
        }

        return reportId;
    }

    // Henter alle lejeaftaler for bilen.
    // Ansvarlig: Johan
    public List<RentalAgreement> getAgreementsForCar(int vehicleNumber) {
        return rentalAgreementRepository.findByVehicleNumber(vehicleNumber);
    }

    // Validerer formularen og gemmer en ny skadesrapport.
    // Ansvarlig: Johan
    // Ansvarlig: Nico
    @Transactional
    public void registerDamageReport(int vehicleNumber, int agreementId, List<String> descriptions, List<String> prices, User employee) {
        RentalAgreement agreement = findAgreementForCar(vehicleNumber, agreementId);
        if (descriptions == null || prices == null || descriptions.size() != prices.size()) {
            throw new IllegalArgumentException("Udfyld beskrivelse og pris for hver skade.");
        }

        DamageReport report = new DamageReport(0, agreement, LocalDate.now(), employee);

        for (int i = 0; i < descriptions.size(); i++) {
            String description = descriptions.get(i).trim();
            String priceText = prices.get(i).trim();

            // Formularen kan indeholde ekstra rækker, der ikke er udfyldt.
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

        createDamageReport(report);

        // Ansvarlig: Owen
        // Bilen er gennemgået: skadet hvis der er skader, ellers klar til transport
        if (report.getDamages().isEmpty()) {
            carRepository.updateStatus(vehicleNumber, CarStatus.READY_FOR_TRANSPORT);
        } else {
            carRepository.updateStatus(vehicleNumber, CarStatus.DAMAGED);
        }

        createDamageReport(report);
    }

    // Finder den valgte lejeaftale blandt bilens aftaler.
    private RentalAgreement findAgreementForCar(int vehicleNumber, int agreementId) {
        for (RentalAgreement agreement : getAgreementsForCar(vehicleNumber)) {
            if (agreement.getAgreementId() == agreementId) {
                return agreement;
            }
        }
        throw new IllegalArgumentException("Vælg en lejeaftale for denne bil.");
    }

    // Finder den valgte lejeaftale blandt bilens aftaler.
    // Ansvarlig: Johan
    private RentalAgreement findAgreementForCar(int vehicleNumber, int agreementId) {
        for (RentalAgreement agreement : getAgreementsForCar(vehicleNumber)) {
            if (agreement.getAgreementId() == agreementId) {
                return agreement;
            }
        }
        throw new IllegalArgumentException("Vælg en lejeaftale for denne bil.");
    }

    // Henter bilens skadesrapporter med de nyeste først.
    // Ansvarlig: Johan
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
