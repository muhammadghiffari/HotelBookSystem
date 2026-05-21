package com.roombooking.service;

import com.roombooking.dao.RoomDAO;
import com.roombooking.dao.RoomTypeDAO;
import com.roombooking.model.Room;
import com.roombooking.model.enums.RoomStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RoomServiceTest {

    @Mock
    private RoomDAO roomDAO;
    @Mock
    private RoomTypeDAO roomTypeDAO;

    private RoomService roomService;

    @BeforeEach
    void setUp() {
        roomService = new RoomService(roomDAO, roomTypeDAO);
    }

    @Test
    void testGetAllRooms() {
        Room r1 = new Room();
        Room r2 = new Room();
        when(roomDAO.findAll()).thenReturn(Arrays.asList(r1, r2));

        List<Room> result = roomService.getAllRooms();

        assertEquals(2, result.size());
        verify(roomDAO).findAll();
    }

    @Test
    void testGetAvailableRooms() {
        LocalDate checkin = LocalDate.now();
        LocalDate checkout = checkin.plusDays(2);
        Room r1 = new Room();
        when(roomDAO.findAvailable(checkin, checkout)).thenReturn(Arrays.asList(r1));

        List<Room> result = roomService.getAvailableRooms(checkin, checkout);

        assertEquals(1, result.size());
        verify(roomDAO).findAvailable(checkin, checkout);
    }

    @Test
    void testCountAvailableRooms() {
        Room r1 = new Room();
        r1.setStatus(RoomStatus.AVAILABLE);
        Room r2 = new Room();
        r2.setStatus(RoomStatus.OCCUPIED);
        Room r3 = new Room();
        r3.setStatus(RoomStatus.AVAILABLE);

        when(roomDAO.findAll()).thenReturn(Arrays.asList(r1, r2, r3));

        long count = roomService.countAvailableRooms();

        assertEquals(2, count);
        verify(roomDAO).findAll();
    }

    @Test
    void testGetRoomById() {
        Room room = new Room();
        room.setId(1);
        when(roomDAO.findById(1)).thenReturn(Optional.of(room));

        Optional<Room> result = roomService.getRoomById(1);

        assertTrue(result.isPresent());
        assertEquals(1, result.get().getId());
    }
}
