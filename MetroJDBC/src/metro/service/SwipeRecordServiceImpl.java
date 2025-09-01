package metro.service;

import metro.entity.Card;
import metro.entity.SwipeRecord;
import metro.exceptions.CardNotFoundException;
import metro.exceptions.DatabaseConnectionException;
import metro.persistence.SwipeRecordDao;
import metro.persistence.SwipeRecordDaoImpl;


import java.util.List;

public class SwipeRecordServiceImpl  {

    private SwipeRecordDao swipeRecordDao = new SwipeRecordDaoImpl();

   
    public void addSwipeRecord(SwipeRecord record) throws DatabaseConnectionException, CardNotFoundException {
        swipeRecordDao.addSwipeRecord(record);
        //gotta deduct the fare too from card
   
       
        
    }


    public List<SwipeRecord> getRecordsByCard(int cardNo) throws DatabaseConnectionException {
        return swipeRecordDao.getRecordsByCard(cardNo);
    }


    public List<SwipeRecord> getAllRecords() throws DatabaseConnectionException {
        return swipeRecordDao.getAllRecords();
    }
}