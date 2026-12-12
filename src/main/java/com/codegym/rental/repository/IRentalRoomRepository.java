package com.codegym.rental.repository;

import com.codegym.rental.model.RentalRoom;
import java.sql.SQLException;
import java.util.List;

public interface IRentalRoomRepository {

    List<RentalRoom> findAll() throws SQLException;

    List<RentalRoom> search(String keyword) throws SQLException;

    int insert(RentalRoom room) throws SQLException;

    int deleteByIds(List<Integer> ids) throws SQLException;

    int getNextAutoIncrementId() throws SQLException;
}
