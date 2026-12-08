package dk.kea.projekt3_gruppe_3.Service;

import dk.kea.projekt3_gruppe_3.Model.RentalAgreement;
import dk.kea.projekt3_gruppe_3.Model.SubscriptionType;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

// Ansvarlig: Owen
// Unit tests af beregningen af den månedlige indtægt (US13, T5).
// Kører uden Spring og uden database.
class DashboardServiceCalculationTest {

    // Repositories er null, fordi sumMonthlyPrices ikke bruger dem
    private final DashboardService dashboardService = new DashboardService(null, null);

    @Test
    void sumMonthlyPrices_whenNoAgreements_returnsZero() {
        // Arrange: ingen aktive aftaler
        List<RentalAgreement> agreements = List.of();

        // Act
        double result = dashboardService.sumMonthlyPrices(agreements);

        // Assert
        assertEquals(0.0, result, 0.001);
    }

    @Test
    void sumMonthlyPrices_whenOneAgreement_returnsItsPrice() {
        // Arrange: én aktiv aftale
        List<RentalAgreement> agreements = List.of(agreementWithPrice(5499));

        // Act
        double result = dashboardService.sumMonthlyPrices(agreements);

        // Assert
        assertEquals(5499.0, result, 0.001);
    }

    @Test
    void sumMonthlyPrices_whenSeveralAgreements_returnsSum() {
        // Arrange: tre aktive aftaler
        List<RentalAgreement> agreements = List.of(
                agreementWithPrice(5499),
                agreementWithPrice(6999),
                agreementWithPrice(2999)
        );

        // Act
        double result = dashboardService.sumMonthlyPrices(agreements);

        // Assert: 5499 + 6999 + 2999
        assertEquals(15497.0, result, 0.001);
    }

    // Hjælpemetode: laver en aftale, hvor kun månedsprisen betyder noget for testen
    private RentalAgreement agreementWithPrice(double monthlyPrice) {
        return new RentalAgreement(
                1,
                null,
                null,
                "Test",
                LocalDate.now(),
                LocalDate.now().plusMonths(1),
                monthlyPrice,
                SubscriptionType.LIMITED,
                null
        );
    }
}
