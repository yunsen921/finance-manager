package com.finance.manager.repository;

import com.finance.manager.entity.Budget;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.YearMonth;
import java.util.List;
import java.util.Optional;

public interface BudgetRepository extends JpaRepository<Budget, Long> {
    // 2参数：查询用户某个月份的所有预算
    List<Budget> findByUserIdAndMonth(Long userId, YearMonth month);

    // 3参数：查询用户某个月份某个分类的预算（用于判断是否重复）
    Optional<Budget> findByUserIdAndCategoryAndMonth(Long userId, String category, YearMonth month);
}