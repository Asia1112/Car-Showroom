package pl.showroom;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import pl.showroom.controller.CarShowroomController;
import pl.showroom.model.*;
import pl.showroom.service.CarShowroomService;
import pl.showroom.service.CsvService;
import pl.showroom.service.RatingService;
import pl.showroom.service.VehicleService;

import java.util.List;

import static org.hamcrest.Matchers.hasSize;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(CarShowroomController.class)
class CarShowroomControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private CarShowroomService showroomService;

    @MockBean
    private RatingService ratingService;

    @MockBean
    private CsvService csvService;

    @MockBean
    private VehicleService vehicleService;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void testAddShowroom_success() throws Exception {
        CarShowroom showroom = new CarShowroom("Salon A", 10);

        when(showroomService.findByName("Salon A")).thenReturn(null);

        mockMvc.perform(post("/api/carshowroom")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(showroom)))
                .andExpect(status().isCreated())
                .andExpect(content().string("Dodano salon."));

        verify(showroomService).save(any(CarShowroom.class));
    }

    @Test
    void testGetAllShowrooms_success() throws Exception {
        Vehicle v = new Vehicle("BMW", "X5", 200000, 2022, ItemCondition.NEW);
        ShowroomVehicle sv = new ShowroomVehicle(v, 1);
        CarShowroom showroom = new CarShowroom("Salon B", 5);
        showroom.addProduct(v);

        when(showroomService.getAll()).thenReturn(List.of(showroom));

        mockMvc.perform(get("/api/carshowrooms"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].name").value("Salon B"));
    }

    @Test
    void testAddVehicleToShowroom_success() throws Exception {
        CarShowroom showroom = new CarShowroom("Salon C", 5);
        Vehicle vehicle = new Vehicle("Audi", "A4", 150000, 2021, ItemCondition.NEW);

        when(showroomService.findByName("Salon C")).thenReturn(showroom);

        mockMvc.perform(post("/api/carshowroom/Salon C/vehicle")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(vehicle)))
                .andExpect(status().isCreated())
                .andExpect(content().string("Pojazd dodany do salonu: Salon C"));

        verify(vehicleService).save(any(Vehicle.class));
        verify(showroomService).update(any(CarShowroom.class));
    }

    @Test
    void testGetShowroomContent_success() throws Exception {
        Vehicle vehicle = new Vehicle("Ford", "Focus", 80000, 2020, ItemCondition.USED);
        ShowroomVehicle sv = new ShowroomVehicle(vehicle, 1);
        CarShowroom showroom = new CarShowroom("Salon D", 5);
        showroom.addProduct(vehicle);

        when(showroomService.findByName("Salon D")).thenReturn(showroom);

        mockMvc.perform(get("/api/carshowroom/Salon D"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Salon D"));
    }

    @Test
    void testAddRatingToShowroom_success() throws Exception {
        CarShowroom showroom = new CarShowroom("Salon E", 5);
        Rating rating = new Rating("Jan", 4.5);

        when(showroomService.findByName("Salon E")).thenReturn(showroom);

        mockMvc.perform(post("/api/carshowroom/Salon E/rating")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(rating)))
                .andExpect(status().isOk())
                .andExpect(content().string("Dodano ocenę: 4.5"));

        verify(ratingService).save(any(Rating.class));
    }

    @Test
    void testDeleteVehicleByFullName_success() throws Exception {
        Vehicle v = new Vehicle("Toyota", "Corolla", 90000, 2019, ItemCondition.USED);
        ShowroomVehicle sv = new ShowroomVehicle(v, 1);
        CarShowroom showroom = new CarShowroom("Salon F", 5);
        showroom.addProduct(v);

        when(showroomService.findByName("Salon F")).thenReturn(showroom);

        mockMvc.perform(delete("/api/carshowroom/Salon F/vehicle/Toyota Corolla"))
                .andExpect(status().isOk())
                .andExpect(content().string("Usunięto 'Toyota Corolla' z salonu 'Salon F'."));

        verify(showroomService).update(any(CarShowroom.class));
    }

    @Test
    void testDeleteShowroom_success() throws Exception {
        CarShowroom showroom = new CarShowroom("Salon G", 5);

        when(showroomService.findByName("Salon G")).thenReturn(showroom);

        mockMvc.perform(delete("/api/carshowroom/Salon G"))
                .andExpect(status().isOk())
                .andExpect(content().string("Usunięto salon: Salon G"));

        verify(showroomService).delete(any(CarShowroom.class));
    }

    @Test
    void testExportCsv_success() throws Exception {
        CarShowroom showroom = new CarShowroom("Salon H", 5);

        when(showroomService.findByName("Salon H")).thenReturn(showroom);

        mockMvc.perform(get("/api/carshowroom/Salon H/csv"))
                .andExpect(status().isOk())
                .andExpect(content().string("Eksportowano do pliku: Salon H.csv"));

        verify(csvService).exportToCsv(showroom, "Salon H.csv");
    }
}
