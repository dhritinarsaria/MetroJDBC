package metro.persistence;

import metro.entity.SwipeRecord;
import metro.exceptions.DatabaseConnectionException;
import metro.util.DBConnectionUtil;
import metro.util.DBConnectionUtil;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class SwipeRecordDaoImpl implements SwipeRecordDao {

    @Override
    public void addSwipeRecord(SwipeRecord record) throws DatabaseConnectionException {
        String sql = "INSERT INTO swipeRecords(cardNo, fareDeducted, start, end, startTime, endTime, date) " +
                     "VALUES(?, ?, ?, ?, ?, ?, ?)";
        try (Connection con = DBConnectionUtil.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, record.getCardNo());
            ps.setDouble(2, record.getFareDeducted());
            ps.setInt(3, record.getStart());     // stationId
            ps.setInt(4, record.getEnd());       // stationId
            ps.setObject(5, record.getStartTime()); // Timestamp
            ps.setObject(6, record.getEndTime());   // Timestamp
            ps.setObject(7, record.getDate());      // Date

            ps.executeUpdate();

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    @Override
    public List<SwipeRecord> getRecordsByCard(int cardNo) throws DatabaseConnectionException {
        List<SwipeRecord> list = new ArrayList<>();
        String sql = "SELECT * FROM swipeRecords WHERE cardNo=?";
        try (Connection con = DBConnectionUtil.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, cardNo);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                list.add(new SwipeRecord(
                        rs.getInt("recordId"),
                        rs.getInt("cardNo"),
                        rs.getDouble("fareDeducted"),
                        rs.getInt("start"),
                        rs.getInt("end"),
                        rs.getObject("startTime", Timestamp.class),
                        rs.getObject("endTime", Timestamp.class),
                        rs.getObject("date", Date.class)
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    @Override
    public List<SwipeRecord> getAllRecords() throws DatabaseConnectionException {
        List<SwipeRecord> list = new ArrayList<>();
        String sql = "SELECT * FROM swipeRecords";
        try (Connection con = DBConnectionUtil.getConnection();
             Statement st = con.createStatement()) {

            ResultSet rs = st.executeQuery(sql);
            while (rs.next()) {
                list.add(new SwipeRecord(
                        rs.getInt("recordId"),
                        rs.getInt("cardNo"),
                        rs.getDouble("fareDeducted"),
                        rs.getInt("start"),
                        rs.getInt("end"),
                        rs.getObject("startTime", Timestamp.class),
                        rs.getObject("endTime", Timestamp.class),
                        rs.getObject("date", Date.class)
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }
}