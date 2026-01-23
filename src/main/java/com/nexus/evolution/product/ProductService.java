package com.nexus.evolution.product;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.nexus.evolution.course.Course;
import com.nexus.evolution.course.CourseRepository;
import com.nexus.evolution.pricing.PricingPlan;
import com.nexus.evolution.product.dto.CreateProductRequest;
import com.nexus.evolution.product.dto.ProductResponse;
import com.nexus.evolution.product.dto.UpdateProductRequest;
import com.nexus.evolution.shared.exception.ResourceNotFoundException;

@Service
public class ProductService {

    private final ProductRepository productRepository;
    private final CourseRepository courseRepository;

    public ProductService(
        ProductRepository productRepository,
        CourseRepository courseRepository
    ) {
        this.productRepository = productRepository;
        this.courseRepository = courseRepository;
    }
    
    @Transactional(readOnly = true)
    public List<ProductResponse> findAll(){
    	return productRepository.findAll().stream().map(this::mapToResponse).toList();
    }

    @Transactional
    public Long create(CreateProductRequest dto, ProductType type) {
        Product product = new Product();
        product.setName(dto.name());
        product.setDescription(dto.description());
        product.setType(type);
        product.setActive(true);

        if (dto.courseId() != null) {
            Course course = courseRepository.findById(dto.courseId())
                .orElseThrow();
            product.setCourse(course);
        }

        return productRepository.save(product).getId();
    }
    
    @Transactional(readOnly = true)
    public ProductResponse findById(Long id) {
        Product product = findProduct(id);

        return mapToResponse(product);
    }
    
    @Transactional
    public void update(Long id, UpdateProductRequest dto, ProductType type) {
        Product product = findProduct(id);

        if (dto.name() != null) {
            product.setName(dto.name());
        }

        if (dto.description() != null) {
            product.setDescription(dto.description());
        }
        
        product.setType(type);

        if (dto.active() != null) {
            product.setActive(dto.active());
        }
    }
    
    private ProductResponse mapToResponse(Product product) {
        return new ProductResponse(
            product.getId(),
            product.getName(),
            product.getDescription(),
            product.getType(),
            product.getActive(),
            product.getCourse() != null ? product.getCourse().getId() : null
        );
    }
    
    private Product findProduct(Long id){
    	return productRepository.findById(id)
    			.orElseThrow(() -> new ResourceNotFoundException("Produto", id));
    }
}

