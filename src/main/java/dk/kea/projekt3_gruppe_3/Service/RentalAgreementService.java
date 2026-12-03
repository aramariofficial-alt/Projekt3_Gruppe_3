package dk.kea.projekt3_gruppe_3.Service;

import dk.kea.projekt3_gruppe_3.Model.Car;
import dk.kea.projekt3_gruppe_3.Model.CarStatus;
import dk.kea.projekt3_gruppe_3.Model.RentalAgreement;
import dk.kea.projekt3_gruppe_3.Repository.CarRepository;
import dk.kea.projekt3_gruppe_3.Repository.RentalAgreementRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class RentalAgreementService {

    private final CarRepository carRepository;
    private final RentalAgreementRepository rentalAgreementRepository;

    public RentalAgreementService(CarRepository carRepository,
                                  RentalAgreementRepository rentalAgreementRepository) {
        this.carRepository = carRepository;
        this.rentalAgreementRepository = rentalAgreementRepository;
    }

    @Transactional
    public void createRentalAgreement(RentalAgreement agreement) {

        if (agreement.getEndDate().isBefore(agreement.getStartDate())) {
            throw new IllegalArgumentException(
                    "Slutdatoen må ikke ligge før startdatoen.");
        }

        int vehicleNumber = agreement.getCar().getVehicleNumber();

        boolean carMarkedAsRented =
                carRepository.updateStatusIfAvailable(vehicleNumber);

        if (!carMarkedAsRented) {
            throw new IllegalStateException("Bilen er ikke ledig.");
        }

        rentalAgreementRepository.saveRental(agreement);
    }

    @Transactional
    public void registerReturn(int agreementId) {

        RentalAgreement agreement =
                rentalAgreementRepository.findById(agreementId);

        if (agreement == null) {
            throw new IllegalArgumentException(
                    "Lejeaftalen findes ikke.");
        }

        int vehicleNumber =
                agreement.getCar().getVehicleNumber();

        Car car = carRepository.findById(vehicleNumber);

        if (car.getStatus() == CarStatus.RETURNED) {
            throw new IllegalStateException(
                    "Bilen er allerede tilbageleveret.");
        }

        carRepository.updateStatus(
                vehicleNumber,
                CarStatus.RETURNED
        );
    }
    public List<RentalAgreement> getAllAgreements () {
        return rentalAgreementRepository.findAllAgreements();
    }
    public RentalAgreement getAgreementById(int agreementId){
        return rentalAgreementRepository.findById(agreementId);
    }
    public void updateAgreement(RentalAgreement agreement){
        rentalAgreementRepository.updateActiveAgreement(agreement);
    }
    public void deleteAgreement (int agreementId) {
        rentalAgreementRepository.deleteAgreement(agreementId);
    }


    @Transactional
    public void updateRentedCarStatuses(){
        List<RentalAgreement> rentalAgreements = rentalAgreementRepository.findActive();

        for (RentalAgreement rentalAgreement : rentalAgreements){
            carRepository.updateStatusIfAvailable(rentalAgreement.getCar().getVehicleNumber());
        }
    }
}