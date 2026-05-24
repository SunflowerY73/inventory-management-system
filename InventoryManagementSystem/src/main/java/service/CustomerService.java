package main.java.service;

import main.java.dao.CustomerDao;
import main.java.entity.Customer;

import java.util.List;

public class CustomerService {
    private CustomerDao customerDao;

    public CustomerService() {
        this.customerDao = new CustomerDao();
    }

    // 添加客户
    public boolean addCustomer(String name, String contact) {
        Customer customer = new Customer(name, contact);
        return customerDao.addCustomer(customer);
    }

    // 编辑客户
    public boolean updateCustomer(int customerId, String name, String contact) {
        Customer customer = new Customer(name, contact);
        customer.setCustomerId(customerId);
        return customerDao.updateCustomer(customer);
    }

    // 删除客户
    public boolean deleteCustomer(int customerId) {
        return customerDao.deleteCustomer(customerId);
    }

    // 获取所有客户
    public List<Customer> getAllCustomers() {
        return customerDao.getAllCustomers();
    }

    // 搜索客户
    public List<Customer> searchCustomers(String keyword) {
        return customerDao.searchCustomersByName(keyword);
    }

    // 根据ID获取客户
    public Customer getCustomerById(int customerId) {
        return customerDao.getCustomerById(customerId);
    }
}