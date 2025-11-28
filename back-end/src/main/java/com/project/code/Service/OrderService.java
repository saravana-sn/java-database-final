package com.project.code.Service;


import com.project.code.Model.*;
import com.project.code.Repo.*;
import jakarta.persistence.criteria.Order;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class OrderService {

    @Autowired
    private StoreRepository storeRepository;
    @Autowired
    private ProductRepository productRepository;
    @Autowired
    private CustomerRepository customerRepository;
    @Autowired
    private InventoryRepository inventoryRepository;
    @Autowired
    private OrderDetailsRepository orderDetailsRepository;
    @Autowired
    private OrderItemRepository orderItemRepository;

// 1. **saveOrder Method**:
//    - Processes a customer's order, including saving the order details and associated items.
//    - Parameters: `PlaceOrderRequestDTO placeOrderRequest` (Request data for placing an order)
//    - Return Type: `void` (This method doesn't return anything, it just processes the order)
    public void saveOrder(PlaceOrderRequestDTO placeOrderRequestDTO) {

// 2. **Retrieve or Create the Customer**:
//    - Check if the customer exists by their email using `findByEmail`.
//    - If the customer exists, use the existing customer; otherwise, create and save a new customer using `customerRepository.save()`.
        Customer customer = new Customer();
        Customer existingCustomer = customerRepository.findByEmail(placeOrderRequestDTO.getCustomerEmail());
        if (existingCustomer == null) {
            customer.setEmail(placeOrderRequestDTO.getCustomerEmail());
            customer.setName(placeOrderRequestDTO.getCustomerName());
            customer.setName(placeOrderRequestDTO.getCustomerName());
            customerRepository.save(customer);
        }else {
            customer = existingCustomer;
        }

// 3. **Retrieve the Store**:
//    - Fetch the store by ID from `storeRepository`.
//    - If the store doesn't exist, throw an exception. Use `storeRepository.findById()`.
        Store store = storeRepository.findById(placeOrderRequestDTO.getStoreId())
                .orElseThrow(() -> new RuntimeException("Store not found!"));

// 4. **Create OrderDetails**:
//    - Create a new `OrderDetails` object and set customer, store, total price, and the current timestamp.
//    - Set the order date using `java.time.LocalDateTime.now()` and save the order with `orderDetailsRepository.save()`.
        OrderDetails orderDetails = new OrderDetails();
        orderDetails.setCustomer(customer);
        orderDetails.setStore(store);
        orderDetails.setTotalPrice(placeOrderRequestDTO.getTotalPrice());
        orderDetails.setOrderDate(LocalDateTime.now());
        orderDetailsRepository.save(orderDetails);

// 5. **Create and Save OrderItems**:
//    - For each product purchased, find the corresponding inventory, update stock levels, and save the changes using `inventoryRepository.save()`.
//    - Create and save `OrderItem` for each product and associate it with the `OrderDetails` using `orderItemRepository.save()`.
        List<PurchaseProductDTO> purchasedProducts = placeOrderRequestDTO.getPurchaseProduct();
        for (PurchaseProductDTO productDTO : purchasedProducts) {
            OrderItem orderItem = new OrderItem();
            Inventory inventory = inventoryRepository.findByProductIdandStoreId(productDTO.getId(), store.getId());
            inventory.setStockLevel(inventory.getStockLevel() - productDTO.getQuantity());
            inventoryRepository.save(inventory);
            orderItem.setOrderDetails(orderDetails);
            orderItem.setPrice(productDTO.getPrice() * productDTO.getQuantity());
            orderItem.setQuantity(productDTO.getQuantity());
            orderItem.setProduct(productRepository.findByid(productDTO.getId()));
            orderItemRepository.save(orderItem);
        }
    }
}
