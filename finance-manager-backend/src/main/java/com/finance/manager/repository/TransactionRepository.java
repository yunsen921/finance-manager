package com.finance.manager.repository;

import com.finance.manager.entity.Transaction;
import com.finance.manager.entity.TransactionType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.List;
import java.util.Map;

public interface TransactionRepository extends JpaRepository<Transaction, Long> {

    @Query("SELECT t FROM Transaction t WHERE t.user.id = :userId")
    List<Transaction> findByUserId(@Param("userId") Long userId);

    @Query("SELECT t FROM Transaction t WHERE t.user.id = :userId AND t.month = :month")
    List<Transaction> findByUserIdAndMonth(@Param("userId") Long userId, @Param("month") YearMonth month);

    @Query("SELECT t.category AS category, SUM(t.amount) AS total " +
            "FROM Transaction t " +
            "WHERE t.user.id = :userId AND t.month = :month " +
            "GROUP BY t.category")
    List<Map<String, Object>> getCategorySummary(
            @Param("userId") Long userId,
            @Param("month") YearMonth month
    );

    @Query("SELECT SUM(t.amount) " +
            "FROM Transaction t " +
            "WHERE t.user.id = :userId AND t.type = :type AND t.month = :month")
    BigDecimal getTotalAmountByTypeAndMonth(
            @Param("userId") Long userId,
            @Param("type") TransactionType type,
            @Param("month") YearMonth month
    );

    @Query("SELECT SUM(t.amount) " +
            "FROM Transaction t " +
            "WHERE t.user.id = :userId AND t.category = :category " +
            "AND t.type = :type AND t.month = :month")
    BigDecimal getCategoryExpensesByMonth(
            @Param("userId") Long userId,
            @Param("category") String category,
            @Param("type") TransactionType type,
            @Param("month") YearMonth month
    );
}
