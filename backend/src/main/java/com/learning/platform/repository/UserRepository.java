package com.learning.platform.repository;

import com.learning.platform.entity.User;
import com.learning.platform.enums.UserRole;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * 用户数据访问接口
 */
@Repository
public interface UserRepository extends JpaRepository<User, String> {
    
    Optional<User> findByUsername(String username);
    
    Optional<User> findByEmail(String email);
    
    boolean existsByUsername(String username);
    
    boolean existsByEmail(String email);
    
    /**
     * 根据角色查找用户
     */
    List<User> findByRole(UserRole role);
    
    /**
     * 根据角色分页查找用户
     */
    Page<User> findByRole(UserRole role, Pageable pageable);
    
    /**
     * 根据学号查找学生
     */
    Optional<User> findByStudentId(String studentId);
    
    /**
     * 根据专业查找学生
     */
    List<User> findByMajor(String major);
    
    /**
     * 根据年级查找学生
     */
    List<User> findByGrade(Integer grade);
    
    /**
     * 搜索用户（按用户名或邮箱模糊匹配）
     */
    @Query("SELECT u FROM User u WHERE u.username LIKE %:keyword% OR u.email LIKE %:keyword%")
    Page<User> searchUsers(@Param("keyword") String keyword, Pageable pageable);
    
    /**
     * 查找启用的用户
     */
    List<User> findByEnabledTrue();
    
    /**
     * 统计各角色用户数量
     */
    @Query("SELECT u.role, COUNT(u) FROM User u GROUP BY u.role")
    List<Object[]> countUsersByRole();
}
