package edu.yeditepe.comp301.vehicle.service;
import edu.yeditepe.comp301.vehicle.client.PartsInventoryClient;
import edu.yeditepe.comp301.vehicle.dto.*;
import edu.yeditepe.comp301.vehicle.entity.*;
import edu.yeditepe.comp301.vehicle.error.ApiException;
import edu.yeditepe.comp301.vehicle.repository.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;
@Service
@Transactional(readOnly=true)
public class AppointmentService {
    private final CustomerRepository customers;
    private final VehicleRepository vehicles;
    private final ServiceAppointmentRepository appointments;
    private final PartsInventoryClient inventory;
    public AppointmentService(CustomerRepository c,VehicleRepository v,ServiceAppointmentRepository a,PartsInventoryClient i) {
        customers=c; vehicles=v; appointments=a; inventory=i;
    }
    private Customer customer(Long id) {
        return customers.findById(id).orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND,"Customer not found: "+id));
    }
    private Vehicle vehicle(Long id) {
        return vehicles.findById(id).orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND,"Vehicle not found: "+id));
    }
    @Transactional
    public AppointmentResponse create(AppointmentRequest r) {
        Customer c=customer(r.customerId());
        Vehicle v=vehicle(r.vehicleId());
        if(!v.getCustomer().getId().equals(c.getId()))
            throw new ApiException(HttpStatus.BAD_REQUEST,"Vehicle does not belong to customer");
        // Combine repeated IDs for stock checks; retain separate requested descriptions in saved items.
        Map<Long,Integer> quantities=new LinkedHashMap<>();
        for(var item:r.items()) {
            try { quantities.merge(item.partId(),item.quantity(),Math::addExact); }
            catch(ArithmeticException e) { throw new ApiException(HttpStatus.BAD_REQUEST,"Requested quantity too large"); }
        }
        Map<Long,BigDecimal> prices=new HashMap<>();
        for(var entry:quantities.entrySet()) {
            Long id=entry.getKey();
            var part=inventory.getPart(id);
            var availability=inventory.checkAvailability(id,entry.getValue());
            if(!availability.available()) throw new ApiException(HttpStatus.CONFLICT,"Insufficient stock for part: "+id);
            if(part.unitPrice()==null || part.unitPrice().signum()<0)
                throw new ApiException(HttpStatus.SERVICE_UNAVAILABLE,"Invalid inventory price");
            prices.put(id,part.unitPrice());
        }
        ServiceAppointment a=new ServiceAppointment(r.appointmentDate(),"PENDING",c,v);
        BigDecimal total=BigDecimal.ZERO;
        for(var item:r.items()) {
            BigDecimal price=prices.get(item.partId());
            a.addItem(new AppointmentItem(item.description(),item.partId(),item.quantity(),price));
            total=total.add(price.multiply(BigDecimal.valueOf(item.quantity())));
        }
        a.setEstimatedTotal(total);
        return AppointmentResponse.from(appointments.saveAndFlush(a));
    }
    public AppointmentResponse get(Long id) {
        return AppointmentResponse.from(appointments.findById(id).orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND,"Appointment not found: "+id)));
    }
    public List<AppointmentResponse> byCustomer(Long id) {
        customer(id); return appointments.findByCustomerIdJpql(id).stream().map(AppointmentResponse::from).toList();
    }
    public List<AppointmentResponse> byVehicle(Long id) {
        vehicle(id); return appointments.findByVehicleOrdered(id).stream().map(AppointmentResponse::from).toList();
    }
    public BigDecimal totalForCustomer(Long id) { customer(id); return appointments.totalByCustomer(id); }
    public List<AppointmentResponse> byStatusAndDateAfter(String status, LocalDate after) {
        return appointments.findByStatusAndDateAfter(status,after).stream().map(AppointmentResponse::from).toList();
    }
}
