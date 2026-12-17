package com.inheritance.java;


class BankAccount {
    String accountHolder;
    double balance;

    BankAccount(String name, double balance) {
        this.accountHolder = name;
        this.balance = balance;
    }

    void displayBankDetails() {
        System.out.println("Account Holder: " + accountHolder);
        System.out.println("Balance: " + balance);
    }
}

class SavingsAccount extends BankAccount {
    double interestRate;

    SavingsAccount(String name, double balance, double rate) {
        super(name, balance);
        this.interestRate = rate;
    }

    void displaySavingsDetails() {
        displayBankDetails();
        System.out.println("Interest Rate: " + interestRate + "%");
    }
}

class PremiumSavingsAccount extends SavingsAccount {
    double minimumBalance;

    PremiumSavingsAccount(String name, double balance, double rate, double minimum) {
        super(name, balance, rate);
        this.minimumBalance = minimum;
    }

    void displayPremiumDetails() {
        displaySavingsDetails();
        System.out.println("Minimum Balance: " + minimumBalance);
    }
}

public class BankUsingInheritance {
    public static void main(String[] args) {
        PremiumSavingsAccount p =
            new PremiumSavingsAccount("Vishnu", 50000, 7.5, 10000);

        p.displayPremiumDetails();
    }
}


