package org.example.microservices.order.dto;

import java.util.List;

public class CustomerOrdersDTO {

    private CustomerDTO customer;
    private List<OrderResponseDTO> orders;

    public CustomerOrdersDTO() {
    }

    public CustomerOrdersDTO(CustomerDTO customer, List<OrderResponseDTO> orders) {
        this.customer = customer;
        this.orders = orders;
    }

    public CustomerDTO getCustomer() {
        return customer;
    }

    public void setCustomer(CustomerDTO customer) {
        this.customer = customer;
    }

    public List<OrderResponseDTO> getOrders() {
        return orders;
    }

    public void setOrders(List<OrderResponseDTO> orders) {
        this.orders = orders;
    }

    @Override
    public String toString() {
        return "CustomerOrdersDTO{" +
                "customer=" + customer +
                ", orders=" + orders +
                '}';
    }
}
