package com.mounim.tp_angular.products;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class ProductService {

    private final Map<Long, Product> products = new LinkedHashMap<>();
    private long nextId = 1;

    public ProductService() {
        addProduct(new CreateProductRequest("Ordinateur Portable", new BigDecimal("1300.00"), true));
        addProduct(new CreateProductRequest("Imprimante Multifonction", new BigDecimal("300.00"), false));
        addProduct(new CreateProductRequest("Smartphone 5G", new BigDecimal("800.00"), true));
    }

    // Les requêtes HTTP peuvent s'exécuter en parallèle : protéger le stockage en mémoire.
    public synchronized List<Product> getAllProducts() {
        return List.copyOf(products.values());
    }

    public synchronized Product getProduct(long id) {
        Product product = products.get(id);
        if (product == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Produit introuvable : " + id);
        }
        return product;
    }

    public synchronized Product addProduct(CreateProductRequest request) {
        Product product = new Product(nextId++, request.name(), request.price(), request.selected());
        products.put(product.id(), product);
        return product;
    }

    public synchronized Product updateSelection(long id, boolean selected) {
        Product current = getProduct(id);
        Product updated = new Product(current.id(), current.name(), current.price(), selected);
        products.put(id, updated);
        return updated;
    }

    public synchronized void deleteProduct(long id) {
        getProduct(id);
        products.remove(id);
    }
}
