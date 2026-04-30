package com.programa.AutoGuest.mapper;

import com.programa.AutoGuest.dto.AppointmentResponse;
import com.programa.AutoGuest.entity.Appointment;
import com.programa.AutoGuest.entity.Branch;
import com.programa.AutoGuest.entity.Customer;
import com.programa.AutoGuest.entity.User;
import com.programa.AutoGuest.entity.Vehicle;
import org.springframework.stereotype.Component;

@Component
public class AppointmentResponseMapper {

    public AppointmentResponse toAppointmentResponse(Appointment appointment) {
        if (appointment == null) {
            return null;
        }

        Branch branch = appointment.getBranch();
        Customer customer = appointment.getCustomer();
        Vehicle vehicle = appointment.getVehicle();
        com.programa.AutoGuest.entity.Service service = appointment.getService();
        User assignedUser = appointment.getAssignedUser();

        return new AppointmentResponse(
            appointment.getId(),
            branch != null ? branch.getId() : null,
            branch != null ? branch.getName() : null,
            customer != null ? customer.getId() : null,
            ResponseFormatters.formatCustomer(customer),
            vehicle != null ? vehicle.getId() : null,
            vehicle != null ? vehicle.getPlate() : null,
            ResponseFormatters.formatVehicle(vehicle),
            service != null ? service.getId() : null,
            service != null ? service.getName() : null,
            assignedUser != null ? assignedUser.getId() : null,
            ResponseFormatters.formatUser(assignedUser),
            appointment.getScheduledDate(),
            appointment.getStartTime(),
            appointment.getEndTime(),
            appointment.getStatus(),
            appointment.getReason(),
            appointment.getNotes()
        );
    }
}
