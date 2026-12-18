package com.example.order;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyDouble;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

/**
 * Unit tests for OrderService. The payment gateway is a Mockito mock,
 * so no real payment is ever made.
 */
@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

    private static final String CUSTOMER = "202210867";
    private static final double DELTA = 0.001;

    @Mock
    private PaymentGateway gateway;

    private OrderService service;

    @BeforeEach
    void setUp() {
        service = new OrderService(gateway);
    }

    // ---------- happy path ----------

    @Test
    @DisplayName("successful checkout returns PAID and the correct total")
    void successfulCheckoutIsPaid() {
        when(gateway.charge(anyString(), anyDouble())).thenReturn(true);

        Order order = service.checkout(CUSTOMER, 2, 30);

        assertEquals("PAID", order.getStatus());
        assertEquals(60.0, order.getTotal(), DELTA);
        assertEquals(CUSTOMER, order.getCustomerId());
        assertNotNull(order.getId());
        verify(gateway).charge(CUSTOMER, 60.0);
    }

    @Test
    @DisplayName("declined payment returns FAILED")
    void declinedPaymentIsFailed() {
        when(gateway.charge(anyString(), anyDouble())).thenReturn(false);

        Order order = service.checkout(CUSTOMER, 2, 30);

        assertEquals("FAILED", order.getStatus());
        verify(gateway).charge(CUSTOMER, 60.0);
    }

    // ---------- validation: gateway must never be called ----------

    @Test
    @DisplayName("null customer id is rejected")
    void nullCustomerIdIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> service.checkout(null, 1, 10));
        verifyNoInteractions(gateway);
    }

    @Test
    @DisplayName("blank customer id is rejected")
    void blankCustomerIdIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> service.checkout("  ", 1, 10));
        verifyNoInteractions(gateway);
    }

    @Test
    @DisplayName("quantity of zero is rejected")
    void zeroQuantityIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> service.checkout(CUSTOMER, 0, 10));
        verifyNoInteractions(gateway);
    }

    @Test
    @DisplayName("negative quantity is rejected")
    void negativeQuantityIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> service.checkout(CUSTOMER, -1, 10));
        verifyNoInteractions(gateway);
    }

    @Test
    @DisplayName("unit price of zero is rejected")
    void zeroUnitPriceIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> service.checkout(CUSTOMER, 1, 0));
        verifyNoInteractions(gateway);
    }

    @Test
    @DisplayName("negative unit price is rejected")
    void negativeUnitPriceIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> service.checkout(CUSTOMER, 1, -5));
        verifyNoInteractions(gateway);
    }

    // ---------- discount boundary ----------

    @Test
    @DisplayName("subtotal of exactly 100 gets NO discount")
    void subtotalOfExactlyHundredHasNoDiscount() {
        when(gateway.charge(anyString(), anyDouble())).thenReturn(true);

        Order order = service.checkout(CUSTOMER, 4, 25); // 4 * 25 = 100

        assertEquals(100.0, order.getTotal(), DELTA);
        verify(gateway).charge(CUSTOMER, 100.0);
    }

    @Test
    @DisplayName("subtotal just above 100 gets the 10% discount")
    void subtotalJustAboveHundredGetsDiscount() {
        when(gateway.charge(anyString(), anyDouble())).thenReturn(true);

        Order order = service.checkout(CUSTOMER, 1, 100.01); // 100.01 * 0.9 = 90.009

        assertEquals(90.009, order.getTotal(), DELTA);

        ArgumentCaptor<Double> charged = ArgumentCaptor.forClass(Double.class);
        verify(gateway).charge(org.mockito.ArgumentMatchers.eq(CUSTOMER), charged.capture());
        assertEquals(90.009, charged.getValue(), DELTA);
    }

    @Test
    @DisplayName("subtotal just below 100 gets no discount")
    void subtotalBelowHundredHasNoDiscount() {
        when(gateway.charge(anyString(), anyDouble())).thenReturn(true);

        Order order = service.checkout(CUSTOMER, 1, 99.99);

        assertEquals(99.99, order.getTotal(), DELTA);
    }

    // ---------- lookup ----------

    @Test
    @DisplayName("a created order can be found by id")
    void createdOrderCanBeFound() {
        when(gateway.charge(anyString(), anyDouble())).thenReturn(true);
        Order created = service.checkout(CUSTOMER, 1, 10);

        assertTrue(service.findById(created.getId()).isPresent());
        assertEquals(created.getId(), service.findById(created.getId()).get().getId());
    }

    @Test
    @DisplayName("an unknown id is not found")
    void unknownIdIsNotFound() {
        assertTrue(service.findById("does-not-exist").isEmpty());
        verifyNoInteractions(gateway);
    }
}
