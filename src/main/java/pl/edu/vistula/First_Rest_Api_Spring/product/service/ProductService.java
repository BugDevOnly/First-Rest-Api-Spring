package pl.edu.vistula.First_Rest_Api_Spring.product.service;

import org.springframework.stereotype.Service;
import pl.edu.vistula.First_Rest_Api_Spring.product.api.request.ProductRequest;
import pl.edu.vistula.First_Rest_Api_Spring.product.api.request.UpdateProductRequest;
import pl.edu.vistula.First_Rest_Api_Spring.product.api.response.ProductResponse;
import pl.edu.vistula.First_Rest_Api_Spring.product.domain.Product;
import pl.edu.vistula.First_Rest_Api_Spring.product.repository.ProductRepository;
import pl.edu.vistula.First_Rest_Api_Spring.product.support.ProductMapper;
import pl.edu.vistula.First_Rest_Api_Spring.product.support.exception.ProductExceptionSupplier;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class ProductService {

    private final ProductRepository productRepository;
    private final ProductMapper productMapper;

    public ProductService(ProductRepository productRepository, ProductMapper productMapper) {
        this.productRepository = productRepository;
        this.productMapper = productMapper;
    }

    public ProductResponse create(ProductRequest productRequest) {
        Product product = productRepository.save(productMapper.toProduct(productRequest));
        return productMapper.toProductResponse(product);
    }

    public ProductResponse find(Long id) {
        Product product = productRepository.findById(id)
                .orElseThrow(ProductExceptionSupplier.productNotFound(id));
        return productMapper.toProductResponse(product);
    }

    public ProductResponse update(Long id, UpdateProductRequest request) {
        Product product = productRepository.findById(id)
                .orElseThrow(ProductExceptionSupplier.productNotFound(id));
        product.setName(request.getName());
        Product updatedProduct = productRepository.save(product);
        return productMapper.toProductResponse(updatedProduct);
    }

    public List<ProductResponse> findAll() {
        return productRepository.findAll().stream()
                .map(productMapper::toProductResponse)
                .collect(Collectors.toList());
    }

    public void delete(Long id) {
        Product product = productRepository.findById(id)
                .orElseThrow(ProductExceptionSupplier.productNotFound(id));
        productRepository.deleteById(product.getId());
    }
}