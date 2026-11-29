
package com.banksystem.report;

import com.banksystem.model.Transfer;
import com.banksystem.service.TransferService;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class TransferReport {

    private final TransferService transferService;

    public TransferReport(TransferService transferService) {

        if (transferService == null) {
            throw new IllegalArgumentException(
                    "Transfer service cannot be null.");
        }

        this.transferService = transferService;
    }

    // Get Total Transferred Amount
    public BigDecimal getTotalTransferredAmount()
            throws SQLException {

        return transferService.getAllTransfers().stream()
                .map(Transfer::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    // Get Total Sent Per Account
    public Map<Long, BigDecimal> getTotalSentPerAccount()
            throws SQLException {

        return transferService.getAllTransfers().stream()
                .collect(Collectors.groupingBy(
                        Transfer::getFromAccount,
                        Collectors.mapping(
                                Transfer::getAmount,
                                Collectors.reducing(
                                        BigDecimal.ZERO,
                                        BigDecimal::add
                                )
                        )
                ));
    }

    // Get Total Received Per Account
    public Map<Long, BigDecimal> getTotalReceivedPerAccount()
            throws SQLException {

        return transferService.getAllTransfers().stream()
                .collect(Collectors.groupingBy(
                        Transfer::getToAccount,
                        Collectors.mapping(
                                Transfer::getAmount,
                                Collectors.reducing(
                                        BigDecimal.ZERO,
                                        BigDecimal::add
                                )
                        )
                ));
    }

    // Get Largest Transfers
    public List<Transfer> getLargestTransfers(int limit)
            throws SQLException {

        if (limit <= 0) {
            throw new IllegalArgumentException(
                    "Limit must be greater than zero.");
        }

        return transferService.getAllTransfers().stream()
                .sorted((first, second) ->
                        second.getAmount().compareTo(
                                first.getAmount()))
                .limit(limit)
                .collect(Collectors.toList());
    }
}
