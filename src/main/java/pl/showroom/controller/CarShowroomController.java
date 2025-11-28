package pl.showroom.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import pl.showroom.dto.CarShowroomDto;
import pl.showroom.dto.ShowroomVehicleDto;
import pl.showroom.dto.VehicleDto;
import pl.showroom.exceptions.DuplicateShowroomException;
import pl.showroom.model.*;
import pl.showroom.service.CarShowroomService;
import pl.showroom.service.CsvService;
import pl.showroom.service.RatingService;
import pl.showroom.service.VehicleService;
import pl.showroom.utils.HibernateUtil;

import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/api")
public class CarShowroomController {

    private final CarShowroomService showroomService = new CarShowroomService(HibernateUtil.getSessionFactory());
    private final RatingService ratingService = new RatingService();
    private final CsvService csvService = new CsvService();
    private final VehicleService vehicleService = new VehicleService();

    @PostMapping("/carshowroom/{name}/vehicle")
    public ResponseEntity<String> addVehicleToShowroom(
            @PathVariable String name,
            @RequestBody Vehicle vehicle) {

        CarShowroom showroom = showroomService.findByName(name);
        if (showroom == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Salon '" + name + "' nie istnieje.");
        }

        try {
            vehicle.setShowroom(showroom);
            showroom.addProduct(vehicle);           // może rzucić ShowroomCapacityExceededException
            vehicleService.save(vehicle);           // zapisz pojazd
            showroomService.update(showroom);       // zaktualizuj salon

            return ResponseEntity.status(HttpStatus.CREATED)
                    .body("Pojazd dodany do salonu: " + name);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body("Błąd dodawania pojazdu: " + e.getMessage());
        }
    }


