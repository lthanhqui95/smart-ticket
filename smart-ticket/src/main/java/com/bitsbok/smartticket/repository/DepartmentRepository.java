package com.bitsbok.smartticket.repository;

import com.bitsbok.smartticket.entity.Department;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Truy cập danh mục bộ phận.
 */
public interface DepartmentRepository extends JpaRepository<Department, Long> {
}
