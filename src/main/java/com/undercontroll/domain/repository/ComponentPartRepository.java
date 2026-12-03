package com.undercontroll.domain.repository;

import com.undercontroll.domain.model.ComponentPart;
import java.util.List;
import java.util.Optional;

public interface ComponentPartRepository {

    ComponentPart save(ComponentPart component);

    boolean existsById(Integer id);

    Optional<ComponentPart> addStock(Integer id, long quantity, Double price);

    void deleteById(Integer id);

    Optional<ComponentPart> findById(Integer id);

    List<ComponentPart> findAll(int limit);

    List<ComponentPart> findLowStock(long maxQuantity, int limit);

    List<ComponentPart> findLowestStock(int limit);

    List<ComponentPart> findByName(String name, int limit);

    List<ComponentPart> searchByName(String name, int limit);

    List<ComponentPart> findByCategory(String category, int limit);

    List<ComponentPart> searchByCategory(String category, int limit);

}
