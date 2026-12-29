package com.sooraj.inventory_service;

import com.sooraj.inventory_service.entity.Medicine;
import com.sooraj.inventory_service.repository.MedicineRepository;
import com.sooraj.inventory_service.service.InventoryService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.math.BigDecimal;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class InventoryServiceTest {

    @Autowired InventoryService inventoryService;
    @Autowired MedicineRepository medicineRepository;

    private Long addMedicine(int quantity) {
        Medicine m = new Medicine();
        m.setName("Test medicine");
        m.setPrice(new BigDecimal("10.00"));
        m.setQuantity(quantity);
        return medicineRepository.save(m).getId();
    }

    private int stockOf(Long id) {
        return medicineRepository.findById(id).orElseThrow().getQuantity();
    }

    @Test
    void cannotReserveMoreThanStock() {
        Long id = addMedicine(1);
        long orderId = System.nanoTime(); // unique on each run

        assertFalse(inventoryService.reserve(orderId, id, 2));
        assertEquals(1, stockOf(id));
    }

    @Test
    void releasingTwiceAddsStockOnlyOnce() {
        // your turn: add 10, reserve 1, release twice,
        // then check the stock is 10
        Long id = addMedicine(10);
        long orderId = System.nanoTime();
        inventoryService.reserve(orderId, id, 1);
        assertEquals(9, stockOf(id));


        inventoryService.release(orderId);
        inventoryService.release(orderId);
        assertEquals(10, stockOf(id));

    }

    @Test
    void onlyOneCanReserveTheLastStrip() {
        Long id = addMedicine(1);
        long base = System.nanoTime();

        long successes = IntStream.range(0,10)
                .parallel()
                .filter(i -> inventoryService.reserve(base + i, id, 1))
                .count();

        assertEquals(1, successes);
        assertEquals(0, stockOf(id));
    }
}