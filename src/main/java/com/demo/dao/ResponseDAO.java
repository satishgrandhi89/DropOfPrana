package com.demo.dao;
import com.demo.model.DonorResponse;
import java.sql.SQLException;
import java.util.List;
public final class ResponseDAO {
    public void save(long donorId,long requestId,String response)throws SQLException{
        JdbcDAO.execute("INSERT INTO responses(donor_id,request_id,response) VALUES(?,?,?) ON DUPLICATE KEY UPDATE response=?",donorId,requestId,response,response);
    }
    public List<DonorResponse> forRequest(long requestId)throws SQLException{
        return JdbcDAO.query("SELECT d.id AS donor_id,d.full_name,r.response,CASE WHEN d.contact_consent=1 THEN d.mobile ELSE NULL END AS shared_contact FROM responses r JOIN donors d ON d.id=r.donor_id WHERE r.request_id=?",requestId).stream().map(DonorResponse::new).toList();
    }
}
