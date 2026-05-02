package com.cms;

import com.cms.dto.*;
import com.cms.exception.BusinessException;
import com.cms.model.Customer;
import com.cms.repository.CityRepository;
import com.cms.repository.CustomerRepository;
import com.cms.service.CustomerService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.*;

import java.time.LocalDate;
import java.util.*;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@org.springframework.test.context.ActiveProfiles("test")
class CustomerServiceTest {

    @Mock private CustomerRepository customerRepository;
    @Mock private CityRepository cityRepository;
    @InjectMocks private CustomerService customerService;

    private CustomerRequest validRequest;
    private Customer savedCustomer;

    @BeforeEach
    void setUp() {
        validRequest = CustomerRequest.builder()
                .name("Amal Perera")
                .dateOfBirth(LocalDate.of(1990, 3, 15))
                .nicNumber("900745123V")
                .mobileNumbers(Collections.emptyList())
                .addresses(Collections.emptyList())
                .familyMemberIds(Collections.emptyList())
                .build();

        savedCustomer = Customer.builder()
                .id(1L)
                .name("Amal Perera")
                .dateOfBirth(LocalDate.of(1990, 3, 15))
                .nicNumber("900745123V")
                .mobileNumbers(new ArrayList<>())
                .addresses(new ArrayList<>())
                .familyMembers(new ArrayList<>())
                .build();
    }

    // ── Create ───────────────────────────────────────────────

    @Test
    void create_shouldReturnResponse_whenValidRequest() {
        when(customerRepository.existsByNicNumber(any())).thenReturn(false);
        when(customerRepository.save(any())).thenReturn(savedCustomer);

        CustomerResponse response = customerService.create(validRequest);

        assertThat(response).isNotNull();
        assertThat(response.getName()).isEqualTo("Amal Perera");
        assertThat(response.getNicNumber()).isEqualTo("900745123V");
        verify(customerRepository).save(any(Customer.class));
    }

    @Test
    void create_shouldThrow_whenNicAlreadyExists() {
        when(customerRepository.existsByNicNumber("900745123V")).thenReturn(true);

        assertThatThrownBy(() -> customerService.create(validRequest))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("NIC number already exists");
    }

    // ── Update ───────────────────────────────────────────────

    @Test
    void update_shouldReturnUpdated_whenCustomerExists() {
        when(customerRepository.findById(1L)).thenReturn(Optional.of(savedCustomer));
        when(customerRepository.existsByNicNumberAndIdNot(any(), eq(1L))).thenReturn(false);
        when(customerRepository.save(any())).thenReturn(savedCustomer);

        CustomerResponse response = customerService.update(1L, validRequest);

        assertThat(response).isNotNull();
        verify(customerRepository).save(any());
    }

    @Test
    void update_shouldThrow_whenCustomerNotFound() {
        when(customerRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> customerService.update(99L, validRequest))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("Customer not found");
    }

    @Test
    void update_shouldThrow_whenNicTakenByOtherCustomer() {
        when(customerRepository.findById(1L)).thenReturn(Optional.of(savedCustomer));
        when(customerRepository.existsByNicNumberAndIdNot("900745123V", 1L)).thenReturn(true);

        assertThatThrownBy(() -> customerService.update(1L, validRequest))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("NIC number already used");
    }

    // ── Get ──────────────────────────────────────────────────

    @Test
    void getById_shouldReturnCustomer_whenExists() {
        when(customerRepository.findById(1L)).thenReturn(Optional.of(savedCustomer));

        CustomerResponse response = customerService.getById(1L);

        assertThat(response.getId()).isEqualTo(1L);
    }

    @Test
    void getById_shouldThrow_whenNotFound() {
        when(customerRepository.findById(any())).thenReturn(Optional.empty());

        assertThatThrownBy(() -> customerService.getById(1L))
                .isInstanceOf(BusinessException.class);
    }

    // ── List ─────────────────────────────────────────────────

    @Test
    void list_shouldReturnPagedResults() {
        Page<Customer> mockPage = new PageImpl<>(
                Collections.singletonList(savedCustomer),
                PageRequest.of(0, 20), 1);
        when(customerRepository.findAllWithSearch(isNull(), any(Pageable.class)))
                .thenReturn(mockPage);

        PageResponse<CustomerSummary> result = customerService.list(0, 20, null);

        assertThat(result.getTotalElements()).isEqualTo(1);
        assertThat(result.getContent()).hasSize(1);
        assertThat(result.getContent().get(0).getName()).isEqualTo("Amal Perera");
    }

    // ── Delete ───────────────────────────────────────────────

    @Test
    void delete_shouldSucceed_whenCustomerExists() {
        when(customerRepository.existsById(1L)).thenReturn(true);
        doNothing().when(customerRepository).deleteById(1L);

        assertThatCode(() -> customerService.delete(1L)).doesNotThrowAnyException();
        verify(customerRepository).deleteById(1L);
    }

    @Test
    void delete_shouldThrow_whenNotFound() {
        when(customerRepository.existsById(99L)).thenReturn(false);

        assertThatThrownBy(() -> customerService.delete(99L))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("Customer not found");
    }
}
