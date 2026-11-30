package com.bitsbok.smartticket.repository;

import com.bitsbok.smartticket.entity.AiAnalysis;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Đọc và ghi lịch sử phân tích của yêu cầu hỗ trợ.
 */
public interface AiAnalysisRepository extends JpaRepository<AiAnalysis, Long> {
}
