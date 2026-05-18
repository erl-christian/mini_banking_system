package com.mycompany.app.service;

import java.math.BigDecimal;

import com.mycompany.app.dao.AccountDao;
import com.mycompany.app.model.Accounts;
import com.mycompany.app.model.Transactions;

public class AccountService {
    private final AccountDao accDao = new AccountDao();

    public Accounts handleLogin(String email, String password){
        Accounts logInUser = accDao.loginAcc(email, password);

        if(logInUser != null){
            System.out.println("Log in successfully! Welcome: " + logInUser + ".");
            return logInUser;
        }else{
            System.out.println("Invalid credentials.");
            return null;
        }
    }

    public Accounts handleRegister(String full_name, String email, String password){
        Accounts newAcc = new Accounts(full_name, email, password, BigDecimal.ZERO);

        int generateId = accDao.createAccount(newAcc);

        if (generateId != -1) {
            System.out.println("Registration successfull, Welcome: " + full_name + ".");
            return newAcc;
        } else {
            System.out.println("Registration failed. Email might already exist.");
            return null;
        }
    }

    public Transactions withdraw(Accounts user, BigDecimal amount){
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Withdrawal amount must be greater than zero.");
        }

        if (amount.compareTo(user.getBalance()) > 0) {
            throw new IllegalArgumentException("Insufficient Funds!!");
        }

        try {
            Transactions completedTx = accDao.processTransaction(user.getId(), amount, "withdrawal");

            if (completedTx != null) {
                user.setBalance(user.getBalance().subtract(amount));
            }

            return completedTx;
        }
        catch (Exception err) {
            System.out.println(err.getMessage());
            return null;
        }

    }

    public Transactions deposit(Accounts user, BigDecimal amount){
        BigDecimal minimunDeposit = new BigDecimal("100");

        if (amount.compareTo(minimunDeposit) > 0) {
            throw new IllegalStateException("You need to deposit at least 100!");
        }

        try {
            Transactions completedTx = accDao.processTransaction(user.getId(), amount, "deposit");

            if (completedTx != null) {
                user.setBalance(user.getBalance().add(amount));
            }

            return  completedTx;
        } catch (Exception e) {
            System.out.println(e.getMessage());
            return null;
        }

    }

    public Transactions transfer(Accounts sender, Integer receiverId, BigDecimal amount){
        if (amount.compareTo(BigDecimal.ZERO) <= 0) throw new IllegalArgumentException("Transfer amount must be greater than zero.");
        if (sender.getId() == receiverId) throw new IllegalArgumentException("You cannot transfer money to your own account.");
        if (amount.compareTo(sender.getBalance()) > 0) throw new IllegalArgumentException("Insufficient Funds!!.");

        try{
            Transactions completedTx = accDao.processTransferTransaction(sender.getId(), receiverId, amount, "transfer");

            if (completedTx != null) {
                sender.setBalance(sender.getBalance().subtract(amount));
            }

            return completedTx;
        } catch (Exception err){
            System.out.println("Transfer failed: " + err.getMessage());
            return null;
        }
    }
}
