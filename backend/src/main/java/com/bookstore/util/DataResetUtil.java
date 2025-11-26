package com.bookstore.util;

import org.springframework.core.io.ClassPathResource;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.stream.Collectors;

@Component
public class DataResetUtil {
    
    private final JdbcTemplate jdbcTemplate;
    
    public DataResetUtil(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }
    
    /**
     * 执行数据重置
     * 1. 删除所有订单
     * 2. 删除所有非admin用户
     * 3. 删除所有非初始图书
     * 4. 重置初始图书库存为30
     */
    public void resetData() {
        try {
            // 读取reset-data.sql文件
            ClassPathResource resource = new ClassPathResource("reset-data.sql");
            BufferedReader reader = new BufferedReader(
                new InputStreamReader(resource.getInputStream(), StandardCharsets.UTF_8)
            );
            
            String sql = reader.lines()
                .filter(line -> !line.trim().startsWith("--") && !line.trim().isEmpty())
                .collect(Collectors.joining(" "));
            
            reader.close();
            
            // 分割SQL语句（按分号分割）
            String[] statements = sql.split(";");
            
            // 执行每条SQL语句
            for (String statement : statements) {
                String trimmedStatement = statement.trim();
                if (!trimmedStatement.isEmpty()) {
                    jdbcTemplate.execute(trimmedStatement);
                }
            }
            
        } catch (Exception e) {
            throw new RuntimeException("数据重置失败: " + e.getMessage(), e);
        }
    }
}
