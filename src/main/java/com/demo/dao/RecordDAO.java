package com.demo.dao;

import com.demo.model.Entity;
import com.demo.util.Fields;
import java.sql.SQLException;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/** Shared CRUD only; concrete DAOs select a fixed table and fixed columns. */
public abstract class RecordDAO<T extends Entity> {
    private final String table,listColumns,reportColumns;
    private final Function<Map<String,Object>,T> factory;
    private final Set<String> allowedFields=new HashSet<>();
    protected RecordDAO(String table,String listColumns,String reportColumns,Function<Map<String,Object>,T> factory){
        this.table=table;this.listColumns=listColumns;this.reportColumns=reportColumns;this.factory=factory;
        for(Fields.Field f:Fields.fields(table,true))allowedFields.add(f.name());
        if(table.equals("donors")){allowedFields.add("password_hash");allowedFields.add("registered");}
        if(table.equals("blood_requests")){allowedFields.add("tracking_code");allowedFields.add("public_contact_consent");}
    }
    protected T model(Map<String,Object> row){return row==null?null:factory.apply(row);}
    protected List<T> models(List<Map<String,Object>> rows){return rows.stream().map(factory).toList();}
    public T findById(long id)throws SQLException{return model(JdbcDAO.one("SELECT * FROM "+table+" WHERE id=?",id));}
    public List<T> findAll()throws SQLException{return models(JdbcDAO.query("SELECT "+listColumns+" FROM "+table+" ORDER BY id DESC"));}
    public long count()throws SQLException{return ((Number)JdbcDAO.one("SELECT COUNT(*) AS n FROM "+table).get("n")).longValue();}
    public String[] columns(){return listColumns.split(",");}
    public String reportColumns(){return reportColumns;}
    public List<T> report()throws SQLException{return models(JdbcDAO.query("SELECT "+reportColumns+" FROM "+table+" ORDER BY id DESC"));}
    private void validate(Map<String,Object> row){
        if(row.isEmpty()||!allowedFields.containsAll(row.keySet()))throw new IllegalArgumentException("Invalid record fields");
    }
    public int add(T item)throws SQLException{
        Map<String,Object> row=item.toMap();validate(row);
        return JdbcDAO.execute("INSERT INTO "+table+"("+String.join(",",row.keySet())+") VALUES ("+String.join(",",Collections.nCopies(row.size(),"?"))+")",row.values().toArray());
    }
    public int update(long id,T item)throws SQLException{
        Map<String,Object> row=item.toMap();validate(row);
        List<Object> args=new ArrayList<>(row.values());args.add(id);
        return JdbcDAO.execute("UPDATE "+table+" SET "+row.keySet().stream().map(k->k+"=?").collect(Collectors.joining(","))+" WHERE id=?",args.toArray());
    }
    public int delete(long id)throws SQLException{return JdbcDAO.execute("DELETE FROM "+table+" WHERE id=?",id);}
    public int saveFields(String id,Map<String,Object> fields)throws SQLException{
        return id.isBlank()?add(model(fields)):update(Long.parseLong(id),model(fields));
    }
}
