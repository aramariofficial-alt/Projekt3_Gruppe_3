package dk.kea.projekt3_gruppe_3.Service;


import dk.kea.projekt3_gruppe_3.Model.Car;
import dk.kea.projekt3_gruppe_3.Model.CarStatus;
import dk.kea.projekt3_gruppe_3.Model.Damage;
import dk.kea.projekt3_gruppe_3.Model.DamageReport;
import dk.kea.projekt3_gruppe_3.Repository.CarRepository;
import dk.kea.projekt3_gruppe_3.Repository.DamageReportRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class DamageReportService {

    private final CarRepository carRepository;
    private final DamageReportRepository damageReportRepository;

    public DamageReportService(CarRepository carRepository, DamageReportRepository damageReportRepository) {
        this.carRepository = carRepository;
        this.damageReportRepository = damageReportRepository;
    }

    // Finder biler der er returneret og mangler gennemgang
    public List<Car> getReturnedCars() {
        return carRepository.findByStatus(CarStatus.RETURNED);
    }

    // Finder biler med skader om mangler at blive fixet
    public List<Car> getDamagedCars() {
        return carRepository.findByStatus(CarStatus.DAMAGED);
    }
    @Transactional
    public int createDamageReport(DamageReport report) {
        int reportId = damageReportRepository.saveReport(report);

        for (Damage damage : report.getDamages()) {
            damageReportRepository.saveDamage(reportId, damage);
        }

        return reportId;
    }
}
