package com.demo.dao;
import com.demo.util.DBConnection;
import java.sql.*;
import java.util.*;

final class JdbcDAO {
    private JdbcDAO(){}
    static List<Map<String,Object>> query(String sql,Object... args)throws SQLException {
        try(Connection c=DBConnection.getConnection();PreparedStatement ps=c.prepareStatement(sql)){
            bind(ps,args);
            try(ResultSet rs=ps.executeQuery()){
                List<Map<String,Object>> rows=new ArrayList<>();
                ResultSetMetaData md=rs.getMetaData();
                while(rs.next()){
                    Map<String,Object> row=new LinkedHashMap<>();
                    for(int i=1;i<=md.getColumnCount();i++)row.put(md.getColumnLabel(i),rs.getObject(i));
                    rows.add(row);
                }
                return rows;
            }
        }
    }
    static Map<String,Object> one(String sql,Object... args)throws SQLException{
        List<Map<String,Object>> rows=query(sql,args);return rows.isEmpty()?null:rows.get(0);
    }
    static int execute(String sql,Object... args)throws SQLException {
        try(Connection c=DBConnection.getConnection();PreparedStatement ps=c.prepareStatement(sql)){
            bind(ps,args);return ps.executeUpdate();
        }
    }
    private static void bind(PreparedStatement ps,Object[] args)throws SQLException{
        for(int i=0;i<args.length;i++)ps.setObject(i+1,args[i]);
    }
}
