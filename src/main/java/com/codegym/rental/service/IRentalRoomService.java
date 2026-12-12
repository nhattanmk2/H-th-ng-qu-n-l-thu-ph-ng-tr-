package com.codegym.rental.service;

import com.codegym.rental.model.RentalRoom;
import java.sql.SQLException;
import java.util.List;

public interface IRentalRoomService {

    List<RentalRoom> findAll() throws SQLException;

    List<RentalRoom> search(String keyword) throws SQLException;

    int create(RentalRoom room) throws SQLException;

    int deleteByIds(List<Integer> ids) throws SQLException;

    String getNextRoomCode() throws SQLException;
}
