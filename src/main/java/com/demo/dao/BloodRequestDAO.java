package com.demo.dao;
import com.demo.model.*;
import java.sql.SQLException;
import java.util.*;

public final class BloodRequestDAO extends RecordDAO<BloodRequest> {
    public BloodRequestDAO(){super("blood_requests","id,requester_name,blood_group,units,hospital,city,urgency,status","id,blood_group,units,hospital,city,urgency,status",BloodRequest::new);}
    /** Public projection: never return requester names, tracking codes or unconsented contacts. */
    public List<BloodRequest> getRecentRequests()throws SQLException{
        return models(JdbcDAO.query("SELECT blood_group,units,hospital,city,urgency,status,needed_date,created_at,"
            +"CASE WHEN public_contact_consent=1 AND status='Open' THEN contact ELSE NULL END AS public_mobile "
            +"FROM blood_requests WHERE created_at>NOW()-INTERVAL 7 DAY AND created_at<=NOW() ORDER BY created_at DESC,id DESC"));
    }
    public BloodRequest track(String code)throws SQLException{return model(JdbcDAO.one("SELECT blood_group,units,hospital,city,needed_date,urgency,status FROM blood_requests WHERE tracking_code=?",code));}
    public List<BloodRequest> matching(Donor d)
            throws SQLException {

        return models(JdbcDAO.query(
            "SELECT br.id, br.blood_group, br.units, "
            + "br.hospital, br.city, br.needed_date, "
            + "br.urgency, resp.response, "
            + "CASE WHEN resp.response='Accepted' "
            + "AND br.contact_consent=1 THEN br.contact "
            + "ELSE NULL END AS shared_contact "
            + "FROM blood_requests br "
            + "LEFT JOIN responses resp "
            + "ON resp.request_id=br.id AND resp.donor_id=? "
            + "WHERE br.status='Open' "
            + "AND br.needed_date>=CURRENT_DATE() "
            + "AND br.blood_group=? "
            + "ORDER BY br.urgency='Emergency' DESC, "
            + "br.needed_date",
            d.getId(), d.getBloodGroup()
        ));
    }
    public boolean canRespond(Donor d, long requestId)
            throws SQLException {

        return JdbcDAO.one(
            "SELECT id FROM blood_requests "
            + "WHERE id=? AND status='Open' "
            + "AND needed_date>=CURRENT_DATE() "
            + "AND blood_group=?",
            requestId, d.getBloodGroup()
        ) != null;
    }
}
