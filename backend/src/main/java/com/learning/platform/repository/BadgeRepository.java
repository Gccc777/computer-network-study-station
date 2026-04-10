package com.learning.platform.repository;

import com.learning.platform.entity.Badge;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * 徽章数据访问层 (Badge Repository)
 * 
 * 提供徽章定义数据的CRUD操作和查询功能
 * Provides CRUD operations and queries for badge definition data
 * 
 * @author Learning Platform Team
 * @version 1.0
 * @since 2024-01-01
 */
@Repository
public interface BadgeRepository extends JpaRepository<Badge, String> {

    /**
     * 根据徽章代码查询徽章
     * Find badge by code
     */
    Optional<Badge> findByCode(String code);

    /**
     * 查询所有激活的徽章
     * Find all active badges
     */
    List<Badge> findByActiveTrue();

    /**
     * 根据徽章类型查询徽章
     * Find badges by type
     */
    List<Badge> findByBadgeType(String badgeType);

    /**
     * 根据徽章等级查询徽章
     * Find badges by level
     */
    List<Badge> findByBadgeLevel(String badgeLevel);

    /**
     * 根据稀有度查询徽章
     * Find badges by rarity
     */
    List<Badge> findByRarity(String rarity);

    /**
     * 查询所有可见的徽章（激活且非隐藏）
     * Find all visible badges (active and not hidden)
     */
    @Query("SELECT b FROM Badge b WHERE b.active = true AND b.hidden = false ORDER BY b.sortOrder")
    List<Badge> findAllVisibleBadges();

    /**
     * 查询所有徽章并按排序顺序排列
     * Find all badges ordered by sort order
     */
    @Query("SELECT b FROM Badge b ORDER BY b.sortOrder, b.createdAt")
    List<Badge> findAllOrderedBySortOrder();

    /**
     * 根据徽章类型和等级查询徽章
     * Find badge by type and level
     */
    Optional<Badge> findByBadgeTypeAndBadgeLevel(String badgeType, String badgeLevel);

    /**
     * 检查徽章代码是否存在
     * Check if badge code exists
     */
    boolean existsByCode(String code);
}
