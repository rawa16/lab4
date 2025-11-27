package com.example.login;

import java.util.regex.*;
import java.io.*;
public class User {

    private String userName;
    private String password;

    public User(String userName, String password) {

        Pattern emailPattern = Pattern.compile("^[A-Za-z0-9._%+\\-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");

        Matcher emailMatcher = emailPattern.matcher(userName);

        if (!emailMatcher.matches())
            throw new IllegalArgumentException("Please enter a valid Email as username");

        if (userName.length() > 50)
            throw new IllegalArgumentException("Username is too long, try something shorter");


        Pattern passwordPattern = Pattern.compile("^(?=.*[A-Za-z])(?=.*\\d)(?=.*[!@#$%^&*)(_+])[A-Za-z0-9!@#$%^&*)(_+]+$");



        Matcher passwordMatcher = passwordPattern.matcher(password);
        if (!passwordMatcher.matches())
            throw new IllegalArgumentException("Please enter a valid password");

        if (password.length() < 8)
            throw new IllegalArgumentException("Your password is too short, add more characters");

        if (password.length() > 12)
            throw new IllegalArgumentException("Your password is too long, try a shorter one");

        else {
            this.userName = userName;
            this.password = password;
        }
    }

    public String getName() {
        return userName;
    }

    public String getPassword() {
        return password;
    }

    @Override
    public String toString() {
        return userName + " " + password;
    }

}