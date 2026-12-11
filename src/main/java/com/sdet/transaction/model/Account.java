
package com.sdet.transaction.model;

import java.math.BigDecimal;

public class Account {

    private String accountNumber;
    private String currency;
    private BigDecimal balance;
    private boolean active;

    public Account() {
    }

    public Account(String accountNumber,
                   String currency,
                   BigDecimal balance) {

        this.accountNumber = accountNumber;
        this.currency = currency;
        this.balance = balance;
        this.active = true;
    }

    public String getAccountNumber() {
        return accountNumber;
    }

    public void setAccountNumber(String accountNumber) {
        this.accountNumber = accountNumber;
    }

    public String getCurrency() {
        return currency;
    }

    public void setCurrency(String currency) {
        this.currency = currency;
    }

    public BigDecimal getBalance() {
        return balance;
    }

    public void setBalance(BigDecimal balance) {
        this.balance = balance;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    @Override
    public String toString() {
        return "Account{" +
                "accountNumber='" + accountNumber + '\'' +
                ", currency='" + currency + '\'' +
                ", balance=" + balance +
                ", active=" + active +
                '}';
    }
}
