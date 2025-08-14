package com.finance.manager.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.finance.manager.entity.Budget;
import com.finance.manager.entity.User;
import com.finance.manager.repository.UserRepository;
import com.finance.manager.service.BudgetService;
import javax.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;

import java.time.YearMonth;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/budgets")
public class BudgetController {

    private static final Logger log = LoggerFactory.getLogger(BudgetController.class);
    private final BudgetService budgetService;
    private final UserRepository userRepository;

    public BudgetController(BudgetService budgetService, UserRepository userRepository) {
        this.budgetService = budgetService;
        this.userRepository = userRepository;
    }

    /**
     * 创建或更新预算
     */
    @PostMapping
    public ResponseEntity<Budget> createOrUpdateBudget(@Valid @RequestBody Budget budget) {
        try {
            // 提取用户ID（优先从 user 对象获取，否则从 userId 字段获取）
            Long userId = (budget.getUser() != null) ?
                    budget.getUser().getId() :
                    budget.getUserId();

            log.info("提取到用户ID：{}", userId);

            // 校验用户ID
            if (userId == null) {
                String errorMsg = "请求体必须包含用户ID（user.id 或 userId 字段）";
                log.error(errorMsg);
                return ResponseEntity.badRequest().body(null);
            }

            // 关联用户对象（确保用户存在）
            User user = userRepository.findById(userId)
                    .orElseThrow(() -> {
                        log.error("用户不存在：userId={}", userId);
                        return new IllegalArgumentException("用户不存在：userId=" + userId);
                    });

            budget.setUser(user);
            log.info("关联用户ID={} 到预算", userId);

            // 保存预算
            Budget savedBudget = budgetService.saveBudget(budget);
            log.info("预算保存成功：ID={}", savedBudget.getId());

            return ResponseEntity.status(HttpStatus.CREATED).body(savedBudget);

        } catch (Exception e) {
            log.error("创建预算时发生异常", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(null);
        }
    }

    /**
     * 查询用户某个月份的所有预算
     */
    @GetMapping("/user/{userId}/month/{yearMonth}")
    public ResponseEntity<List<Budget>> getBudgetsByUserAndMonth(
            @PathVariable Long userId,
            @PathVariable String yearMonth) { // 改为 String 类型，自动转换为 YearMonth
        YearMonth month = YearMonth.parse(yearMonth);
        log.info("查询用户预算：userId={}, month={}", userId, month);

        List<Budget> budgets = budgetService.getBudgetsByUserAndMonth(userId, month);
        return ResponseEntity.ok(budgets);
    }

    /**
     * 获取用户某个月份的预算汇总
     */
    @GetMapping("/summary/user/{userId}/month/{yearMonth}")
    public ResponseEntity<Map<String, Object>> getBudgetSummary(
            @PathVariable Long userId,
            @PathVariable String yearMonth) { // 改为 String 类型，自动转换为 YearMonth
        YearMonth month = YearMonth.parse(yearMonth);
        log.info("查询预算汇总：userId={}, month={}", userId, month);

        Map<String, Object> summary = budgetService.getBudgetSummary(userId, month);
        return ResponseEntity.ok(summary);
    }

    /**
     * 处理数据校验失败的异常
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, String>> handleValidationExceptions(MethodArgumentNotValidException ex) {
        Map<String, String> errors = new HashMap<>();
        ex.getBindingResult().getAllErrors().forEach((error) -> {
            String fieldName = ((FieldError) error).getField();
            String errorMessage = error.getDefaultMessage();
            errors.put(fieldName, errorMessage);
            log.error("字段校验失败：{}={}", fieldName, errorMessage);
        });
        return ResponseEntity.badRequest().body(errors);
    }

    /**
     * 处理其他参数错误
     */
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<String> handleIllegalArgument(IllegalArgumentException e) {
        log.error("参数错误：{}", e.getMessage());
        return ResponseEntity.badRequest().body(e.getMessage());
    }
}
