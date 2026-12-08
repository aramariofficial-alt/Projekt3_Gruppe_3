package dk.kea.projekt3_gruppe_3.Model;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

// Ansvarlig: Owen
class RentalAgreementTest {

    @Test
    void isActive_whenTodayIsBetweenDates_returnsTrue() {
        // Arrange: aftalen startede for en måned siden og slutter om en måned
        RentalAgreement agreement = createAgreement(LocalDate.now().minusMonths(1), LocalDate.now().plusMonths(1));

        // Act
        boolean result = agreement.isActive();

        // Assert
        assertTrue(result);
    }

    @Test
    void isActive_whenAgreementHasEnded_returnsFalse() {
        // Arrange: aftalen sluttede i går
        RentalAgreement agreement = createAgreement(LocalDate.now().minusYears(1), LocalDate.now().minusDays(1));

        // Act
        boolean result = agreement.isActive();

        // Assert
        assertFalse(result);
    }

    @Test
    void isActive_whenAgreementHasNotStarted_returnsFalse() {
        // Arrange: aftalen starter i morgen
        RentalAgreement agreement = createAgreement(LocalDate.now().plusDays(1), LocalDate.now().plusYears(1));

        // Act
        boolean result = agreement.isActive();

        // Assert
        assertFalse(result);
    }

    // Hjælpemetode: laver en aftale, hvor kun datoerne varierer mellem testene
    private RentalAgreement createAgreement(LocalDate startDate, LocalDate endDate) {
        Car car = new Car(1, "WVWZZZAUZPW100001", "Volkswagen", "Golf", "Hvid", CarStatus.RENTED);
        Customer customer = new Customer(1, "Anders", "Jensen", "anders.jensen@example.dk", "20123456", "Testvej 1, 2605 Brøndby");
        User createdBy = new User(2, "datareg", "1234", "Sofie Dataregistrering", Role.DATA_REGISTRATION);

        return new RentalAgreement(
                1,
                car,
                customer,
                "Bilabonnement, Vibeholmsvej 31, Brøndby",
                startDate,
                endDate,
                5499.00,
                SubscriptionType.UNLIMITED,
                createdBy
        );
    }
}