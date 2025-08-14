package com.finance.manager.service;

import com.finance.manager.entity.Budget;
import com.finance.manager.entity.TransactionType;
import com.finance.manager.repository.BudgetRepository;
import com.finance.manager.repository.TransactionRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
public class BudgetService {

    private static final Logger log = LoggerFactory.getLogger(BudgetService.class);

    private final BudgetRepository budgetRepository;
    private final TransactionRepository transactionRepository;

    public BudgetService(BudgetRepository budgetRepository, TransactionRepository transactionRepository) {
        this.budgetRepository = budgetRepository;
        this.transactionRepository = transactionRepository;
    }

    public Budget saveBudget(Budget budget) {
        log.info("开始保存预算：分类={}, 月份={}, 金额={}",
                budget.getCategory(), budget.getMonth(), budget.getAmount());

        if (budget.getUser() == null || budget.getUser().getId() == null) {
            log.error("保存预算失败：预算未关联有效用户（user 或 user.id 为 null）");
            throw new IllegalArgumentException("预算必须关联有效的用户");
        }

        Long userId = budget.getUser().getId();
        String category = budget.getCategory();
        YearMonth month = budget.getMonth();

        Optional<Budget> existingBudget = budgetRepository.findByUserIdAndCategoryAndMonth(
                userId,
                category,
                month
        );

        Budget savedBudget;
        if (existingBudget.isPresent()) {
            Budget updatedBudget = existingBudget.get();
            updatedBudget.setAmount(budget.getAmount());
            savedBudget = budgetRepository.save(updatedBudget);
            log.info("更新现有预算：ID={}, 新金额={}", updatedBudget.getId(), updatedBudget.getAmount());
        } else {
            savedBudget = budgetRepository.save(budget);
            log.info("创建新预算：ID={}", savedBudget.getId());
        }

        return savedBudget;
    }

    public List<Budget> getBudgetsByUserAndMonth(Long userId, YearMonth yearMonth) {
        log.info("查询用户预算：userId={}, 月份={}", userId, yearMonth);
        return budgetRepository.findByUserIdAndMonth(userId, yearMonth);
    }

    public Map<String, Object> getBudgetSummary(Long userId, YearMonth yearMonth) {
        log.info("生成预算汇总：userId={}, 月份={}", userId, yearMonth);
        Map<String, Object> summary = new HashMap<>();
        List<Budget> budgets = getBudgetsByUserAndMonth(userId, yearMonth);

        for (Budget budget : budgets) {
            String category = budget.getCategory();
            BigDecimal budgetAmount = budget.getAmount();

            BigDecimal actualExpenses = transactionRepository.getCategoryExpensesByMonth(
                    userId,
                    category,
                    TransactionType.EXPENSE,
                    yearMonth
            );
            actualExpenses = Optional.ofNullable(actualExpenses).orElse(BigDecimal.ZERO);

            BigDecimal usagePercentage = BigDecimal.ZERO;
            if (budgetAmount.compareTo(BigDecimal.ZERO) > 0) {
                usagePercentage = actualExpenses
                        .divide(budgetAmount, 2, BigDecimal.ROUND_HALF_UP)
                        .multiply(BigDecimal.valueOf(100));
            }

            boolean isOverBudget = actualExpenses.compareTo(budgetAmount) > 0;

            Map<String, Object> categoryData = new HashMap<>();
            categoryData.put("budgetAmount", budgetAmount);
            categoryData.put("actualExpenses", actualExpenses);
            categoryData.put("usagePercentage", usagePercentage);
            categoryData.put("isOverBudget", isOverBudget);

            summary.put(category, categoryData);
            log.debug("分类 {} 预算统计：预算={}, 实际支出={}, 使用率={}%",
                    category, budgetAmount, actualExpenses, usagePercentage);
        }

        return summary;
    }
}
