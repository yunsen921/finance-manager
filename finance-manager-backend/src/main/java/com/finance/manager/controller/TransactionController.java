package com.finance.manager.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.finance.manager.entity.Transaction;
import com.finance.manager.entity.User;
import com.finance.manager.repository.UserRepository;
import com.finance.manager.service.TransactionService;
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
@RequestMapping("/api/transactions")
public class TransactionController {

    private static final Logger log = LoggerFactory.getLogger(TransactionController.class);
    private final ObjectMapper objectMapper;
    private final TransactionService transactionService;
    private final UserRepository userRepository;

    public TransactionController(TransactionService transactionService, UserRepository userRepository, ObjectMapper objectMapper) {
        this.transactionService = transactionService;
        this.userRepository = userRepository;
        this.objectMapper = objectMapper;
    }

    @PostMapping
    public ResponseEntity<Transaction> createTransaction(@Valid @RequestBody Transaction transaction) {
        try {
            log.info("收到交易请求体（原始JSON）：{}", objectMapper.writeValueAsString(transaction));

            // 关键修复：用三元表达式一次性初始化 userId（只赋值一次，确保是有效 final）
            Long userId = (transaction.getUser() != null) ?
                    transaction.getUser().getId() :
                    transaction.getUserId();

            log.info("提取到用户ID：{}", userId);

            // 校验用户ID
            if (userId == null) {
                String errorMsg = "请求体必须包含用户ID（user.id 或 userId 字段）";
                log.error(errorMsg);
                return ResponseEntity.badRequest().body(null);
            }

            // Lambda 表达式中引用 userId（此时已为有效 final，无报错）
            User user = userRepository.findById(userId)
                    .orElseThrow(() -> {
                        String msg = "用户不存在：userId=" + userId; // 此处引用 userId 无问题
                        log.error(msg);
                        return new IllegalArgumentException(msg);
                    });

            transaction.setUser(user);
            log.info("关联用户ID={} 到交易", userId);

            Transaction savedTransaction = transactionService.saveTransaction(transaction);
            log.info("交易保存成功：ID={}", savedTransaction.getId());

            return new ResponseEntity<>(savedTransaction, HttpStatus.CREATED);

        } catch (Exception e) {
            log.error("创建交易时发生异常", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(null);
        }
    }

    // 其他方法（查询、统计、异常处理）保持不变...
    @GetMapping("/user/{userId}")
    public ResponseEntity<List<Transaction>> getTransactionsByUser(@PathVariable Long userId) {
        log.info("查询用户交易：userId={}", userId);
        List<Transaction> transactions = transactionService.getTransactionsByUser(userId);
        return new ResponseEntity<>(transactions, HttpStatus.OK);
    }

    @GetMapping("/user/{userId}/month/{yearMonth}")
    public ResponseEntity<List<Transaction>> getMonthlyTransactions(
            @PathVariable Long userId,
            @PathVariable String yearMonth) {
        YearMonth month = YearMonth.parse(yearMonth);
        log.info("查询用户月度交易：userId={}, month={}", userId, month);
        List<Transaction> transactions = transactionService.getMonthlyTransactions(userId, month);
        return new ResponseEntity<>(transactions, HttpStatus.OK);
    }

    @GetMapping("/user/{userId}/summary/{yearMonth}")
    public ResponseEntity<Map<String, Object>> getMonthlySummary(
            @PathVariable Long userId,
            @PathVariable String yearMonth) {
        YearMonth month = YearMonth.parse(yearMonth);
        log.info("查询用户月度统计：userId={}, month={}", userId, month);
        Map<String, Object> summary = transactionService.getMonthlySummary(userId, month);
        return new ResponseEntity<>(summary, HttpStatus.OK);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, String>> handleValidationErrors(MethodArgumentNotValidException ex) {
        Map<String, String> errors = new HashMap<>();
        ex.getBindingResult().getAllErrors().forEach(error -> {
            String field = ((FieldError) error).getField();
            String msg = error.getDefaultMessage();
            errors.put(field, msg);
            log.error("字段校验失败：{} -> {}", field, msg);
        });
        return ResponseEntity.badRequest().body(errors);
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<String> handleIllegalArgument(IllegalArgumentException ex) {
        log.error("参数错误：{}", ex.getMessage());
        return ResponseEntity.badRequest().body(ex.getMessage());
    }
}
