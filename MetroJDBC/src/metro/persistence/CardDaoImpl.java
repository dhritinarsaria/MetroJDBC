package metro.persistence;

import metro.entity.Card;
import metro.exceptions.CardNotFoundException;
import metro.exceptions.DatabaseConnectionException;
import metro.exceptions.InvalidAmountException;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class CardDaoImpl implements CardDao {

    private Connection connection;

    public CardDaoImpl(Connection connection) {
        this.connection = connection;
    }

    @Override
    public Card getCardById(int cardNo) throws CardNotFoundException, Exception {
       
            String query = "SELECT * FROM Card WHERE cardNo = ?";
            PreparedStatement stmt = connection.prepareStatement(query);
            stmt.setInt(1, cardNo);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                return new Card(
                        rs.getInt("cardNo"),
                        rs.getDouble("balance"),
                        rs.getInt("userId")
                );
            } else {
                throw new CardNotFoundException("Card with number " + cardNo + " not found.");
            }

       
    }
    
    public void alterBalance(int cardNo, double deductionAmount) throws CardNotFoundException, DatabaseConnectionException {
        String query = "UPDATE Card SET balance = balance - ? WHERE cardNo = ?";
        try (PreparedStatement cardStmt = connection.prepareStatement(query)) {
            cardStmt.setDouble(1, deductionAmount);
            cardStmt.setInt(2, cardNo);
            int rows = cardStmt.executeUpdate();

            if (rows == 0) {
                throw new CardNotFoundException("No card found with cardNo: " + cardNo);
            }
        } catch (SQLException e) {
            throw new DatabaseConnectionException("Error while updating card balance: " + e.getMessage());
        }
    }



    @Override
    public List<Card> getAllCards() {
        List<Card> cards = new ArrayList<>();
        try {
            String query = "SELECT * FROM Card";
            Statement stmt = connection.createStatement();
            ResultSet rs = stmt.executeQuery(query);
            while (rs.next()) {
                cards.add(new Card(rs.getInt("cardNo"),
                                   rs.getDouble("balance"),
                                   rs.getInt("userId")));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return cards;
    }


    @Override
    	public Card createCard(String name, double balance)
                throws DatabaseConnectionException, InvalidAmountException, SQLException {

            if (balance < 100) {
                throw new InvalidAmountException("Minimum balance for creating a card is 100");
            }

            connection.setAutoCommit(false);

            // Insert into User table
            String userSql = "INSERT INTO User (name, email) VALUES (?, ?)";
            PreparedStatement userStmt = connection.prepareStatement(userSql, PreparedStatement.RETURN_GENERATED_KEYS);
            userStmt.setString(1, name);
            userStmt.setString(2, name.toLowerCase().replaceAll("\\s+", "") + "@metro.com"); // simple email
            userStmt.executeUpdate();

            ResultSet userRs = userStmt.getGeneratedKeys();
            int userId = 0;
            if (userRs.next()) {
                userId = userRs.getInt(1);
            }

            // Insert into Card table
            String cardSql = "INSERT INTO Card (balance, userId) VALUES (?, ?)";
            PreparedStatement cardStmt = connection.prepareStatement(cardSql, PreparedStatement.RETURN_GENERATED_KEYS);
            cardStmt.setDouble(1, balance);
            cardStmt.setInt(2, userId);
            cardStmt.executeUpdate();

            ResultSet cardRs = cardStmt.getGeneratedKeys();
            int cardNo = 0;
            if (cardRs.next()) {
                cardNo = cardRs.getInt(1);
            }

            connection.commit();
            connection.setAutoCommit(true);

            // Build and return Card object
            Card card = new Card(balance, cardNo);
        
            //card.setUserId(userId);

            return card;
        }

    @Override
    public void updateBalance(int cardNo, double newBalance) throws DatabaseConnectionException, SQLException {
        String sql = "UPDATE Card SET balance = ? WHERE cardNo = ?";
        PreparedStatement stmt = connection.prepareStatement(sql);
        stmt.setDouble(1, newBalance);
        stmt.setInt(2, cardNo);
        stmt.executeUpdate();
    }

    @Override
    public void deleteCard(int cardNo) {
        try {
            String query = "DELETE FROM Card WHERE cardNo = ?";
            PreparedStatement stmt = connection.prepareStatement(query);
            stmt.setInt(1, cardNo);
            stmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // ✅ New method
    



}