    @PostMapping("/carshowroom")
    public ResponseEntity<String> addShowroom(@RequestBody CarShowroom showroom) {
        if (showroomService.findByName(showroom.getName()) != null) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body("Salon już istnieje.");
        }
        showroomService.save(showroom);
        return ResponseEntity.status(HttpStatus.CREATED).body("Dodano salon.");
    }

    @GetMapping("/carshowrooms")
    public ResponseEntity<List<CarShowroomDto>> getAllShowrooms() {
        List<CarShowroom> showrooms = showroomService.getAll();

        List<CarShowroomDto> dtos = showrooms.stream().map(s -> {
            List<VehicleDto> vehicles = s.getVehicles().stream().map(sv -> {
                Vehicle v = sv.getVehicle();
                return new VehicleDto(
                        v.getBrand(),
                        v.getModel(),
                        v.getPrice(),
                        v.getYear(),
                        v.getCondition().toString(),
                        sv.getQuantity()
                );
            }).toList();

            return new CarShowroomDto(
                    s.getName(),
                    s.getMaxCapacity(),
                    s.getOccupancy(),
                    vehicles
            );
        }).toList();

        return ResponseEntity.ok(dtos);
    }
    @GetMapping("/carshowroom/{name}")
    public ResponseEntity<CarShowroomDto> getShowroomContent(@PathVariable String name) {
        CarShowroom showroom = showroomService.findByName(name);
        if (showroom == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .build();
        }

        List<VehicleDto> vehicles = showroom.getVehicles().stream()
                .filter(sv -> sv.getVehicle() != null)
                .map(sv -> {
                    Vehicle v = sv.getVehicle();
                    return new VehicleDto(
                            v.getBrand(),
                            v.getModel(),
                            v.getPrice(),
                            v.getYear(),
                            v.getCondition().toString(),
                            sv.getQuantity()
                    );
                }).toList();

        CarShowroomDto dto = new CarShowroomDto(
                showroom.getName(),
                showroom.getMaxCapacity(),
                showroom.getOccupancy(),
                vehicles
        );

        return ResponseEntity.ok(dto);
    }

    @GetMapping("/carshowrooms/empty")
    public ResponseEntity<List<String>> getEmptyShowrooms() {
        List<String> empty = showroomService.getAll().stream()
                .filter(s -> s.getVehicles().isEmpty())
                .map(CarShowroom::getName)
                .toList();
        return ResponseEntity.ok(empty);
    }

    @PostMapping("/carshowroom/{showroomName}/rating")
    public ResponseEntity<String> addRatingToShowroom(
            @PathVariable String showroomName,
            @RequestBody Rating rating) {

        CarShowroom showroom = showroomService.findByName(showroomName);
        if (showroom == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Salon '" + showroomName + "' nie istnieje.");
        }

        rating.setShowroom(showroom);
        showroom.getRatings().add(rating);
        ratingService.save(rating);

        return ResponseEntity.ok("Dodano ocenę: " + rating.getValue());
    }

    @GetMapping("/carshowroom/{name}/csv")
    public ResponseEntity<String> exportCsv(@PathVariable String name) {
        CarShowroom showroom = showroomService.findByName(name);
        if (showroom == null) return ResponseEntity.notFound().build();

        String filePath = name + ".csv";
        csvService.exportToCsv(showroom, filePath);
        return ResponseEntity.ok("Eksportowano do pliku: " + filePath);
    }
    @GetMapping("/carshowroom/{name}/rating")
    public ResponseEntity<Double> getAverageRating(@PathVariable String name) {
        CarShowroom showroom = showroomService.findByName(name);
        if (showroom == null) return ResponseEntity.notFound().build();
        return ResponseEntity.ok(ratingService.getAverageRatingFromDb(showroom));
    }


    @GetMapping("/carshowroom/{name}/fill")
    public ResponseEntity<Double> getFill(@PathVariable String name) {
        CarShowroom showroom = showroomService.findByName(name);
        if (showroom == null) return ResponseEntity.notFound().build();
        return ResponseEntity.ok(showroom.getOccupancy());
    }

    @GetMapping("/carshowrooms/top3")
    public ResponseEntity<List<CarShowroomDto>> getTop3() {
        List<CarShowroomDto> top3 = showroomService.getAll().stream()
                .sorted((a, b) -> Double.compare(b.getOccupancy(), a.getOccupancy()))
                .limit(3)
                .map(s -> new CarShowroomDto(
                        s.getName(),
                        s.getMaxCapacity(),
                        s.getOccupancy(),
                        s.getVehicles().stream()
                                .filter(sv -> sv.getVehicle() != null)
                                .map(sv -> {
                                    Vehicle v = sv.getVehicle();
                                    return new VehicleDto(
                                            v.getBrand(),
                                            v.getModel(),
                                            v.getPrice(),
                                            v.getYear(),
                                            v.getCondition().toString(),
                                            sv.getQuantity()
                                    );
                                })
                                .toList()
                ))
                .toList();

        return ResponseEntity.ok(top3);
    }



    @GetMapping("/vehicle/type/{condition}")
    public ResponseEntity<List<Vehicle>> getVehiclesByCondition(@PathVariable ItemCondition condition) {
        List<Vehicle> result = new ArrayList<>();

        for (CarShowroom showroom : showroomService.getAll()) {
            for (ShowroomVehicle sv : showroom.getVehicles()) {
                Vehicle v = sv.getVehicle();
                if (v.getCondition() == condition) {
                    result.add(v);
                }
            }
        }

        return ResponseEntity.ok(result);
    }

    @DeleteMapping("/carshowroom/{showroomName}/vehicle/{vehicleName}")
    public ResponseEntity<String> deleteVehicleByFullName(
            @PathVariable String showroomName,
            @PathVariable String vehicleName) {

        CarShowroom showroom = showroomService.findByName(showroomName);
        if (showroom == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Salon '" + showroomName + "' nie istnieje.");
        }

        List<ShowroomVehicle> toRemove = showroom.getVehicles().stream()
                .filter(sv -> {
                    Vehicle v = sv.getVehicle();
                    return v != null &&
                            (v.getBrand() + " " + v.getModel()).equalsIgnoreCase(vehicleName);
                })
                .toList();

        if (toRemove.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Nie znaleziono pojazdu '" + vehicleName + "' w salonie '" + showroomName + "'.");
        }

        showroom.getVehicles().removeAll(toRemove);
        showroomService.update(showroom);

        return ResponseEntity.ok("Usunięto '" + vehicleName + "' z salonu '" + showroomName + "'.");
    }
    @DeleteMapping("/carshowroom/{name}")
    public ResponseEntity<String> deleteShowroom(@PathVariable String name) {
        CarShowroom showroom = showroomService.findByName(name);
        if (showroom == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Salon '" + name + "' nie istnieje.");
        }

        showroomService.delete(showroom);
        return ResponseEntity.ok("Usunięto salon: " + name);
    }


}
