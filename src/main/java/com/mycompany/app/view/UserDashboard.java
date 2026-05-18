package com.mycompany.app.view;

import java.math.BigDecimal;
import java.util.Scanner;

import com.mycompany.app.model.Accounts;
import com.mycompany.app.model.Transactions;
import com.mycompany.app.service.AccountService;

public class UserDashboard {

    private final AccountService accService = new AccountService();
    private final Scanner sc;
    private final Accounts currentUser;

    public UserDashboard(Scanner sc, Accounts currentUser) {
        this.sc = sc;
        this.currentUser = currentUser;
    }

    public void display(){

        boolean inDashboard = true;

        while (inDashboard) { 
            System.out.println("==========================");
            System.out.println("        Dashboard");
            System.out.println("==========================");
            System.out.println("Welcome! " + currentUser.getFull_name());
            System.out.println("Remaining Balance: " + currentUser.getBalance());
            System.out.println("--------------------------");
            System.out.println("1. Withdraw");
            System.out.println("2. Deposit");
            System.out.println("3. Transfer");
            System.out.println("4. Logout");

            int choice = sc.nextInt();
            sc.nextLine();
            
            switch (choice) {
                case 1 -> {
                    System.out.println("Enter Amount to Withdraw: ");
                    BigDecimal wtdAmount = sc.nextBigDecimal();
                    sc.nextLine();
                    
                    Transactions tx = accService.withdraw(currentUser, wtdAmount);
                    if (tx != null) {
                        System.out.println("Withdrawal successfull! Remaining balance: " + currentUser.getBalance());
                    }
                }
                case 2 -> {
                    System.out.println("Enter Amount to Deposit");
                    BigDecimal dpstAmount = sc.nextBigDecimal();
                    sc.nextLine();

                    Transactions dpstTx = accService.deposit(currentUser, dpstAmount);
                    if (dpstTx != null) {
                        System.out.println("Deposit Succesfull! New Balance: " + currentUser.getBalance());
                    }
                }
                case 3 -> {
                    System.out.println("Enter Receiver Account ID: ");
                    int receiverId = sc.nextInt();
                    System.out.println("Enter the amount to be transfered: ");
                    BigDecimal tfAmount = sc.nextBigDecimal();
                    sc.nextLine();

                    try {
                        Transactions tx = accService.transfer(currentUser, receiverId, tfAmount);
                        if (tx != null) {
                            System.out.println("Transfered successfully: " + tfAmount + "to: " + currentUser.getId());
                            System.out.println("Your new balance" + currentUser.getBalance());
                        } else {
                            System.out.println("Transfer failed. Please check the Receiver ID.");
                        }
                    }
                    catch (IllegalArgumentException e) {
                        System.out.println("Error: " + e.getMessage());
                    }

                }
                case 4 -> {
                    System.out.println("Logging out....");
                    inDashboard = false;
                }

                
                default -> System.out.println("Invalid option.");
            }
        }


    }
}   
