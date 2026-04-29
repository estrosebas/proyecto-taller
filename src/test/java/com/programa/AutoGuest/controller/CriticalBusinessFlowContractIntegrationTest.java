package com.programa.AutoGuest.controller;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.programa.AutoGuest.entity.ServiceCategory;
import com.programa.AutoGuest.entity.VehicleBrand;
import com.programa.AutoGuest.entity.VehicleModel;
import com.programa.AutoGuest.repository.ServiceCategoryRepository;
import com.programa.AutoGuest.repository.ServiceRepository;
import com.programa.AutoGuest.repository.VehicleBrandRepository;
import com.programa.AutoGuest.repository.VehicleModelRepository;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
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
class CriticalBusinessFlowContractIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ServiceCategoryRepository serviceCategoryRepository;

    @Autowired
    private ServiceRepository serviceRepository;

    @Autowired
    private VehicleBrandRepository vehicleBrandRepository;

    @Autowired
    private VehicleModelRepository vehicleModelRepository;

    @Test
    void customerVehicleWorkOrderAndInvoiceFlowKeepsStableContracts() throws Exception {
        String suffix = uniqueSuffix();
        VehicleModel model = createVehicleModel(suffix);
        com.programa.AutoGuest.entity.Service service = createService("Mantenimiento integral " + suffix);

        MvcResult customerResult = mockMvc.perform(post("/api/customers")
                .header(HttpHeaders.AUTHORIZATION, adminBasic())
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                      "firstName": " Lucia ",
                      "lastName": " Flores %s ",
                      "documentNumber": "D%s",
                      "phone": "999%s",
                      "email": "LUCI A.%s@AUTOGEST.TEST",
                      "address": "Av. Taller 123",
                      "active": true,
                      "notes": "Cliente de prueba integral"
                    }
                    """.formatted(suffix, suffix.substring(0, 8), suffix.substring(0, 6), suffix)))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.message", containsString("email")))
            .andReturn();

        customerResult = mockMvc.perform(post("/api/customers")
                .header(HttpHeaders.AUTHORIZATION, adminBasic())
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                      "firstName": " Lucia ",
                      "lastName": " Flores %s ",
                      "documentNumber": "D%s",
                      "phone": "999%s",
                      "email": "lucia.%s@autogest.test",
                      "address": "Av. Taller 123",
                      "active": true,
                      "notes": "Cliente de prueba integral"
                    }
                    """.formatted(suffix, suffix.substring(0, 8), suffix.substring(0, 6), suffix)))
            .andExpect(status().isCreated())
            .andExpect(content().string(not(containsString("deletedAt"))))
            .andExpect(jsonPath("$.id").exists())
            .andExpect(jsonPath("$.firstName").value("Lucia"))
            .andExpect(jsonPath("$.lastName").value("Flores " + suffix))
            .andExpect(jsonPath("$.fullName").value("Lucia Flores " + suffix))
            .andExpect(jsonPath("$.email").value("lucia." + suffix + "@autogest.test"))
            .andReturn();

        Long customerId = extractLong(customerResult, "id");
        String plate = "FX" + suffix.substring(0, 6).toUpperCase();

        MvcResult vehicleResult = mockMvc.perform(post("/api/vehicles")
                .header(HttpHeaders.AUTHORIZATION, adminBasic())
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                      "customerId": %d,
                      "modelId": %d,
                      "plate": " %s ",
                      "color": "Rojo",
                      "manufactureYear": 2024,
                      "mileage": 1200,
                      "fuelType": "GASOLINE",
                      "engineNumber": "ENG-%s"
                    }
                    """.formatted(customerId, model.getId(), plate.toLowerCase(), suffix)))
            .andExpect(status().isCreated())
            .andExpect(content().string(not(containsString("hibernateLazyInitializer"))))
            .andExpect(jsonPath("$.id").exists())
            .andExpect(jsonPath("$.customerId").value(customerId))
            .andExpect(jsonPath("$.customer").value("Lucia Flores " + suffix))
            .andExpect(jsonPath("$.modelId").value(model.getId()))
            .andExpect(jsonPath("$.brand").value(model.getBrand().getName()))
            .andExpect(jsonPath("$.plate").value(plate))
            .andReturn();

        Long vehicleId = extractLong(vehicleResult, "id");

        MvcResult workOrderResult = mockMvc.perform(post("/api/work-orders")
                .header(HttpHeaders.AUTHORIZATION, adminBasic())
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                      "vehicleId": %d,
                      "receptionDate": "2026-05-10T09:00:00",
                      "promisedDate": "2026-05-11T18:00:00",
                      "odometer": 1250,
                      "customerComplaint": "Ruido al frenar",
                      "diagnosis": "Revision completa",
                      "services": [
                        {
                          "serviceId": %d,
                          "quantity": 1,
                          "unitPrice": 180.00,
                          "discount": 0,
                          "notes": "Servicio principal"
                        }
                      ]
                    }
                    """.formatted(vehicleId, service.getId())))
            .andExpect(status().isCreated())
            .andExpect(content().string(not(containsString("deletedAt"))))
            .andExpect(jsonPath("$.id").exists())
            .andExpect(jsonPath("$.orderNumber").exists())
            .andExpect(jsonPath("$.plate").value(plate))
            .andExpect(jsonPath("$.customer").value("Lucia Flores " + suffix))
            .andExpect(jsonPath("$.status").value("PENDING"))
            .andExpect(jsonPath("$.services[0]").value(service.getName()))
            .andExpect(jsonPath("$.estimatedCost").value(180.0))
            .andReturn();

        Long workOrderId = extractLong(workOrderResult, "id");
        String orderNumber = extractString(workOrderResult, "orderNumber");

        mockMvc.perform(patch("/api/work-orders/{id}/complete", workOrderId)
                .header(HttpHeaders.AUTHORIZATION, adminBasic())
                .param("finalCost", "205.00")
                .param("observations", "Trabajo terminado"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.id").value(workOrderId))
            .andExpect(jsonPath("$.status").value("COMPLETED"))
            .andExpect(jsonPath("$.finalCost").value(205.0))
            .andExpect(jsonPath("$.observations").value("Trabajo terminado"));

        MvcResult invoiceResult = mockMvc.perform(post("/api/invoices")
                .header(HttpHeaders.AUTHORIZATION, adminBasic())
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                      "workOrderId": %d,
                      "customerId": %d,
                      "invoiceNumber": "F%s",
                      "issueDate": "2026-05-12T10:00:00",
                      "dueDate": "2026-05-20",
                      "status": "ISSUED",
                      "subtotal": 205.00,
                      "discountTotal": 5.00,
                      "taxTotal": 36.00,
                      "notes": "Factura de flujo critico"
                    }
                    """.formatted(workOrderId, customerId, suffix.substring(0, 8))))
            .andExpect(status().isCreated())
            .andExpect(content().string(not(containsString("deletedAt"))))
            .andExpect(jsonPath("$.id").exists())
            .andExpect(jsonPath("$.workOrderId").value(workOrderId))
            .andExpect(jsonPath("$.workOrderNumber").value(orderNumber))
            .andExpect(jsonPath("$.customerId").value(customerId))
            .andExpect(jsonPath("$.customer").value("Lucia Flores " + suffix))
            .andExpect(jsonPath("$.status").value("ISSUED"))
            .andExpect(jsonPath("$.subtotal").value(205.0))
            .andExpect(jsonPath("$.discountTotal").value(5.0))
            .andExpect(jsonPath("$.taxTotal").value(36.0))
            .andExpect(jsonPath("$.total").value(236.0))
            .andReturn();

        Long invoiceId = extractLong(invoiceResult, "id");

        mockMvc.perform(get("/api/customers/{id}/vehicles?page=1&size=5", customerId)
                .header(HttpHeaders.AUTHORIZATION, adminBasic()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.content[0].id").value(vehicleId))
            .andExpect(jsonPath("$.content[0].plate").value(plate));

        mockMvc.perform(get("/api/vehicles/{id}/work-orders?page=1&size=5", vehicleId)
                .header(HttpHeaders.AUTHORIZATION, adminBasic()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.content[0].id").value(workOrderId))
            .andExpect(jsonPath("$.content[0].orderNumber").value(orderNumber));

        mockMvc.perform(get("/api/invoices/{id}", invoiceId)
                .header(HttpHeaders.AUTHORIZATION, adminBasic()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.id").value(invoiceId))
            .andExpect(jsonPath("$.workOrderNumber").value(orderNumber))
            .andExpect(jsonPath("$.total").value(236.0));
    }

    @Test
    void vehicleFlowRejectsDuplicatePlateWithContractError() throws Exception {
        String suffix = uniqueSuffix();
        VehicleModel model = createVehicleModel(suffix);
        Long customerId = createCustomerViaApi(suffix);
        String plate = "DP" + suffix.substring(0, 6).toUpperCase();
        String body = vehicleBody(customerId, model.getId(), plate);

        mockMvc.perform(post("/api/vehicles")
                .header(HttpHeaders.AUTHORIZATION, adminBasic())
                .contentType(MediaType.APPLICATION_JSON)
                .content(body))
            .andExpect(status().isCreated());

        mockMvc.perform(post("/api/vehicles")
                .header(HttpHeaders.AUTHORIZATION, adminBasic())
                .contentType(MediaType.APPLICATION_JSON)
                .content(body))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.status").value(400))
            .andExpect(jsonPath("$.message", containsString("Ya existe un vehiculo registrado")));
    }

    @Test
    void workOrderFlowRequiresAtLeastOneService() throws Exception {
        String suffix = uniqueSuffix();
        VehicleModel model = createVehicleModel(suffix);
        Long customerId = createCustomerViaApi(suffix);
        Long vehicleId = createVehicleViaApi(customerId, model.getId(), "WS" + suffix.substring(0, 6).toUpperCase());

        mockMvc.perform(post("/api/work-orders")
                .header(HttpHeaders.AUTHORIZATION, adminBasic())
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                      "vehicleId": %d,
                      "odometer": 1200,
                      "services": []
                    }
                    """.formatted(vehicleId)))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.status").value(400))
            .andExpect(jsonPath("$.message", containsString("al menos un servicio")));
    }

    @Test
    void invoiceFlowRejectsInvalidBusinessStates() throws Exception {
        String suffix = uniqueSuffix();
        Long customerId = createCustomerViaApi(suffix);

        mockMvc.perform(post("/api/invoices")
                .header(HttpHeaders.AUTHORIZATION, adminBasic())
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                      "customerId": %d,
                      "status": "PAID",
                      "subtotal": 100.00,
                      "discountTotal": 0,
                      "taxTotal": 18.00
                    }
                    """.formatted(customerId)))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.message", containsString("pagada mediante pagos")));

        mockMvc.perform(post("/api/invoices")
                .header(HttpHeaders.AUTHORIZATION, adminBasic())
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                      "customerId": %d,
                      "issueDate": "2026-05-12T10:00:00",
                      "dueDate": "2026-05-01",
                      "subtotal": 100.00,
                      "discountTotal": 0,
                      "taxTotal": 18.00
                    }
                    """.formatted(customerId)))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.message", containsString("vencimiento")));
    }

    private Long createCustomerViaApi(String suffix) throws Exception {
        MvcResult result = mockMvc.perform(post("/api/customers")
                .header(HttpHeaders.AUTHORIZATION, adminBasic())
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                      "firstName": "Cliente",
                      "lastName": "%s",
                      "documentNumber": "C%s",
                      "phone": "988%s",
                      "email": "cliente.%s@autogest.test",
                      "active": true
                    }
                    """.formatted(suffix, suffix.substring(0, 8), suffix.substring(0, 6), suffix)))
            .andExpect(status().isCreated())
            .andReturn();

        return extractLong(result, "id");
    }

    private Long createVehicleViaApi(Long customerId, Long modelId, String plate) throws Exception {
        MvcResult result = mockMvc.perform(post("/api/vehicles")
                .header(HttpHeaders.AUTHORIZATION, adminBasic())
                .contentType(MediaType.APPLICATION_JSON)
                .content(vehicleBody(customerId, modelId, plate)))
            .andExpect(status().isCreated())
            .andReturn();

        return extractLong(result, "id");
    }

    private String vehicleBody(Long customerId, Long modelId, String plate) {
        return """
            {
              "customerId": %d,
              "modelId": %d,
              "plate": "%s",
              "color": "Azul",
              "manufactureYear": 2024,
              "mileage": 1000,
              "fuelType": "GASOLINE"
            }
            """.formatted(customerId, modelId, plate);
    }

    private VehicleModel createVehicleModel(String suffix) {
        VehicleBrand brand = new VehicleBrand();
        brand.setName("Marca Critica " + suffix);
        brand = vehicleBrandRepository.saveAndFlush(brand);

        VehicleModel model = new VehicleModel();
        model.setBrand(brand);
        model.setName("Modelo Critico " + suffix);
        model.setYearFrom(2021);
        return vehicleModelRepository.saveAndFlush(model);
    }

    private com.programa.AutoGuest.entity.Service createService(String name) {
        ServiceCategory category = new ServiceCategory();
        category.setName("Categoria Critica " + uniqueSuffix());
        category = serviceCategoryRepository.saveAndFlush(category);

        com.programa.AutoGuest.entity.Service service = new com.programa.AutoGuest.entity.Service();
        service.setCategory(category);
        service.setName(name);
        service.setBasePrice(BigDecimal.valueOf(180));
        service.setEstimatedMinutes(120);
        service.setActive(true);
        return serviceRepository.saveAndFlush(service);
    }

    private Long extractLong(MvcResult result, String field) throws Exception {
        Matcher matcher = Pattern.compile("\"" + field + "\"\\s*:\\s*(\\d+)")
            .matcher(result.getResponse().getContentAsString());
        if (!matcher.find()) {
            throw new AssertionError("No se encontro el campo numerico: " + field);
        }
        return Long.valueOf(matcher.group(1));
    }

    private String extractString(MvcResult result, String field) throws Exception {
        Matcher matcher = Pattern.compile("\"" + field + "\"\\s*:\\s*\"([^\"]+)\"")
            .matcher(result.getResponse().getContentAsString());
        if (!matcher.find()) {
            throw new AssertionError("No se encontro el campo texto: " + field);
        }
        return matcher.group(1);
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
