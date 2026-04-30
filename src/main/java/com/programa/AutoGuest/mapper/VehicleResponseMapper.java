package com.programa.AutoGuest.mapper;

import com.programa.AutoGuest.dto.VehicleBrandResponse;
import com.programa.AutoGuest.dto.VehicleModelResponse;
import com.programa.AutoGuest.dto.VehicleResponse;
import com.programa.AutoGuest.entity.Customer;
import com.programa.AutoGuest.entity.Vehicle;
import com.programa.AutoGuest.entity.VehicleBrand;
import com.programa.AutoGuest.entity.VehicleModel;
import org.springframework.stereotype.Component;

@Component
public class VehicleResponseMapper {

    public VehicleResponse toVehicleResponse(Vehicle vehicle) {
        if (vehicle == null) {
            return null;
        }

        Customer customer = vehicle.getCustomer();
        VehicleModel model = vehicle.getModel();
        VehicleBrand brand = model != null ? model.getBrand() : null;

        return new VehicleResponse(
            vehicle.getId(),
            vehicle.getPlate(),
            customer != null ? customer.getId() : null,
            ResponseFormatters.formatCustomer(customer),
            model != null ? model.getId() : null,
            model != null ? model.getName() : null,
            brand != null ? brand.getId() : null,
            brand != null ? brand.getName() : null,
            vehicle.getManufactureYear(),
            vehicle.getColor(),
            vehicle.getMileage(),
            vehicle.getFuelType(),
            vehicle.getVin(),
            vehicle.getEngineNumber(),
            vehicle.getNotes()
        );
    }

    public VehicleBrandResponse toVehicleBrandResponse(VehicleBrand brand) {
        if (brand == null) {
            return null;
        }

        return new VehicleBrandResponse(
            brand.getId(),
            brand.getName()
        );
    }

    public VehicleModelResponse toVehicleModelResponse(VehicleModel model) {
        if (model == null) {
            return null;
        }

        VehicleBrand brand = model.getBrand();

        return new VehicleModelResponse(
            model.getId(),
            brand != null ? brand.getId() : null,
            brand != null ? brand.getName() : null,
            model.getName(),
            model.getYearFrom(),
            model.getYearTo()
        );
    }
}
