package com.ngovantai.example909.service;

import com.ngovantai.example909.dto.PromotionDTO;

import java.util.List;

public interface PromotionService {
    PromotionDTO createPromotion(PromotionDTO promotionDTO);

    PromotionDTO updatePromotion(Long id, PromotionDTO promotionDTO);

    void deletePromotion(Long id);

    PromotionDTO getPromotionById(Long id);

    List<PromotionDTO> getAllPromotions();
}
