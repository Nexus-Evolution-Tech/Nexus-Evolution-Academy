package com.nexus.evolution.offer;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.nexus.evolution.product.Product;
import com.nexus.evolution.product.ProductRepository;
import com.nexus.evolution.shared.exception.ResourceNotFoundException;
import com.nexus.evolution.offer.dto.CreateOfferRequest;
import com.nexus.evolution.offer.dto.OfferResponse;
import com.nexus.evolution.offer.dto.UpdateOfferRequest;
import com.nexus.evolution.pricing.PricingPlan;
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
        offer.setProduct(findProduct(dto.productId()));
        offer.setPricingPlan(findPricinPlan(dto.pricingPlanId()));
        offer.setBonusText(dto.bonusText());
        offer.setGuaranteeText(dto.guaranteeText());
        offer.setStatus(OfferStatus.DRAFT);
        if (dto.startsAt() == null) offer.setStartsAt(LocalDateTime.now()); else offer.setStartsAt(dto.startsAt());
        offer.setEndsAt(dto.endsAt());

        return offerRepository.save(offer).getId();
    }

    @Transactional
    public void update(Long id, UpdateOfferRequest dto, OfferStatus status) {
        Offer offer = findOffer(id);

        if (dto.name() != null) offer.setName(dto.name());
        if (dto.pricingPlanId() != null)
            offer.setPricingPlan(findPricinPlan(dto.pricingPlanId()));
        if (dto.bonusText() != null) offer.setBonusText(dto.bonusText());
        if (dto.guaranteeText() != null) offer.setGuaranteeText(dto.guaranteeText());
        offer.setStatus(status);
        if (dto.startsAt() != null) offer.setStartsAt(dto.startsAt());
        if (dto.endsAt() != null) offer.setEndsAt(dto.endsAt());
        
        offerRepository.save(offer);
    }

    @Transactional(readOnly = true)
    public OfferResponse findById(Long id) {
        Offer offer = findOffer(id);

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
                offer.getStatus(),
                offer.getStartsAt(),
                offer.getEndsAt()
            );
    }
    
    private Offer findOffer(Long id) {
    	return offerRepository.findById(id)
        	.orElseThrow(() -> new ResourceNotFoundException("Oferta", id));
    }
    
    private PricingPlan findPricinPlan(Long id){
    	return pricingPlanRepository.findById(id)
    		.orElseThrow(() -> new ResourceNotFoundException("Plano de Preço", id));
    }
    
    private Product findProduct(Long id) {
    	return productRepository.findById(id)
    		.orElseThrow(() -> new ResourceNotFoundException("Produto", id));
    }
}
