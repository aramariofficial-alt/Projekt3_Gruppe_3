package dk.kea.projekt3_gruppe_3.Service;

import dk.kea.projekt3_gruppe_3.Model.Car;
import dk.kea.projekt3_gruppe_3.Model.CarStatus;
import dk.kea.projekt3_gruppe_3.Model.RentalAgreement;
import dk.kea.projekt3_gruppe_3.Repository.CarRepository;
import dk.kea.projekt3_gruppe_3.Repository.RentalAgreementRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

import static java.util.Arrays.stream;

@Service
public class RentalAgreementService {

    private final CarRepository carRepository;
    private final RentalAgreementRepository rentalAgreementRepository;

    public RentalAgreementService(CarRepository carRepository,
                                  RentalAgreementRepository rentalAgreementRepository) {
        this.carRepository = carRepository;
        this.rentalAgreementRepository = rentalAgreementRepository;
    }

    // Ansvarlig: Johan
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

    // Marcus
    @Transactional
    public void toggleReturn(int agreementId) {
        RentalAgreement agreement = rentalAgreementRepository.findById(agreementId);

        if (agreement == null) {
            throw new IllegalArgumentException("Lejeaftalen findes ikke.");
        }

        if (agreement.isReturned()) {
            // Skift tilbage til ikke-tilbageleveret
            carRepository.updateStatus(agreement.getCar().getVehicleNumber(), CarStatus.RENTED);
            rentalAgreementRepository.unmarkAsReturned(agreementId);
        } else {
            // Sæt til tilbageleveret
            carRepository.updateStatus(agreement.getCar().getVehicleNumber(), CarStatus.RETURNED);
            rentalAgreementRepository.markAsReturned(agreementId);
        }
    }

   // Marcus
   //Sortere listen ud fra de ældste lejeaftaler først
    public List<RentalAgreement> getEndedAgreements(){
        return rentalAgreementRepository.findEnded().stream()
                .sorted(Comparator.comparing(RentalAgreement::getEndDate))
                .collect(Collectors.toList());
    }
    // Marcus
    //Sortere listen så de nyeste aktive agreements vises først
    public List<RentalAgreement> getActiveAgreements(){
        return rentalAgreementRepository.findActive().stream().sorted(Comparator.comparing
                (RentalAgreement::getStartDate)).collect(Collectors.toList()).reversed();
    }
    // Marcus
    public RentalAgreement getAgreementById(int agreementId){
        return rentalAgreementRepository.findById(agreementId);
    }
    // Marcus
    public void updateAgreement(RentalAgreement agreement){
        rentalAgreementRepository.updateActiveAgreement(agreement);
    }
    // Marcus
    public void deleteAgreement (int agreementId) {
        rentalAgreementRepository.deleteAgreement(agreementId);
    }


    // Ansvarlig: Owen
    @Transactional
    public void updateRentedCarStatuses(){
        List<RentalAgreement> rentalAgreements = rentalAgreementRepository.findActive();

        for (RentalAgreement rentalAgreement : rentalAgreements){
            carRepository.updateStatusIfAvailable(rentalAgreement.getCar().getVehicleNumber());
        }
    }
}