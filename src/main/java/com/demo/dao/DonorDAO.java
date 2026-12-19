package com.demo.dao;
import com.demo.model.Donor;
import com.demo.util.DonorContact;
import com.demo.util.Fields;
import java.util.stream.Collectors;
import java.sql.SQLException;
import java.util.*;

public final class DonorDAO extends RecordDAO<Donor> {
    public DonorDAO(){super("donors","id,full_name,blood_group,city,mobile,available,active","id,full_name,blood_group,city,available,active",Donor::new);}
    // Applies to registration, profile edits and administrator CRUD.
    // Exclude the current record on update so unchanged contact details are allowed.
    private Donor uniqueContact(Donor item,long id)throws SQLException{
        Map<String,Object> row=new LinkedHashMap<>(item.toMap());
        String email=DonorContact.email(item.text("email"));
        String mobile=DonorContact.mobile(item.text("mobile"));
        if(JdbcDAO.one("SELECT id FROM donors WHERE email=? AND id<>? LIMIT 1",email,id)!=null)
            throw new IllegalArgumentException("This email address is already registered.");
        if(JdbcDAO.one("SELECT id FROM donors WHERE mobile=? AND id<>? LIMIT 1",mobile,id)!=null)
            throw new IllegalArgumentException("This mobile number is already registered.");
        row.put("email",email);
        row.put("mobile",mobile);
        return new Donor(row);
    }
    // The database UNIQUE indexes are the final protection against concurrent submissions.
    private SQLException duplicateContact(SQLException failure){
        if(failure.getErrorCode()==1062){
            String message=Objects.toString(failure.getMessage(),"").toLowerCase(Locale.ROOT);
            if(message.contains("uq_donor_email"))
                throw new IllegalArgumentException("This email address is already registered.");
            if(message.contains("uq_donor_mobile"))
                throw new IllegalArgumentException("This mobile number is already registered.");
        }
        return failure;
    }
    public int createAccount(Donor item)throws SQLException{
        Map<String,Object> row=new LinkedHashMap<>(item.toMap());
        row.put("registered",false);row.put("active",true);row.put("available",false);
        String username=item.getUsername();
        if(username.isBlank()||username.length()>60)throw new IllegalArgumentException("Username must contain 1-60 characters.");
        if(JdbcDAO.one("SELECT id FROM donors WHERE username=? LIMIT 1",username)!=null)
            throw new IllegalArgumentException("This username is already registered.");
        return add(new Donor(row));
    }
    // The fixed registration field list is validated by the servlet, and the transition
    // is atomic: a second submission cannot complete the same account twice.
    public int completeRegistration(long id,Map<String,Object> data)throws SQLException{
        Set<String> allowed=Arrays.stream(Fields.DONOR_REGISTRATION).map(Fields.Field::name).collect(Collectors.toSet());
        if(!allowed.equals(data.keySet()))throw new IllegalArgumentException("Invalid registration fields.");
        String assignments=data.keySet().stream().map(k->k+"=?").collect(Collectors.joining(","));
        List<Object> args=new ArrayList<>(data.values());args.add(id);
        return JdbcDAO.execute("UPDATE donors SET "+assignments+",registered=1 WHERE id=? AND active=1 AND registered=0",args.toArray());
    }
    @Override public Donor findById(long id)throws SQLException{
        return model(JdbcDAO.one("SELECT * FROM donors WHERE id=? AND registered=1",id));
    }
    @Override public List<Donor> findAll()throws SQLException{
        return models(JdbcDAO.query("SELECT "+String.join(",",columns())+" FROM donors WHERE registered=1 ORDER BY id DESC"));
    }
    @Override public long count()throws SQLException{
        return ((Number)JdbcDAO.one("SELECT COUNT(*) AS n FROM donors WHERE registered=1").get("n")).longValue();
    }
    @Override public List<Donor> report()throws SQLException{
        return models(JdbcDAO.query("SELECT "+reportColumns()+" FROM donors WHERE registered=1 ORDER BY id DESC"));
    }
    @Override public int delete(long id)throws SQLException{
        return JdbcDAO.execute("DELETE FROM donors WHERE id=? AND registered=1",id);
    }
    @Override public int add(Donor item)throws SQLException{
        try{return super.add(uniqueContact(item,0));}
        catch(SQLException failure){throw duplicateContact(failure);}
    }
    @Override public int update(long id,Donor item)throws SQLException{
        try{if(findById(id)==null)throw new IllegalArgumentException("Donor not found.");return super.update(id,uniqueContact(item,id));}
        catch(SQLException failure){throw duplicateContact(failure);}
    }
    public Donor findActiveAccount(long id)throws SQLException{return model(JdbcDAO.one("SELECT * FROM donors WHERE id=? AND active=1",id));}
    public Donor findActive(long id)throws SQLException{return model(JdbcDAO.one("SELECT * FROM donors WHERE id=? AND active=1 AND registered=1",id));}
    public Donor findByUsername(String username)throws SQLException{return model(JdbcDAO.one("SELECT id,password_hash,registered FROM donors WHERE username=? AND active=1",username));}
    public List<Donor> search(String group,String location)throws SQLException{
        String like="%"+location+"%";
        return models(JdbcDAO.query("SELECT id,blood_group,city,district,state,pin,emergency FROM donors WHERE available=1 AND active=1 AND registered=1 AND (?='' OR blood_group=?) AND (city LIKE ? OR district LIKE ? OR state LIKE ? OR pin LIKE ?) ORDER BY city",group,group,like,like,like,like));
    }
}
