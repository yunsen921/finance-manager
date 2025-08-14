package com.finance.manager.service;

import com.finance.manager.entity.Transaction;
import com.finance.manager.entity.TransactionType;
import com.finance.manager.repository.TransactionRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class TransactionService {

    private final TransactionRepository transactionRepository;

    public TransactionService(TransactionRepository transactionRepository) {
        this.transactionRepository = transactionRepository;
    }

    public Transaction saveTransaction(Transaction transaction) {
        return transactionRepository.save(transaction);
    }

    public List<Transaction> getTransactionsByUser(Long userId) {
        return transactionRepository.findByUserId(userId);
    }

    public List<Transaction> getMonthlyTransactions(Long userId, YearMonth yearMonth) {
        return transactionRepository.findByUserIdAndMonth(userId, yearMonth);
    }

    public Map<String, Object> getMonthlySummary(Long userId, YearMonth yearMonth) {
        Map<String, Object> summary = new HashMap<>();

        List<Map<String, Object>> categorySummary =
                transactionRepository.getCategorySummary(userId, yearMonth);

        BigDecimal totalIncome = transactionRepository.getTotalAmountByTypeAndMonth(
                userId,
                TransactionType.INCOME,
                yearMonth
        );

        BigDecimal totalExpense = transactionRepository.getTotalAmountByTypeAndMonth(
                userId,
                TransactionType.EXPENSE,
                yearMonth
        );

        totalIncome = (totalIncome == null) ? BigDecimal.ZERO : totalIncome;
        totalExpense = (totalExpense == null) ? BigDecimal.ZERO : totalExpense;

        BigDecimal balance = totalIncome.subtract(totalExpense);

        summary.put("categorySummary", categorySummary);
        summary.put("totalIncome", totalIncome);
        summary.put("totalExpense", totalExpense);
        summary.put("balance", balance);

        return summary;
    }
}
