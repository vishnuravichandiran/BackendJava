package com.cunstructor.jajva;


class BankAccount {

    int accountNumber;
    String holderName;
    double balance;

    BankAccount() {
        accountNumber = 1001;
        holderName = "Priya";
        balance = 5000.0;
    }

    void displayAccount() {
        System.out.println("Account Number: " + accountNumber);
        System.out.println("Holder Name: " + holderName);
        System.out.println("Balance: " + balance);

    }

    public static void main(String[] args) {

        BankAccount obj1 = new BankAccount();
        BankAccount obj2 = new BankAccount();

        obj1.displayAccount();
        obj2.displayAccount();
    }
}

