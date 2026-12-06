package com.assignment.java;


class EmployeeSalary {

    String employeeName = "Vishnu";

    double calculateSalary(double basicSalary, double allowance) {
        return basicSalary + allowance;
    }

    double calculateNetSalary(double grossSalary, double deductions) {
        return grossSalary - deductions;
    }

    void displayDetails(double grossSalary, double netSalary) {
        System.out.println("Employee Name: " + employeeName);
        System.out.println("Gross Salary: " + grossSalary);
        System.out.println("Net Salary: " + netSalary);
    }

    public static void main(String[] args) {

        EmployeeSalary obj = new EmployeeSalary();

        double gross = obj.calculateSalary(25000, 5000);

        double net = obj.calculateNetSalary(gross, 2000);

        obj.displayDetails(gross, net);
    }
}

