package com.sooraj.inventory_service.controller;


import com.sooraj.inventory_service.entity.Medicine;
import com.sooraj.inventory_service.repository.MedicineRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/medicines")
@RequiredArgsConstructor
public class MedicineController {

    private final MedicineRepository medicineRepository;

    @PostMapping
    public Medicine create(@RequestBody Medicine medicine){
        return medicineRepository.save(medicine);
    }

    @GetMapping
    public List<Medicine> findAll(){
        return medicineRepository.findAll();
    }
}
