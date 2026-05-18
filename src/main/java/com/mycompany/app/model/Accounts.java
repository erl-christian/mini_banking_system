package com.mycompany.app.model;

import java.math.BigDecimal;

public class Accounts {

    private int id;
    private String full_name;
    private BigDecimal balance;
    private String email;
    private String password;

    public Accounts(int id, String full_name, String email, String password, BigDecimal balance) {
        this.id = id;
        this.full_name = full_name;
        this.balance = balance;
        this.email = email;
        this.password = password;
    }

    public Accounts(String full_name, String email, String password, BigDecimal balance) {
        this.full_name = full_name;
        this.email = email;
        this.password = password;
        this.balance = balance;
    }

    public BigDecimal getBalance() {
        return balance;
    }

    public String getEmail() {
        return email;
    }

    public String getFull_name() {
        return full_name;
    }

    public String getPassword() {
        return password;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public void setBalance(BigDecimal balance) {
        this.balance = balance;
    }

    public void setFull_name(String full_name) {
        this.full_name = full_name;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }


}
