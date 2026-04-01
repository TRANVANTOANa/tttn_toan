// package com.toan.example10.service.impl;

// import lombok.AllArgsConstructor;
// import org.springframework.stereotype.Service;
// import com.toan.example10.entity.Product;
// import com.toan.example10.service.ProductService;
// import com.toan.example10.repository.ProductRepository;

// import java.util.List;
// import java.util.Optional;

// @Service
// @AllArgsConstructor
// public class ProductServiceImpl implements ProductService {

//     private final ProductRepository productRepository;

//     @Override
//     public Product createProduct(Product product) {
//         return productRepository.save(product);
//     }

//     @Override
//     public Optional<Product> getProductById(Long productId) {
//         Optional<Product> optionalProduct = productRepository.findById(productId);
//         return optionalProduct;
//     }

//     @Override
//     public List<Product> getAllProducts() {
//         return productRepository.findAll();
//     }

//     @Override
//     public Product updateProduct(Product product) {
//         Optional<Product> optionalProduct = productRepository.findById(product.getId());

//         if (optionalProduct.isPresent()) {
//             Product existingProduct = optionalProduct.get();
//             existingProduct.setTitle(product.getTitle());
//             existingProduct.setDescription(product.getDescription());
//             existingProduct.setPhoto(product.getPhoto());
//             existingProduct.setPrice(product.getPrice());
//             existingProduct.setCategory(product.getCategory());
//             return productRepository.save(existingProduct);
//         }
//         return null;
//     }

//     @Override
//     public void deleteProduct(Long productId) {
//         productRepository.deleteById(productId);
//     }
// }
