package com.oops.java;


class BankAccount {

    private String holderName;
    private double balance;

    void setHolderName(String name) {
        holderName = name;
    }

    String getHolderName() {
        return holderName;
    }

    void setBalance(double amount) {
        if (amount >= 0) {
            balance = amount;
        }
    }

    double getBalance() {
        return balance;
    }

    void withdraw(double amount) {

        if (amount > 0 && amount <= balance) {
            balance = balance - amount;
            System.out.println("Withdrawal Successful");
        }
        else {
            System.out.println("Insufficient Balance");
        }
    }

    public static void main(String[] args) {

        BankAccount obj = new BankAccount();

        obj.setHolderName("Arun");
        obj.setBalance(10000);

        System.out.println("Account Holder: " + obj.getHolderName());
        System.out.println("Balance: " + obj.getBalance());

        obj.withdraw(3000);

        System.out.println("Remaining Balance: " + obj.getBalance());

        obj.withdraw(8000);
    }
}


