package org.example.customerservice.customer.service;

import org.example.customerservice.customer.client.BookingClient;
import org.example.customerservice.customer.model.Customer;
import org.example.customerservice.customer.repository.CustomerRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CustomerServiceTest {

    @Mock
    private CustomerRepository customerRepository;

    @Mock
    private BookingClient bookingClient;

    @InjectMocks
    private CustomerService customerService;

    @Test
    void deleteCustomerWithActiveBooking() {
        long customerId = 1L;
        Customer customer = new Customer();
        customer.setId(customerId);

        when(customerRepository.findById(customerId)).thenReturn(Optional.of(customer));
        when(bookingClient.hasActiveBookings(customerId)).thenReturn(true);

        ResponseStatusException error = assertThrows(ResponseStatusException.class,
                () -> customerService.deleteCustomer(customerId));

        assertEquals(HttpStatus.BAD_REQUEST, error.getStatusCode());
        verify(bookingClient).hasActiveBookings(customerId);
        verify(customerRepository, never()).delete(any(Customer.class));
    }
}
