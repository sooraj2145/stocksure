package com.sooraj.inventory_service.repository;

import com.sooraj.inventory_service.entity.Medicine;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface MedicineRepository extends JpaRepository<Medicine,Long> {

    @Modifying
    @Query("""
            update Medicine m
            set m.quantity = m.quantity - :qty
            where m.id = :id and m.quantity >= :qty
    """)
    int reduceStock(@Param("id") Long id, @Param("qty") int qty);

    @Modifying
    @Query("update Medicine m set m.quantity = m.quantity + :qty where m.id = :id")
    int increaseStock(@Param("id") Long id, @Param("qty") int qty);
}
