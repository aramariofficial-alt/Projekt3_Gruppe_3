package dk.kea.projekt3_gruppe_3.Service;

import dk.kea.projekt3_gruppe_3.Model.Car;
import dk.kea.projekt3_gruppe_3.Model.CarStatus;
import dk.kea.projekt3_gruppe_3.Repository.CarRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

// Marcus
@ExtendWith(MockitoExtension.class)
class CarServiceTest {

    // Opretter et fake CarRepository uden database
    @Mock
    private CarRepository carRepository;

    // Opretter en rigtig CarService og injicerer det fake repository ind i den
    @InjectMocks
    private CarService carService;

    @Test
        // Tester at en bil bliver gemt, når stelnummeret ikke findes i forvejen
    void createCar_happyFlow() {
        // Arrange
        Car car = new Car(0, "WVWZZZ1JZ3W386752", "Volkswagen", "Golf", "Blå", CarStatus.AVAILABLE);
        when(carRepository.existsByChassisNumber("WVWZZZ1JZ3W386752")).thenReturn(false);

        // Act
        carService.createCar(car);

        // Assert
        verify(carRepository, times(1)).saveCar(car);
    }

    @Test
        // Tester at der kastes en IllegalArgumentException, når stelnummeret allerede eksisterer i systemet
    void createCar_exceptionFlow() {
        // Arrange
        Car car = new Car(0, "WVWZZZ1JZ3W386752", "Volkswagen", "Golf", "Blå", CarStatus.AVAILABLE);
        when(carRepository.existsByChassisNumber("WVWZZZ1JZ3W386752")).thenReturn(true);

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> carService.createCar(car));
    }
}
