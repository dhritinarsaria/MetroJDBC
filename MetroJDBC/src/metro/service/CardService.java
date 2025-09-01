package metro.service;

import java.sql.Connection;
import java.sql.SQLException;

import metro.entity.Card;
import metro.entity.SwipeRecord;
import metro.exceptions.CardNotFoundException;
import metro.persistence.CardDaoImpl;
import metro.presentation.CardPresentation;
import metro.util.DBConnectionUtil;
import metro.exceptions.DatabaseConnectionException;
import metro.exceptions.*;

public class CardService {

    private CardDaoImpl cardDao;

    public CardService() throws DatabaseConnectionException {
        // Initialize DB connection and DAO in the service
        Connection connection = DBConnectionUtil.getConnection();
        this.cardDao = new CardDaoImpl(connection);
    }

    public Card validateCard(int cardNo) throws CardNotFoundException, DatabaseConnectionException,Exception {
        
        Card card= cardDao.getCardById(cardNo);
        if(card.getBalance()<20) {
        	CardPresentation cardPresentation= new CardPresentation(this);
        	cardPresentation.rechargeCard(card);
        	//throw new InsufficientBalanceException("Cannot perform transaction. Minimum balance of 20 must be maintained.");
        	
        }
        return card;
    }
    
    public Card createCard(String name, int amount) 
    	throws DatabaseConnectionException, InvalidAmountException, SQLException {
            return cardDao.createCard(name, amount);
    }
    
    public void rechargeCard(Card card, double amount) throws DatabaseConnectionException, SQLException {
        card.setBalance(card.getBalance() + amount);
        cardDao.updateBalance(card.getCardNo(), card.getBalance());
    }
    
    public void alterBalance(SwipeRecord record) throws DatabaseConnectionException, CardNotFoundException {
    cardDao.alterBalance(record.getCardNo(), record.getFareDeducted());
    }
}
