package com.sooraj.inventory_service.service;

import com.sooraj.inventory_service.entity.Medicine;
import com.sooraj.inventory_service.entity.ReservationStatus;
import com.sooraj.inventory_service.entity.StockReservation;
import com.sooraj.inventory_service.repository.MedicineRepository;
import com.sooraj.inventory_service.repository.StockReservationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class InventoryService {

    private final MedicineRepository medicineRepository;
    private final StockReservationRepository reservationRepository;

    @Transactional
    public boolean reserve(Long orderId, Long medicineId, int qty) {

        Optional<StockReservation> existing = reservationRepository.findByOrderId(orderId);
        if (existing.isPresent()) {
            return existing.get().getStatus() == ReservationStatus.RESERVED;
        }

        int rowsUpdated = medicineRepository.reduceStock(medicineId, qty);

        if(rowsUpdated == 0) return false;

        StockReservation reservation = new StockReservation();
        reservation.setOrderId(orderId);
        reservation.setMedicineId(medicineId);
        reservation.setQuantity(qty);
        reservation.setStatus(ReservationStatus.RESERVED);


        reservationRepository.save(reservation);
        return true;


    }

    @Transactional
    public void release(Long orderId) {

        Optional<StockReservation> existing = reservationRepository.findByOrderId(orderId);


        if (existing.isEmpty() ||
                existing.get().getStatus() != ReservationStatus.RESERVED) {
            return;
        }

        StockReservation reservation = existing.get();

        medicineRepository.increaseStock(reservation.getMedicineId(), reservation.getQuantity());

        reservation.setStatus(ReservationStatus.RELEASED);
    }
}
