
package com.banksystem.report;

import com.banksystem.model.AccountTransaction;
import com.banksystem.model.enums.TransactionType;
import com.banksystem.service.AccountTransactionService;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class TransactionReport {

    private final AccountTransactionService transactionService;

    public TransactionReport(
            AccountTransactionService transactionService) {

        if (transactionService == null) {
            throw new IllegalArgumentException(
                    "Transaction service cannot be null.");
        }

        this.transactionService = transactionService;
    }

    // Get Transaction Count By Type
    public Map<TransactionType, Long> getTransactionCountByType()
            throws SQLException {

        return transactionService.getAllTransactions().stream()
                .collect(Collectors.groupingBy(
                        AccountTransaction::getTransactionType,
                        Collectors.counting()
                ));
    }

    // Get Total Amount By Transaction Type
    public Map<TransactionType, BigDecimal> getTotalAmountByType()
            throws SQLException {

        return transactionService.getAllTransactions().stream()
                .collect(Collectors.groupingBy(
                        AccountTransaction::getTransactionType,
                        Collectors.mapping(
                                AccountTransaction::getAmount,
                                Collectors.reducing(
                                        BigDecimal.ZERO,
                                        BigDecimal::add
                                )
                        )
                ));
    }

    // Get Transactions Above Amount
    public List<AccountTransaction> getTransactionsAboveAmount(
            BigDecimal minimumAmount) throws SQLException {

        if (minimumAmount == null
                || minimumAmount.compareTo(BigDecimal.ZERO) < 0) {

            throw new IllegalArgumentException(
                    "Minimum amount cannot be null or negative.");
        }

        return transactionService.getAllTransactions().stream()
                .filter(transaction ->
                        transaction.getAmount().compareTo(
                                minimumAmount) > 0)
                .sorted(Comparator.comparing(AccountTransaction::getAmount).reversed())
                .toList();
    }

    // Get Largest Transactions
    public List<AccountTransaction> getLargestTransactions(int limit)
            throws SQLException {

        if (limit <= 0) {
            throw new IllegalArgumentException(
                    "Limit must be greater than zero.");
        }

        return transactionService.getAllTransactions().stream()
                .sorted(Comparator.comparing(AccountTransaction::getAmount).reversed())
                .limit(limit)
                .toList();
    }
}
