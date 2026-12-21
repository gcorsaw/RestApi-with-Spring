package com.example.demo;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class NativePostgres{
    private final String url;
    private final String username;
    private final String password;
    
    public NativePostgres(String url, String username, String password){
        this.url = url;
        this.username = username;
        this.password = password;
    }
    
    public static class QueryResult{
        public final List<Map<String, Object>> rows = new ArrayList<>();
        public int updateCounter = -1;
        public String error = null;

        public boolean hasError(){
            return error != null;
        }
    }

    public QueryResult execute(String sql){
        return run(sql);
    }

    public QueryResult execute(String sql, Object ... params){
        return run(sql, params);
    }

    private QueryResult run(String sql, Object ... params){
        QueryResult result = new QueryResult();

        try(Connection connect = DriverManager.getConnection(url, username, password); 
        PreparedStatement preparedStatement = connect.prepareStatement(sql)){
            for(int i = 0; i < params.length; i++){
                preparedStatement.setObject(i + 1, params[i]);
            }

            boolean returnResultSet = preparedStatement.execute();

            if (returnResultSet){
                try(ResultSet resultSet = preparedStatement.getResultSet()){
                    ResultSetMetaData metaData = resultSet.getMetaData();
                    int columns = metaData.getColumnCount();
                    while (resultSet.next()){
                        Map<String, Object> row = new LinkedHashMap<>();
                        for (int c = 1; c <= columns; c++){
                            row.put(metaData.getColumnLabel(c), resultSet.getObject(c));
                        }
                        result.rows.add(row);
                    }
                }
            } else{
                result.updateCounter = preparedStatement.getUpdateCount();
            }
        } catch (SQLException e){
            result.error = "SQL Error [SQLState: " + e.getSQLState() + "]: " + e.getMessage();
        }
        return result;
    }

    public static void main(String[] args){
        NativePostgres db = new NativePostgres(
            "jdbc:postgresql://localhost:5432/gifts_registry", "postgres", "mysecretpassword");
        QueryResult queryResult = db.execute(
            "SELECT r.recipient_name, g.account_id FROM gift g " + "JOIN gift_recipient r ON r.recipient_id = g.recipient_id"
        );
        if(queryResult.hasError()){
            System.err.println(queryResult.error);
            System.exit(1);
        }
        queryResult.rows.forEach(System.out::println);
    }
}