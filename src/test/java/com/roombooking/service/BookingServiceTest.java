package com.roombooking.service;

import com.roombooking.dao.*;
import com.roombooking.exception.*;
import com.roombooking.model.*;
import com.roombooking.model.enums.BookingStatus;
import com.roombooking.model.enums.PaymentMethod;
import com.roombooking.model.enums.RoomStatus;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class BookingServiceTest {

    @Mock
    private BookingDAO bookingDAO;
    @Mock
    private CustomerService customerService;
    @Mock
    private PaymentDAO paymentDAO;
    @Mock
    private RoomDAO roomDAO;

    @InjectMocks
    private BookingService bookingService;

    private Room room;
    private Customer customer;
    private Staff staff;
    private Booking booking;

    @BeforeEach
    void setUp() {
        room = new Room();
        room.setId(1);
        room.setRoomNumber("101");
        room.setPricePerNight(BigDecimal.valueOf(100.00));
        room.setStatus(RoomStatus.AVAILABLE);

        customer = new Customer();
        customer.setId(1);
        customer.setName("John Doe");

        staff = new Staff();
        staff.setId(1);
        staff.setName("Admin");

        booking = new Booking();
        booking.setId(1);
        booking.setBookingCode("BOOK123");
        booking.setRoom(room);
        booking.setCustomer(customer);
        booking.setCheckinDate(LocalDate.now().plusDays(1));
        booking.setCheckoutDate(LocalDate.now().plusDays(3));
        booking.setStatus(BookingStatus.CONFIRMED);
        booking.setTotalPrice(BigDecimal.valueOf(200.00));
        booking.setCreatedBy(staff);
    }

    @AfterEach
    void tearDown() {
    }

    @Test
    void createBooking_success() {
        LocalDate checkin = LocalDate.now().plusDays(1);
        LocalDate checkout = LocalDate.now().plusDays(3);
        String notes = "Test notes";

        when(bookingDAO.save(any(Booking.class))).thenAnswer(invocation -> {
            Booking b = invocation.getArgument(0);
            b.setId(1);
            return b;
        });

        Booking createdBooking = bookingService.createBooking(room, customer, checkin, checkout, notes, staff);

        assertNotNull(createdBooking);
        assertEquals(BookingStatus.CONFIRMED, createdBooking.getStatus());
        long nights = ChronoUnit.DAYS.between(checkin, checkout);
        BigDecimal expectedTotalPrice = room.getPricePerNight().multiply(BigDecimal.valueOf(nights));
        assertEquals(expectedTotalPrice, createdBooking.getTotalPrice());
        verify(bookingDAO, times(1)).save(any(Booking.class));
        verify(roomDAO, times(1)).updateStatus(room.getId(), RoomStatus.RESERVED);
    }

    @Test
    void createBooking_checkoutBeforeCheckin_throwsException() {
        LocalDate checkin = LocalDate.now().plusDays(3);
        LocalDate checkout = LocalDate.now().plusDays(1);

        InvalidDateRangeException exception = assertThrows(InvalidDateRangeException.class, () -> {
            bookingService.createBooking(room, customer, checkin, checkout, "", staff);
        });
        assertEquals("Checkout date must be after checkin date", exception.getMessage());
        verifyNoInteractions(bookingDAO, roomDAO, paymentDAO, customerService);
    }

    @Test
    void createBooking_checkinInPast_throwsException() {
        LocalDate checkin = LocalDate.now().minusDays(1);
        LocalDate checkout = LocalDate.now().plusDays(1);

        InvalidDateRangeException exception = assertThrows(InvalidDateRangeException.class, () -> {
            bookingService.createBooking(room, customer, checkin, checkout, "", staff);
        });
        assertEquals("Checkin date cannot be in the past", exception.getMessage());
        verifyNoInteractions(bookingDAO, roomDAO, paymentDAO, customerService);
    }

    @Test
    void createBooking_nullRoom_throwsException() {
        LocalDate checkin = LocalDate.now().plusDays(1);
        LocalDate checkout = LocalDate.now().plusDays(3);

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            bookingService.createBooking(null, customer, checkin, checkout, "", staff);
        });
        assertEquals("Room cannot be null", exception.getMessage());
        verifyNoInteractions(bookingDAO, roomDAO, paymentDAO, customerService);
    }

    @Test
    void createBooking_nullCustomer_throwsException() {
        LocalDate checkin = LocalDate.now().plusDays(1);
        LocalDate checkout = LocalDate.now().plusDays(3);

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            bookingService.createBooking(room, null, checkin, checkout, "", staff);
        });
        assertEquals("Customer cannot be null", exception.getMessage());
        verifyNoInteractions(bookingDAO, roomDAO, paymentDAO, customerService);
    }

    @Test
    void createBooking_nullStaff_throwsException() {
        LocalDate checkin = LocalDate.now().plusDays(1);
        LocalDate checkout = LocalDate.now().plusDays(3);

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            bookingService.createBooking(room, customer, checkin, checkout, "", null);
        });
        assertEquals("Staff cannot be null", exception.getMessage());
        verifyNoInteractions(bookingDAO, roomDAO, paymentDAO, customerService);
    }

    @Test
    void createBooking_roomUpdateStatusFails_throwsException() {
        LocalDate checkin = LocalDate.now().plusDays(1);
        LocalDate checkout = LocalDate.now().plusDays(3);

        when(bookingDAO.save(any(Booking.class))).thenAnswer(invocation -> {
            Booking b = invocation.getArgument(0);
            b.setId(1);
            return b;
        });
        doThrow(new RuntimeException("DB Error")).when(roomDAO).updateStatus(anyInt(), any(RoomStatus.class));

        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            bookingService.createBooking(room, customer, checkin, checkout, "", staff);
        });
        assertEquals("DB Error", exception.getMessage());
        verify(bookingDAO, times(1)).save(any(Booking.class));
        verify(roomDAO, times(1)).updateStatus(room.getId(), RoomStatus.RESERVED);
    }

    @Test
    void createBooking_bookingSaveFails_throwsException() {
        LocalDate checkin = LocalDate.now().plusDays(1);
        LocalDate checkout = LocalDate.now().plusDays(3);

        doThrow(new RuntimeException("DB Error")).when(bookingDAO).save(any(Booking.class));

        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            bookingService.createBooking(room, customer, checkin, checkout, "", staff);
        });
        assertEquals("DB Error", exception.getMessage());
        verify(bookingDAO, times(1)).save(any(Booking.class));
        verify(roomDAO, never()).updateStatus(anyInt(), any(RoomStatus.class));
    }

    @Test
    void checkIn_success() {
        booking.setStatus(BookingStatus.CONFIRMED);
        when(bookingDAO.findById(1)).thenReturn(Optional.of(booking));

        bookingService.checkIn(1);

        verify(bookingDAO, times(1)).updateStatus(1, BookingStatus.CHECKED_IN);
        verify(roomDAO, times(1)).updateStatus(room.getId(), RoomStatus.OCCUPIED);
    }

    @Test
    void checkIn_bookingNotFound_throwsException() {
        when(bookingDAO.findById(1)).thenReturn(Optional.empty());

        BookingNotFoundException exception = assertThrows(BookingNotFoundException.class, () -> {
            bookingService.checkIn(1);
        });
        assertEquals("Booking with ID 1 not found.", exception.getMessage());
        verify(bookingDAO, never()).updateStatus(anyInt(), any(BookingStatus.class));
        verify(roomDAO, never()).updateStatus(anyInt(), any(RoomStatus.class));
    }

    @Test
    void checkIn_bookingAlreadyCheckedIn_throwsException() {
        booking.setStatus(BookingStatus.CHECKED_IN);
        when(bookingDAO.findById(1)).thenReturn(Optional.of(booking));

        InvalidBookingStateException exception = assertThrows(InvalidBookingStateException.class, () -> {
            bookingService.checkIn(1);
        });
        assertEquals("Booking is already checked in.", exception.getMessage());
        verify(bookingDAO, never()).updateStatus(anyInt(), any(BookingStatus.class));
        verify(roomDAO, never()).updateStatus(anyInt(), any(RoomStatus.class));
    }

    @Test
    void checkIn_bookingCancelled_throwsException() {
        booking.setStatus(BookingStatus.CANCELLED);
        when(bookingDAO.findById(1)).thenReturn(Optional.of(booking));

        InvalidBookingStateException exception = assertThrows(InvalidBookingStateException.class, () -> {
            bookingService.checkIn(1);
        });
        assertEquals("Cannot check in a cancelled booking.", exception.getMessage());
        verify(bookingDAO, never()).updateStatus(anyInt(), any(BookingStatus.class));
        verify(roomDAO, never()).updateStatus(anyInt(), any(RoomStatus.class));
    }

    @Test
    void checkOut_success() {
        booking.setStatus(BookingStatus.CHECKED_IN);
        when(bookingDAO.findById(1)).thenReturn(Optional.of(booking));

        bookingService.checkOut(1, PaymentMethod.CREDIT_CARD, "REF123", staff);

        verify(paymentDAO, times(1)).save(any(Payment.class));
        verify(bookingDAO, times(1)).updateStatus(1, BookingStatus.CHECKED_OUT);
        verify(roomDAO, times(1)).updateStatus(room.getId(), RoomStatus.AVAILABLE);
    }

    @Test
    void checkOut_bookingNotFound_throwsException() {
        when(bookingDAO.findById(1)).thenReturn(Optional.empty());

        BookingNotFoundException exception = assertThrows(BookingNotFoundException.class, () -> {
            bookingService.checkOut(1, PaymentMethod.CREDIT_CARD, "REF123", staff);
        });
        assertEquals("Booking with ID 1 not found.", exception.getMessage());
        verifyNoInteractions(paymentDAO);
        verify(bookingDAO, never()).updateStatus(anyInt(), any(BookingStatus.class));
        verify(roomDAO, never()).updateStatus(anyInt(), any(RoomStatus.class));
    }

    @Test
    void checkOut_bookingNotCheckedIn_throwsException() {
        booking.setStatus(BookingStatus.CONFIRMED);
        when(bookingDAO.findById(1)).thenReturn(Optional.of(booking));

        InvalidBookingStateException exception = assertThrows(InvalidBookingStateException.class, () -> {
            bookingService.checkOut(1, PaymentMethod.CREDIT_CARD, "REF123", staff);
        });
        assertEquals("Booking is not checked in.", exception.getMessage());
        verifyNoInteractions(paymentDAO);
        verify(bookingDAO, never()).updateStatus(anyInt(), any(BookingStatus.class));
        verify(roomDAO, never()).updateStatus(anyInt(), any(RoomStatus.class));
    }

    @Test
    void checkOut_bookingAlreadyCheckedOut_throwsException() {
        booking.setStatus(BookingStatus.CHECKED_OUT);
        when(bookingDAO.findById(1)).thenReturn(Optional.of(booking));

        InvalidBookingStateException exception = assertThrows(InvalidBookingStateException.class, () -> {
            bookingService.checkOut(1, PaymentMethod.CREDIT_CARD, "REF123", staff);
        });
        assertEquals("Booking is already checked out.", exception.getMessage());
        verifyNoInteractions(paymentDAO);
        verify(bookingDAO, never()).updateStatus(anyInt(), any(BookingStatus.class));
        verify(roomDAO, never()).updateStatus(anyInt(), any(RoomStatus.class));
    }

    @Test
    void checkOut_nullPaymentMethod_throwsException() {
        booking.setStatus(BookingStatus.CHECKED_IN);
        when(bookingDAO.findById(1)).thenReturn(Optional.of(booking));

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            bookingService.checkOut(1, null, "REF123", staff);
        });
        assertEquals("Payment method cannot be null", exception.getMessage());
        verifyNoInteractions(paymentDAO);
        verify(bookingDAO, never()).updateStatus(anyInt(), any(BookingStatus.class));
        verify(roomDAO, never()).updateStatus(anyInt(), any(RoomStatus.class));
    }

    @Test
    void checkOut_nullProcessedByStaff_throwsException() {
        booking.setStatus(BookingStatus.CHECKED_IN);
        when(bookingDAO.findById(1)).thenReturn(Optional.of(booking));

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            bookingService.checkOut(1, PaymentMethod.CREDIT_CARD, "REF123", null);
        });
        assertEquals("Processed by staff cannot be null", exception.getMessage());
        verifyNoInteractions(paymentDAO);
        verify(bookingDAO, never()).updateStatus(anyInt(), any(BookingStatus.class));
        verify(roomDAO, never()).updateStatus(anyInt(), any(RoomStatus.class));
    }

    @Test
    void cancelBooking_success() {
        booking.setStatus(BookingStatus.CONFIRMED);
        when(bookingDAO.findById(1)).thenReturn(Optional.of(booking));

        bookingService.cancelBooking(1);

        verify(bookingDAO, times(1)).updateStatus(1, BookingStatus.CANCELLED);
        verify(roomDAO, times(1)).updateStatus(room.getId(), RoomStatus.AVAILABLE);
    }

    @Test
    void cancelBooking_bookingNotFound_throwsException() {
        when(bookingDAO.findById(1)).thenReturn(Optional.empty());

        BookingNotFoundException exception = assertThrows(BookingNotFoundException.class, () -> {
            bookingService.cancelBooking(1);
        });
        assertEquals("Booking with ID 1 not found.", exception.getMessage());
        verify(bookingDAO, never()).updateStatus(anyInt(), any(BookingStatus.class));
        verify(roomDAO, never()).updateStatus(anyInt(), any(RoomStatus.class));
    }

    @Test
    void cancelBooking_bookingAlreadyCancelled_throwsException() {
        booking.setStatus(BookingStatus.CANCELLED);
        when(bookingDAO.findById(1)).thenReturn(Optional.of(booking));

        InvalidBookingStateException exception = assertThrows(InvalidBookingStateException.class, () -> {
            bookingService.cancelBooking(1);
        });
        assertEquals("Booking is already cancelled.", exception.getMessage());
        verify(bookingDAO, never()).updateStatus(anyInt(), any(BookingStatus.class));
        verify(roomDAO, never()).updateStatus(anyInt(), any(RoomStatus.class));
    }

    @Test
    void cancelBooking_bookingCheckedOut_throwsException() {
        booking.setStatus(BookingStatus.CHECKED_OUT);
        when(bookingDAO.findById(1)).thenReturn(Optional.of(booking));

        InvalidBookingStateException exception = assertThrows(InvalidBookingStateException.class, () -> {
            bookingService.cancelBooking(1);
        });
        assertEquals("Cannot cancel a checked out booking.", exception.getMessage());
        verify(bookingDAO, never()).updateStatus(anyInt(), any(BookingStatus.class));
        verify(roomDAO, never()).updateStatus(anyInt(), any(RoomStatus.class));
    }
}
