package com.mycompany.app.view;
import java.util.Scanner;

import com.mycompany.app.model.Accounts;
import com.mycompany.app.service.AccountService;

public class LoginMenu {
    private final AccountService accService = new AccountService();
    private final Scanner sc = new Scanner(System.in);

    public void display(){
        try (sc) {
            boolean running = true;
            while (running) {
                System.out.println("==================================");
                System.out.println("Welcome to a simple Banking System");
                System.out.println("==================================");
                System.out.println("1. Log in");
                System.out.println("2. Register");
                System.out.println("3. Exit");
                
                
                int choice = sc.nextInt();
                sc.nextLine();
                switch (choice) {
                    case 1 -> {
                        System.out.println("Enter email: ");
                        String email = sc.nextLine();
                        System.out.println("Enter password: ");
                        String password = sc.nextLine();

                        Accounts currentUser = accService.handleLogin(email, password);
                        if (currentUser != null) {
                            System.out.println("Log in Succesfully");
                            UserDashboard dashboard = new UserDashboard(sc, currentUser);
                            dashboard.display();
                        } else {
                            System.out.println("Invalid credentials");
                        }
                    }
                    case 2 -> {
                        System.out.println("Enter Name: ");
                        String full_name = sc.nextLine();
                        System.out.println("Enter email: ");
                        String newemail = sc.nextLine();
                        System.out.println("Enter password: ");
                        String newpassword = sc.nextLine();

                        Accounts registeredUser = accService.handleRegister(full_name, newemail, newpassword);
                        if (registeredUser != null) {
                            System.out.println("Log in Succesfully");
                            UserDashboard dashboard = new UserDashboard(sc, registeredUser);
                            dashboard.display();
                        }else{
                            System.out.println("Registration failed. Email might already exist.");
                        }
                    }
                    case 3 -> {
                        System.out.println("Goodbye!");
                        running = false;
                    }
                    default -> System.out.println("Invalid Input try again");
                }
            }  
        }
    }
}
