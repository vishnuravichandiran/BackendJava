package com.oops.java;


class Calculator {

    int add(int a, int b) {
        return a + b;
    }

    double add(double a, double b) {
        return a + b;
    }
}

class Employee {

    double calculateBonus() {
        return 1000;
    }
}

class Developer extends Employee {

    double calculateBonus() {
        return 5000;
    }
}

class Manager extends Employee {

    double calculateBonus() {
        return 10000;
    }
}

class MethodOverloadAndOverride {

    public static void main(String[] args) {

        Calculator c = new Calculator();

        System.out.println("Integer Addition: " + c.add(10, 20));
        System.out.println("Decimal Addition: " + c.add(10.5, 20.5));

        Employee e;

        e = new Developer();
        System.out.println("Developer Bonus: " + e.calculateBonus());

        e = new Manager();
        System.out.println("Manager Bonus: " + e.calculateBonus());
    }
}

