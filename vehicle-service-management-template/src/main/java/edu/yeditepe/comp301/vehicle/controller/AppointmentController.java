package edu.yeditepe.comp301.vehicle.controller;
import edu.yeditepe.comp301.vehicle.dto.*;
import edu.yeditepe.comp301.vehicle.service.AppointmentService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
import org.springframework.format.annotation.DateTimeFormat;
import java.util.List;
import java.math.BigDecimal;
import java.time.LocalDate;
@RestController
@RequestMapping("/api")
public class AppointmentController {
    private final AppointmentService s;
    public AppointmentController(AppointmentService s) {this.s=s;}
    @PostMapping("/appointments") @ResponseStatus(HttpStatus.CREATED)
    public AppointmentResponse create(@Valid @RequestBody AppointmentRequest r) {return s.create(r);}
    @GetMapping("/appointments/{id}")
    public AppointmentResponse get(@PathVariable Long id) {return s.get(id);}
    @GetMapping("/customers/{id}/appointments")
    public List<AppointmentResponse> customer(@PathVariable Long id) {return s.byCustomer(id);}
    @GetMapping("/vehicles/{id}/appointments")
    public List<AppointmentResponse> vehicle(@PathVariable Long id) {return s.byVehicle(id);}
    @GetMapping("/customers/{id}/appointments/total")
    public BigDecimal total(@PathVariable Long id) {return s.totalForCustomer(id);}
    @GetMapping("/appointments/search")
    public List<AppointmentResponse> search(@RequestParam String status,
        @RequestParam @DateTimeFormat(iso=DateTimeFormat.ISO.DATE) LocalDate afterDate) {
        return s.byStatusAndDateAfter(status,afterDate);
    }
}
