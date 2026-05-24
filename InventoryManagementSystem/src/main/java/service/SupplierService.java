package main.java.service;

import main.java.dao.SupplierDao;
import main.java.entity.Supplier;

import java.util.List;

public class SupplierService {
    private SupplierDao supplierDao;

    public SupplierService() {
        this.supplierDao = new SupplierDao();
    }

    // 添加供应商
    public boolean addSupplier(String name, String contact, String status) {
        Supplier supplier = new Supplier(name, contact);
        supplier.setCooperationStatus(status);
        return supplierDao.addSupplier(supplier);
    }

    // 编辑供应商
    public boolean updateSupplier(int supplierId, String name, String contact, String status) {
        Supplier supplier = new Supplier(name, contact);
        supplier.setSupplierId(supplierId);
        supplier.setCooperationStatus(status);
        return supplierDao.updateSupplier(supplier);
    }

    // 删除供应商
    public boolean deleteSupplier(int supplierId) {
        return supplierDao.deleteSupplier(supplierId);
    }

    // 获取所有供应商
    public List<Supplier> getAllSuppliers() {
        return supplierDao.getAllSuppliers();
    }

    // 搜索供应商
    public List<Supplier> searchSuppliers(String keyword) {
        return supplierDao.searchSuppliersByName(keyword);
    }

    // 根据ID获取供应商
    public Supplier getSupplierById(int supplierId) {
        return supplierDao.getSupplierById(supplierId);
    }
}