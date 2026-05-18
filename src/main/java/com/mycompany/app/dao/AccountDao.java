package com.mycompany.app.dao;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;

import com.mycompany.app.model.Accounts;
import com.mycompany.app.model.Transactions;
import com.mycompany.app.util.DBConnection;

public class AccountDao {
    
    public int createAccount(Accounts acc){
        String sql = "INSERT INTO accounts (full_name, email, password, balance) VALUES (?, ?, ?, ?) RETURNING id;";
        try (Connection conn = DBConnection.getConnection();
            PreparedStatement stmt = conn.prepareStatement(sql)){
           
            stmt.setString(1, acc.getFull_name());
            stmt.setString(2, acc.getEmail());
            stmt.setString(3, acc.getPassword());
            stmt.setBigDecimal(4, acc.getBalance());

            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                int generateId = rs.getInt("id");
                System.out.println("Account Created with ID: " + generateId);
                return generateId;
            }

        }
        catch (SQLException err) {
            System.err.println("Log in Failed" + err.getMessage());
        }

        return -1;
    }

    public Accounts loginAcc(String email, String password){
        String sql = "SELECT * FROM accounts WHERE email = ? AND password = ?";

        try (Connection conn = DBConnection.getConnection();
            PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, email);
            stmt.setString(2, password);


            try(ResultSet rs = stmt.executeQuery()){
                if(rs.next()){
                    int id = rs.getInt("id");
                    String full_name = rs.getString("full_name");
                    java.math.BigDecimal balance = rs.getBigDecimal("balance");

                    return new Accounts(id, full_name, email, password, balance);
                }
            }

        } catch (SQLException e) {
            System.err.println("Log in Failed" + e.getMessage());
            
        }
        return null;
    }

    //Updates account balance
    public Transactions processTransaction(int accountId, BigDecimal amount, String type){
        String updateBalanceSql = "UPDATE accounts SET balance = balance + ? WHERE id = ?";

        String insertTxSql = "INSERT INTO transactions (sender_account_id, receiver_account_id, amount, transaction_type) " + "VALUES (?, ?, ?, CAST(? AS trans_type)) RETURNING transaction_id, transaction_at;";

        BigDecimal alignmentAmount = type.equalsIgnoreCase("withdrawal") ? amount.negate() : amount;

        Connection conn = null;

        try {
            conn = DBConnection.getConnection();
            conn.setAutoCommit(false);

            try (PreparedStatement blncStmt = conn.prepareStatement(updateBalanceSql)){
                blncStmt.setBigDecimal(1, alignmentAmount);
                blncStmt.setInt(2, accountId);
                blncStmt.executeUpdate();
            }

            Transactions txtRecord = null;
            try (PreparedStatement txStmt = conn.prepareStatement(insertTxSql)){
                Integer senderId = type.equalsIgnoreCase("deposit") ? null : accountId;
                Integer receiverId = type.equalsIgnoreCase("deposit") ? accountId : null;
                
                if (senderId == null) {
                    txStmt.setNull(1, java.sql.Types.INTEGER);
                } else {
                    txStmt.setInt(1, senderId);
                }

                if (receiverId == null) {
                    txStmt.setNull(2, java.sql.Types.INTEGER);
                } else {
                    txStmt.setInt(2, receiverId);
                }

                txStmt.setBigDecimal(3, amount);
                txStmt.setString(4, type.toLowerCase());

                try (ResultSet rs = txStmt.executeQuery()) {
                    if (rs.next()) {
                        int txtId = rs.getInt("transaction_id");
                        Timestamp txAt = rs.getTimestamp("transaction_at");

                        txtRecord = new Transactions(txtId, senderId, receiverId, amount, type, txAt);
                        txtRecord.setTransaction_at(txAt);
                        txtRecord.setTransactionId(txtId);
                    }
                }
            }

            conn.commit();
            return txtRecord;
        }
        catch (SQLException e) {
            // If anything fails in the steps above, roll back all database mutations completely
            if (conn != null) {
                try { conn.rollback(); } catch (SQLException ex) { ex.printStackTrace(); }
            }
            System.err.println("Transaction processing failed: " + e.getMessage());
            return null; // Return null if the transaction fails
        } finally {
            // Clean up and close the connection resource
            if (conn != null) {
                try { conn.close(); } catch (SQLException e) { e.printStackTrace(); }
            }
        } 
    }

    //process transfer
    public Transactions processTransferTransaction(int senderId, int receiverId, BigDecimal amount, String type) {
        // 1. Add a query to fetch the current, live balance of the sender and lock the row
        String checkSenderBalanceSql = "SELECT balance FROM accounts WHERE id = ? FOR UPDATE;";
        String deductSenderSql = "UPDATE accounts SET balance = balance - ? WHERE id = ?";
        String addReceiverSql = "UPDATE accounts SET balance = balance + ? WHERE id = ?";
        
        String insertTxSql = "INSERT INTO transactions (sender_account_id, receiver_account_id, amount, transaction_type) " + 
                            "VALUES (?, ?, ?, CAST(? AS trans_type)) RETURNING transaction_id, transaction_at;";

        Connection conn = null;

        try {
            conn = DBConnection.getConnection();
            conn.setAutoCommit(false); // Begin ACID Transaction

            // Step 1: Check the LIVE database balance first
            BigDecimal liveBalance = BigDecimal.ZERO;
            try (PreparedStatement checkStmt = conn.prepareStatement(checkSenderBalanceSql)) {
                checkStmt.setInt(1, senderId);
                try (ResultSet rs = checkStmt.executeQuery()) {
                    if (rs.next()) {
                        liveBalance = rs.getBigDecimal("balance");
                    } else {
                        throw new SQLException("Sender account not found.");
                    }
                }
            }

            // Step 2: Database-level safety check
            if (liveBalance.compareTo(amount) < 0) {
                throw new SQLException("Insufficient funds in database! Live Balance: " + liveBalance);
            }

            // Step 3: Deduct from Sender
            try (PreparedStatement stmt = conn.prepareStatement(deductSenderSql)) {
                stmt.setBigDecimal(1, amount);
                stmt.setInt(2, senderId);
                stmt.executeUpdate();
            }

            // Step 4: Add to Receiver
            try (PreparedStatement stmt = conn.prepareStatement(addReceiverSql)) {
                stmt.setBigDecimal(1, amount);
                stmt.setInt(2, receiverId);
                int rowsUpdated = stmt.executeUpdate();
                if (rowsUpdated == 0) throw new SQLException("Receiver account not found.");
            }

            // Step 5: Insert Transaction Record
            Transactions txtRecord = null;
            try (PreparedStatement txStmt = conn.prepareStatement(insertTxSql)) {
                txStmt.setInt(1, senderId);
                txStmt.setInt(2, receiverId);
                txStmt.setBigDecimal(3, amount);
                txStmt.setString(4, type.toLowerCase());

                try (ResultSet rs = txStmt.executeQuery()) {
                    if (rs.next()) {
                        int txtId = rs.getInt("transaction_id");
                        Timestamp txAt = rs.getTimestamp("transaction_at");
                        txtRecord = new Transactions(txtId, senderId, receiverId, amount, type, txAt);
                    }
                }
            }

            conn.commit(); // Safe to save!
            return txtRecord;

        } catch (SQLException e) {
            if (conn != null) {
                try { 
                    conn.rollback(); 
                } catch (SQLException ex) { 
                    ex.printStackTrace(); 
                }
            }
            // This will now print the exact rejection reason cleanly
            System.err.println("Transaction processing failed: " + e.getMessage());
            return null;
        } finally {
            if (conn != null) {
                try { conn.close(); } catch (SQLException e) { e.printStackTrace(); }
            }
        }
    }
}
