package com.cms;

import com.cms.controller.CustomerController;
import com.cms.dto.*;
import com.cms.service.BulkImportService;
import com.cms.service.CustomerService;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.util.Collections;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(CustomerController.class)
@org.springframework.test.context.ActiveProfiles("test")
class CustomerControllerTest {

    @Autowired private MockMvc mockMvc;
    @MockBean  private CustomerService customerService;
    @MockBean  private BulkImportService bulkImportService;

    private ObjectMapper mapper;
    private CustomerResponse sampleResponse;

    @BeforeEach
    void setUp() {
        mapper = new ObjectMapper();
        mapper.registerModule(new JavaTimeModule());

        sampleResponse = CustomerResponse.builder()
                .id(1L)
                .name("Amal Perera")
                .dateOfBirth(LocalDate.of(1990, 3, 15))
                .nicNumber("900745123V")
                .mobileNumbers(Collections.emptyList())
                .addresses(Collections.emptyList())
                .familyMembers(Collections.emptyList())
                .build();
    }

    @Test
    void POST_customers_shouldReturn201_onSuccess() throws Exception {
        when(customerService.create(any())).thenReturn(sampleResponse);

        CustomerRequest req = CustomerRequest.builder()
                .name("Amal Perera")
                .dateOfBirth(LocalDate.of(1990, 3, 15))
                .nicNumber("900745123V")
                .build();

        mockMvc.perform(post("/api/customers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(mapper.writeValueAsString(req)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("Amal Perera"))
                .andExpect(jsonPath("$.nicNumber").value("900745123V"));
    }

    @Test
    void POST_customers_shouldReturn400_whenNameMissing() throws Exception {
        CustomerRequest req = CustomerRequest.builder()
                .dateOfBirth(LocalDate.of(1990, 3, 15))
                .nicNumber("900745123V")
                .build();

        mockMvc.perform(post("/api/customers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(mapper.writeValueAsString(req)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void GET_customers_id_shouldReturn200() throws Exception {
        when(customerService.getById(1L)).thenReturn(sampleResponse);

        mockMvc.perform(get("/api/customers/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1));
    }

    @Test
    void GET_customers_shouldReturnPagedList() throws Exception {
        PageResponse<CustomerSummary> page = PageResponse.<CustomerSummary>builder()
                .content(Collections.singletonList(
                        CustomerSummary.builder().id(1L).name("Amal").build()))
                .page(0).size(20).totalElements(1).totalPages(1)
                .build();
        when(customerService.list(0, 20, null)).thenReturn(page);

        mockMvc.perform(get("/api/customers?page=0&size=20"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(1));
    }

    @Test
    void PUT_customers_id_shouldReturn200_onUpdate() throws Exception {
        when(customerService.update(eq(1L), any())).thenReturn(sampleResponse);

        CustomerRequest req = CustomerRequest.builder()
                .name("Amal Updated")
                .dateOfBirth(LocalDate.of(1990, 3, 15))
                .nicNumber("900745123V")
                .build();

        mockMvc.perform(put("/api/customers/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(mapper.writeValueAsString(req)))
                .andExpect(status().isOk());
    }

    @Test
    void DELETE_customers_id_shouldReturn204() throws Exception {
        mockMvc.perform(delete("/api/customers/1"))
                .andExpect(status().isNoContent());
    }
}
