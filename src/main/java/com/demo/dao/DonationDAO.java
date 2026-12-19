package com.demo.dao;
import com.demo.model.Donation;
import java.sql.SQLException;
import java.util.List;

public final class DonationDAO extends RecordDAO<Donation> {
    public DonationDAO(){super("donations","id,donor_id,request_id,donation_date,location,units,status","id,donor_id,request_id,donation_date,location,units,status",Donation::new);}
    public List<Donation> forDonor(long donorId)throws SQLException{return models(JdbcDAO.query("SELECT * FROM donations WHERE donor_id=? ORDER BY donation_date DESC",donorId));}
    public Donation completedRecord(long id,long donorId)throws SQLException{return model(JdbcDAO.one("SELECT * FROM donations WHERE id=? AND donor_id=? AND status='Completed'",id,donorId));}
}
