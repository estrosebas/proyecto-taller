package com.programa.AutoGuest.controller;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.programa.AutoGuest.entity.Branch;
import com.programa.AutoGuest.entity.Customer;
import com.programa.AutoGuest.entity.ProductCategory;
import com.programa.AutoGuest.entity.ServiceCategory;
import com.programa.AutoGuest.entity.Supplier;
import com.programa.AutoGuest.entity.Vehicle;
import com.programa.AutoGuest.entity.VehicleBrand;
import com.programa.AutoGuest.entity.VehicleModel;
import com.programa.AutoGuest.entity.enums.FuelType;
import com.programa.AutoGuest.repository.BranchRepository;
import com.programa.AutoGuest.repository.CustomerRepository;
import com.programa.AutoGuest.repository.ProductCategoryRepository;
import com.programa.AutoGuest.repository.ServiceCategoryRepository;
import com.programa.AutoGuest.repository.ServiceRepository;
import com.programa.AutoGuest.repository.SupplierRepository;
import com.programa.AutoGuest.repository.VehicleBrandRepository;
import com.programa.AutoGuest.repository.VehicleModelRepository;
import com.programa.AutoGuest.repository.VehicleRepository;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest(properties = {
    "spring.datasource.password=${AUTOGEST_DB_PASSWORD:1234}",
    "autogest.bootstrap.admin.email=admin@autogest.com",
    "autogest.bootstrap.admin.password=AdminTest1234!",
    "autogest.bootstrap.manager.email=manager@autogest.com",
    "autogest.bootstrap.manager.password=StaffTest1234!",
    "autogest.bootstrap.receptionist.email=recepcion@autogest.com",
    "autogest.bootstrap.receptionist.password=StaffTest1234!",
    "autogest.bootstrap.mechanic.email=mecanico@autogest.com",
    "autogest.bootstrap.mechanic.password=StaffTest1234!"
})
@AutoConfigureMockMvc
@Transactional
class MigratedCrudContractIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private BranchRepository branchRepository;

    @Autowired
    private CustomerRepository customerRepository;

    @Autowired
    private ProductCategoryRepository productCategoryRepository;

    @Autowired
    private ServiceCategoryRepository serviceCategoryRepository;

    @Autowired
    private ServiceRepository serviceRepository;

    @Autowired
    private SupplierRepository supplierRepository;

    @Autowired
    private VehicleBrandRepository vehicleBrandRepository;

    @Autowired
    private VehicleModelRepository vehicleModelRepository;

    @Autowired
    private VehicleRepository vehicleRepository;

    @Test
    void migratedControllersReturnValidationErrorsFromRequestDtos() throws Exception {
        mockMvc.perform(post("/api/vehicle-brands")
                .header(HttpHeaders.AUTHORIZATION, adminBasic())
                .contentType(MediaType.APPLICATION_JSON)
                .content("{}"))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.status").value(400))
            .andExpect(jsonPath("$.message", containsString("nombre")))
            .andExpect(jsonPath("$.path").value("/api/vehicle-brands"));
    }

    @Test
    void productCreateReturnsFlattenedResponseContract() throws Exception {
        String suffix = uniqueSuffix();
        ProductCategory category = createProductCategory("Filtros " + suffix);
        Supplier supplier = createSupplier("Proveedor " + suffix, "20" + suffix);

        String body = """
            {
              "categoryId": %d,
              "supplierId": %d,
              "sku": "SKU-%s",
              "name": "Filtro de aceite %s",
              "description": "Filtro premium",
              "unitPrice": 42.50,
              "costPrice": 30.00,
              "minimumStock": 4,
              "active": true
            }
            """.formatted(category.getId(), supplier.getId(), suffix, suffix);

        mockMvc.perform(post("/api/products")
                .header(HttpHeaders.AUTHORIZATION, adminBasic())
                .contentType(MediaType.APPLICATION_JSON)
                .content(body))
            .andExpect(status().isCreated())
            .andExpect(content().string(not(containsString("hibernateLazyInitializer"))))
            .andExpect(content().string(not(containsString("deletedAt"))))
            .andExpect(jsonPath("$.id").exists())
            .andExpect(jsonPath("$.categoryId").value(category.getId()))
            .andExpect(jsonPath("$.categoryName").value(category.getName()))
            .andExpect(jsonPath("$.supplierId").value(supplier.getId()))
            .andExpect(jsonPath("$.supplierName").value(supplier.getBusinessName()))
            .andExpect(jsonPath("$.sku").value("SKU-" + suffix))
            .andExpect(jsonPath("$.unitPrice").value(42.5))
            .andExpect(jsonPath("$.category").doesNotExist())
            .andExpect(jsonPath("$.supplier").doesNotExist());
    }

    @Test
    void appointmentCreateReturnsFlattenedResponseContract() throws Exception {
        String suffix = uniqueSuffix();
        Branch branch = createBranch("Central " + suffix);
        Customer customer = createCustomer(suffix);
        Vehicle vehicle = createVehicle(customer, suffix);
        com.programa.AutoGuest.entity.Service service = createService("Afinamiento " + suffix);

        String body = """
            {
              "branchId": %d,
              "customerId": %d,
              "vehicleId": %d,
              "serviceId": %d,
              "scheduledDate": "2026-05-05",
              "startTime": "09:00:00",
              "endTime": "10:30:00",
              "status": "CONFIRMED",
              "reason": "Revision preventiva",
              "notes": "Cliente espera en sala"
            }
            """.formatted(branch.getId(), customer.getId(), vehicle.getId(), service.getId());

        mockMvc.perform(post("/api/appointments")
                .header(HttpHeaders.AUTHORIZATION, adminBasic())
                .contentType(MediaType.APPLICATION_JSON)
                .content(body))
            .andExpect(status().isCreated())
            .andExpect(content().string(not(containsString("hibernateLazyInitializer"))))
            .andExpect(content().string(not(containsString("deletedAt"))))
            .andExpect(jsonPath("$.id").exists())
            .andExpect(jsonPath("$.branchId").value(branch.getId()))
            .andExpect(jsonPath("$.branchName").value(branch.getName()))
            .andExpect(jsonPath("$.customerId").value(customer.getId()))
            .andExpect(jsonPath("$.customerName").value(customer.getFirstName() + " " + customer.getLastName()))
            .andExpect(jsonPath("$.vehicleId").value(vehicle.getId()))
            .andExpect(jsonPath("$.vehiclePlate").value(vehicle.getPlate()))
            .andExpect(jsonPath("$.vehicleName").value(vehicle.getModel().getBrand().getName() + " " + vehicle.getModel().getName()))
            .andExpect(jsonPath("$.serviceId").value(service.getId()))
            .andExpect(jsonPath("$.serviceName").value(service.getName()))
            .andExpect(jsonPath("$.status").value("CONFIRMED"))
            .andExpect(jsonPath("$.customer").doesNotExist())
            .andExpect(jsonPath("$.vehicle").doesNotExist())
            .andExpect(jsonPath("$.service").doesNotExist());
    }

    @Test
    void appointmentCreateRejectsVehicleThatDoesNotBelongToCustomer() throws Exception {
        String suffix = uniqueSuffix();
        Customer owner = createCustomer("OWNER-" + suffix);
        Customer anotherCustomer = createCustomer("OTHER-" + suffix);
        Vehicle vehicle = createVehicle(owner, suffix);

        String body = """
            {
              "customerId": %d,
              "vehicleId": %d,
              "scheduledDate": "2026-05-05",
              "startTime": "09:00:00"
            }
            """.formatted(anotherCustomer.getId(), vehicle.getId());

        mockMvc.perform(post("/api/appointments")
                .header(HttpHeaders.AUTHORIZATION, adminBasic())
                .contentType(MediaType.APPLICATION_JSON)
                .content(body))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.message", containsString("vehiculo no pertenece")));
    }

    private Branch createBranch(String name) {
        Branch branch = new Branch();
        branch.setName(name);
        branch.setActive(true);
        return branchRepository.saveAndFlush(branch);
    }

    private ProductCategory createProductCategory(String name) {
        ProductCategory category = new ProductCategory();
        category.setName(name);
        category.setDescription("Categoria de prueba");
        return productCategoryRepository.saveAndFlush(category);
    }

    private Supplier createSupplier(String businessName, String ruc) {
        Supplier supplier = new Supplier();
        supplier.setBusinessName(businessName);
        supplier.setRuc(ruc);
        supplier.setEmail("proveedor-" + uniqueSuffix() + "@autogest.test");
        return supplierRepository.saveAndFlush(supplier);
    }

    private Customer createCustomer(String suffix) {
        Customer customer = new Customer();
        customer.setFirstName("Cliente");
        customer.setLastName(suffix);
        customer.setPhone("999" + suffix.substring(0, 6));
        customer.setEmail("cliente-" + suffix + "@autogest.test");
        customer.setActive(true);
        return customerRepository.saveAndFlush(customer);
    }

    private Vehicle createVehicle(Customer customer, String suffix) {
        VehicleBrand brand = new VehicleBrand();
        brand.setName("Marca " + suffix);
        brand = vehicleBrandRepository.saveAndFlush(brand);

        VehicleModel model = new VehicleModel();
        model.setBrand(brand);
        model.setName("Modelo " + suffix);
        model.setYearFrom(2020);
        model = vehicleModelRepository.saveAndFlush(model);

        Vehicle vehicle = new Vehicle();
        vehicle.setCustomer(customer);
        vehicle.setModel(model);
        vehicle.setPlate("T" + suffix.substring(0, 7));
        vehicle.setManufactureYear(2024);
        vehicle.setMileage(1200);
        vehicle.setFuelType(FuelType.GASOLINE);
        return vehicleRepository.saveAndFlush(vehicle);
    }

    private com.programa.AutoGuest.entity.Service createService(String name) {
        ServiceCategory category = new ServiceCategory();
        category.setName("Servicios " + uniqueSuffix());
        category = serviceCategoryRepository.saveAndFlush(category);

        com.programa.AutoGuest.entity.Service service = new com.programa.AutoGuest.entity.Service();
        service.setCategory(category);
        service.setName(name);
        service.setBasePrice(java.math.BigDecimal.valueOf(150));
        service.setEstimatedMinutes(90);
        service.setActive(true);
        return serviceRepository.saveAndFlush(service);
    }

    private String adminBasic() {
        return basic("admin@autogest.com", "AdminTest1234!");
    }

    private String basic(String username, String password) {
        String token = username + ":" + password;
        return "Basic " + Base64.getEncoder().encodeToString(token.getBytes(StandardCharsets.UTF_8));
    }

    private String uniqueSuffix() {
        return UUID.randomUUID().toString().replace("-", "").substring(0, 10);
    }
}
