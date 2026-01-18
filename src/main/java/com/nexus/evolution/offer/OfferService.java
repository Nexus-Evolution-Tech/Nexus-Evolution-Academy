package com.nexus.evolution.offer;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.nexus.evolution.product.ProductRepository;
import com.nexus.evolution.offer.dto.CreateOfferRequest;
import com.nexus.evolution.offer.dto.OfferResponse;
import com.nexus.evolution.offer.dto.UpdateOfferRequest;
import com.nexus.evolution.pricing.PricingPlanRepository;

@Service
public class OfferService {

    private final OfferRepository offerRepository;
    private final ProductRepository productRepository;
    private final PricingPlanRepository pricingPlanRepository;

    public OfferService(OfferRepository offerRepository,
                        ProductRepository productRepository,
                        PricingPlanRepository pricingPlanRepository) {
        this.offerRepository = offerRepository;
        this.productRepository = productRepository;
        this.pricingPlanRepository = pricingPlanRepository;
    }

    @Transactional
    public Long create(CreateOfferRequest dto) {
        Offer offer = new Offer();
        offer.setName(dto.name());
        offer.setProduct(productRepository.findById(dto.productId())
            .orElseThrow(() -> new RuntimeException("Produto não encontrado")));
        offer.setPricingPlan(pricingPlanRepository.findById(dto.pricingPlanId())
            .orElseThrow(() -> new RuntimeException("PricingPlan não encontrado")));
        offer.setBonusText(dto.bonusText());
        offer.setGuaranteeText(dto.guaranteeText());
        offer.setActive(true);

        return offerRepository.save(offer).getId();
    }

    @Transactional
    public void update(Long id, UpdateOfferRequest dto) {
        Offer offer = offerRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Offer não encontrada"));

        if (dto.name() != null) offer.setName(dto.name());
        if (dto.pricingPlanId() != null)
            offer.setPricingPlan(pricingPlanRepository.findById(dto.pricingPlanId())
                .orElseThrow(() -> new RuntimeException("PricingPlan não encontrado")));
        if (dto.bonusText() != null) offer.setBonusText(dto.bonusText());
        if (dto.guaranteeText() != null) offer.setGuaranteeText(dto.guaranteeText());
        if (dto.active() != null) offer.setActive(dto.active());

        offerRepository.save(offer);
    }

    @Transactional(readOnly = true)
    public OfferResponse findById(Long id) {
        Offer offer = offerRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Offer não encontrada"));

        return mapToResponse(offer);
    }
    
    @Transactional(readOnly = true)
    public List<OfferResponse> findAll(){
    	return offerRepository.findAll().stream().map(this::mapToResponse).toList();
    }
    
    private OfferResponse mapToResponse(Offer offer) {
    	return new OfferResponse(
                offer.getId(),
                offer.getName(),
                offer.getProduct().getId(),
                offer.getPricingPlan().getId(),
                offer.getBonusText(),
                offer.getGuaranteeText(),
                offer.getActive()
            );
    }
}
