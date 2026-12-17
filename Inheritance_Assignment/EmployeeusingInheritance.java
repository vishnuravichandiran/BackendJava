package com.inheritance.java;


class Employee {
    String name;
    double salary;

    Employee(String name, double salary) {
        this.name = name;
        this.salary = salary;
    }
}

class Developer extends Employee {
    String programmingLanguage;

    Developer(String name, double salary, String language) {
        super(name, salary);
        this.programmingLanguage = language;
    }

    void display() {
        System.out.println("Developer Details");
        System.out.println("Name: " + name);
        System.out.println("Salary: " + salary);
        System.out.println("Programming Language: " + programmingLanguage);
    }
}

class Tester extends Employee {
    String testingTool;

    Tester(String name, double salary, String tool) {
        super(name, salary);
        this.testingTool = tool;
    }

    void display() {
        System.out.println("Tester Details");
        System.out.println("Name: " + name);
        System.out.println("Salary: " + salary);
        System.out.println("Testing Tool: " + testingTool);
    }
}

public class EmployeeusingInheritance {
    public static void main(String[] args) {
        Developer d = new Developer("Vishnu", 30000, "Java");
        Tester t = new Tester("Arun", 25000, "Selenium");

        d.display();
        System.out.println();

        t.display();
    }
}


