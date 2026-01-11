package com.ngovantai.example909.service;

import com.ngovantai.example909.dto.BillDTO;
import com.ngovantai.example909.entity.Bill;

import java.io.ByteArrayInputStream;
import java.util.List;

public interface BillService {
    List<Bill> getAll();

    Bill getById(Long id);

    Bill create(BillDTO dto);

    ByteArrayInputStream exportPdf(Long billId);
}
