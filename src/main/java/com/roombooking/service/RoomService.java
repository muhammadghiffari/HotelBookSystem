package com.roombooking.service;

import com.roombooking.dao.RoomDAO;
import com.roombooking.dao.RoomTypeDAO;
import com.roombooking.model.Room;
import com.roombooking.model.RoomType;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public class RoomService {
    private final RoomDAO roomDAO;
    private final RoomTypeDAO roomTypeDAO;

    // Constructor for dependency injection
    public RoomService(RoomDAO roomDAO, RoomTypeDAO roomTypeDAO) {
        this.roomDAO = roomDAO;
        this.roomTypeDAO = roomTypeDAO;
    }

    // Default constructor for production use
    public RoomService() {
        this(new RoomDAO(), new RoomTypeDAO());
    }

    public List<Room>     getAllRooms()                                     { return roomDAO.findAll(); }
    public List<RoomType> getAllRoomTypes()                                 { return roomTypeDAO.findAll(); }
    public List<Room>     getAvailableRooms(LocalDate ci, LocalDate co)    { return roomDAO.findAvailable(ci, co); }
    public Room           saveRoom(Room room)                              { return roomDAO.save(room); }
    public void           updateRoom(Room room)                            { roomDAO.update(room); }
    public void           deleteRoom(int id)                               { roomDAO.delete(id); }
    public Optional<Room> getRoomById(int id)                              { return roomDAO.findById(id); }

    public long countAvailableRooms() {
        return roomDAO.findAll().stream()
            .filter(r -> r.getStatus().name().equals("AVAILABLE"))
            .count();
    }
}
