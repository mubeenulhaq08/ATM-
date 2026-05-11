package com.example.demo.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.example.demo.model.Account;

@Controller
public class AtmController {
    
    // Simulating a database with a single account for the project
    private final Account account = new Account("1234", 1000.0);
    private boolean loggedIn = false;
    private String screenMessage = "Welcome! Please enter your 4-digit PIN.";

    @GetMapping("/")
    public String showAtm(Model model) {
        model.addAttribute("loggedIn", loggedIn);
        model.addAttribute("message", screenMessage);
        return "index"; // This tells Java to load index.html
    }

    @PostMapping("/login")
    public String login(@RequestParam String pin) {
        if (account.verifyPin(pin)) {
            loggedIn = true;
            screenMessage = "Login successful. Choose an option below.";
        } else {
            screenMessage = "Incorrect PIN. Please try again.";
        }
        return "redirect:/";
    }

    @PostMapping("/transaction")
    public String handleTransaction(@RequestParam String action, 
                                    @RequestParam(defaultValue = "0") double amount) {
        if (!loggedIn) return "redirect:/";

        switch (action) {
            case "balance" -> screenMessage = "Your current balance is: $" + account.getBalance();
            case "deposit" -> {
                if (account.deposit(amount)) {
                    screenMessage = "Deposited $" + amount + ". New balance: $" + account.getBalance();
                } else {
                    screenMessage = "Invalid deposit amount.";
                }
            }
            case "withdraw" -> {
                if (account.withdraw(amount)) {
                    screenMessage = "Withdrew $" + amount + ". Remaining: $" + account.getBalance();
                } else {
                    screenMessage = "Invalid amount or insufficient funds.";
                }
            }
        }
        return "redirect:/";
    }

    @PostMapping("/logout")
    public String logout() {
        loggedIn = false;
        screenMessage = "Logged out. Please enter your 4-digit PIN to start.";
        return "redirect:/";
    }
}