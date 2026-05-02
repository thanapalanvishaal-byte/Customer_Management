package com.cms.service;

import com.cms.dto.*;
import com.cms.exception.BusinessException;
import com.cms.model.*;
import com.cms.repository.CityRepository;
import com.cms.repository.CustomerRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CustomerService {

    private final CustomerRepository customerRepository;
    private final CityRepository cityRepository;

    // ── Create ───────────────────────────────────────────────

    @Transactional
    public CustomerResponse create(CustomerRequest req) {
        if (customerRepository.existsByNicNumber(req.getNicNumber())) {
            throw new BusinessException("NIC number already exists: " + req.getNicNumber());
        }
        Customer customer = buildCustomer(new Customer(), req);
        return toResponse(customerRepository.save(customer));
    }

    // ── Update ───────────────────────────────────────────────

    @Transactional
    public CustomerResponse update(Long id, CustomerRequest req) {
        Customer customer = customerRepository.findById(id)
                .orElseThrow(() -> new BusinessException("Customer not found: " + id));
        if (customerRepository.existsByNicNumberAndIdNot(req.getNicNumber(), id)) {
            throw new BusinessException("NIC number already used by another customer: " + req.getNicNumber());
        }
        buildCustomer(customer, req);
        return toResponse(customerRepository.save(customer));
    }

    // ── Get single ───────────────────────────────────────────

    public CustomerResponse getById(Long id) {
        Customer customer = customerRepository.findById(id)
                .orElseThrow(() -> new BusinessException("Customer not found: " + id));
        return toResponse(customer);
    }

    // ── List with pagination & search ────────────────────────

    public PageResponse<CustomerSummary> list(int page, int size, String search) {
        String searchParam = (search == null || search.trim().isEmpty()) ? null : search.trim();
        Page<Customer> pageResult = customerRepository.findAllWithSearch(
                searchParam,
                PageRequest.of(page, size, Sort.by("name").ascending())
        );
        List<CustomerSummary> summaries = pageResult.getContent().stream()
                .map(this::toSummary)
                .collect(Collectors.toList());
        return PageResponse.<CustomerSummary>builder()
                .content(summaries)
                .page(page)
                .size(size)
                .totalElements(pageResult.getTotalElements())
                .totalPages(pageResult.getTotalPages())
                .build();
    }

    // ── Delete ───────────────────────────────────────────────

    @Transactional
    public void delete(Long id) {
        if (!customerRepository.existsById(id)) {
            throw new BusinessException("Customer not found: " + id);
        }
        customerRepository.deleteById(id);
    }

    // ── Helpers ──────────────────────────────────────────────

    private Customer buildCustomer(Customer customer, CustomerRequest req) {
        customer.setName(req.getName());
        customer.setDateOfBirth(req.getDateOfBirth());
        customer.setNicNumber(req.getNicNumber());

        // Mobile numbers
        customer.getMobileNumbers().clear();
        if (req.getMobileNumbers() != null) {
            req.getMobileNumbers().forEach(m -> {
                MobileNumber mn = new MobileNumber();
                mn.setCustomer(customer);
                mn.setNumber(m.getNumber());
                customer.getMobileNumbers().add(mn);
            });
        }

        // Addresses
        customer.getAddresses().clear();
        if (req.getAddresses() != null) {
            req.getAddresses().forEach(a -> {
                City city = cityRepository.findById(a.getCityId())
                        .orElseThrow(() -> new BusinessException("City not found: " + a.getCityId()));
                Address addr = new Address();
                addr.setCustomer(customer);
                addr.setAddressLine1(a.getAddressLine1());
                addr.setAddressLine2(a.getAddressLine2());
                addr.setCity(city);
                customer.getAddresses().add(addr);
            });
        }

        // Family members
        customer.getFamilyMembers().clear();
        if (req.getFamilyMemberIds() != null && !req.getFamilyMemberIds().isEmpty()) {
            List<Customer> members = customerRepository.findAllByIdIn(req.getFamilyMemberIds());
            members.forEach(fm -> {
                FamilyMember familyMember = new FamilyMember();
                familyMember.setCustomer(customer);
                familyMember.setFamilyMemberCustomer(fm);
                customer.getFamilyMembers().add(familyMember);
            });
        }

        return customer;
    }

    CustomerResponse toResponse(Customer c) {
        List<String> mobiles = c.getMobileNumbers().stream()
                .map(MobileNumber::getNumber)
                .collect(Collectors.toList());

        List<AddressResponse> addresses = c.getAddresses().stream()
                .map(a -> AddressResponse.builder()
                        .id(a.getId())
                        .addressLine1(a.getAddressLine1())
                        .addressLine2(a.getAddressLine2())
                        .cityId(a.getCity().getId())
                        .cityName(a.getCity().getName())
                        .countryName(a.getCity().getCountry().getName())
                        .build())
                .collect(Collectors.toList());

        List<FamilyMemberSummary> familyMembers = c.getFamilyMembers().stream()
                .map(fm -> FamilyMemberSummary.builder()
                        .id(fm.getFamilyMemberCustomer().getId())
                        .name(fm.getFamilyMemberCustomer().getName())
                        .nicNumber(fm.getFamilyMemberCustomer().getNicNumber())
                        .build())
                .collect(Collectors.toList());

        return CustomerResponse.builder()
                .id(c.getId())
                .name(c.getName())
                .dateOfBirth(c.getDateOfBirth())
                .nicNumber(c.getNicNumber())
                .mobileNumbers(mobiles)
                .addresses(addresses)
                .familyMembers(familyMembers)
                .createdAt(c.getCreatedAt())
                .updatedAt(c.getUpdatedAt())
                .build();
    }

    private CustomerSummary toSummary(Customer c) {
        String primaryMobile = c.getMobileNumbers().isEmpty()
                ? null : c.getMobileNumbers().get(0).getNumber();
        return CustomerSummary.builder()
                .id(c.getId())
                .name(c.getName())
                .dateOfBirth(c.getDateOfBirth())
                .nicNumber(c.getNicNumber())
                .primaryMobile(primaryMobile)
                .build();
    }
}
