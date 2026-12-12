package com.codegym.rental.service;

import com.codegym.rental.model.RentalRoom;
import com.codegym.rental.repository.IRentalRoomRepository;
import com.codegym.rental.repository.RentalRoomRepositoryImpl;
import java.sql.SQLException;
import java.util.List;

public class RentalRoomServiceImpl implements IRentalRoomService {

    private final IRentalRoomRepository rentalRoomRepository;

    public RentalRoomServiceImpl() {
        this(new RentalRoomRepositoryImpl());
    }

    public RentalRoomServiceImpl(IRentalRoomRepository rentalRoomRepository) {
        this.rentalRoomRepository = rentalRoomRepository;
    }

    @Override
    public List<RentalRoom> findAll() throws SQLException {
        return rentalRoomRepository.findAll();
    }

    @Override
    public List<RentalRoom> search(String keyword) throws SQLException {
        if (keyword == null || keyword.isBlank()) {
            return rentalRoomRepository.findAll();
        }
        return rentalRoomRepository.search(keyword.trim());
    }

    @Override
    public int create(RentalRoom room) throws SQLException {
        return rentalRoomRepository.insert(room);
    }

    @Override
    public int deleteByIds(List<Integer> ids) throws SQLException {
        return rentalRoomRepository.deleteByIds(ids);
    }

    @Override
    public String getNextRoomCode() throws SQLException {
        return RentalRoom.formatRoomCode(rentalRoomRepository.getNextAutoIncrementId());
    }
}
