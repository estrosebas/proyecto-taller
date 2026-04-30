package com.programa.AutoGuest.mapper;

import com.programa.AutoGuest.entity.Customer;
import com.programa.AutoGuest.entity.User;
import com.programa.AutoGuest.entity.Vehicle;
import com.programa.AutoGuest.entity.VehicleBrand;
import com.programa.AutoGuest.entity.VehicleModel;

final class ResponseFormatters {

    private ResponseFormatters() {
    }

    static String formatCustomer(Customer customer) {
        if (customer == null) {
            return null;
        }
        return String.join(" ", nullToBlank(customer.getFirstName()), nullToBlank(customer.getLastName())).trim();
    }

    static String formatUser(User user) {
        if (user == null) {
            return null;
        }
        return String.join(" ", nullToBlank(user.getFirstName()), nullToBlank(user.getLastName())).trim();
    }

    static String formatVehicle(Vehicle vehicle) {
        if (vehicle == null) {
            return null;
        }

        VehicleModel model = vehicle.getModel();
        VehicleBrand brand = model != null ? model.getBrand() : null;
        return String.join(
            " ",
            brand != null ? nullToBlank(brand.getName()) : "",
            model != null ? nullToBlank(model.getName()) : ""
        ).trim();
    }

    private static String nullToBlank(String value) {
        return value != null ? value : "";
    }
}
