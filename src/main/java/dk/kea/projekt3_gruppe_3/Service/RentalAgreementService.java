package dk.kea.projekt3_gruppe_3.Service;

import dk.kea.projekt3_gruppe_3.Model.RentalAgreement;
import dk.kea.projekt3_gruppe_3.Repository.CarRepository;
import dk.kea.projekt3_gruppe_3.Repository.RentalAgreementRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

    @Service
    public class RentalAgreementService {

        private final CarRepository carRepository;
        private final RentalAgreementRepository rentalAgreementRepository;

        public RentalAgreementService(CarRepository carRepository, RentalAgreementRepository rentalAgreementRepository) {
            this.carRepository = carRepository;
            this.rentalAgreementRepository = rentalAgreementRepository;
        }

        @Transactional  //@Transactional binder de to databaseændringer sammen. Hvis save(...) kaster en RuntimeException, ruller Spring også bilens statusskift tilbage, når begge repositories bruger samme databaseforbindelse gennem Spring.
        public void createRentalAgreement(RentalAgreement agreement) {
            if (agreement.getEndDate().isBefore(agreement.getStartDate())) {
                throw new IllegalArgumentException(
                        "Slutdatoen må ikke ligge før startdatoen.");
            }

            int vehicleNumber = agreement.getCar().getVehicleNumber();
            boolean carMarkedAsRented = carRepository.updateStatusIfAvailable(vehicleNumber);

            if (!carMarkedAsRented) {
                throw new IllegalStateException("Bilen er ikke ledig.");
            }

            rentalAgreementRepository.saveRental(agreement);
        }
    }

