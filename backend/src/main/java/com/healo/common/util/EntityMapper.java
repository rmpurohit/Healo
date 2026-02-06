package com.healo.common.util;

/**
 * Generic interface for entity-to-DTO mapping.
 * Implements the Mapper Pattern for consistent conversion across the application.
 * 
 * Benefits:
 * - Consistent mapping approach
 * - Easy to test
 * - Follows Interface Segregation Principle (ISP)
 * 
 * @param <E> Entity type
 * @param <D> DTO type
 */
public interface EntityMapper<E, D> {

    /**
     * Converts an entity to its DTO representation.
     *
     * @param entity The entity to convert
     * @return The DTO representation
     */
    D toDto(E entity);

    /**
     * Converts a DTO to its entity representation.
     * Note: This typically creates a new entity; for updates, use dedicated update methods.
     *
     * @param dto The DTO to convert
     * @return The entity representation
     */
    E toEntity(D dto);
}
