package cmart.service;

import cmart.dao.CustomerDao;
import cmart.model.Customer;
import cmart.model.PartyFilter;
import cmart.security.Permission;
import cmart.security.SessionContext;
import cmart.util.PartyValidation;
import cmart.util.Validation;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class CustomerService {

    private final CustomerDao customerDao = new CustomerDao();

    public List<String> listNames() throws SQLException {
        return customerDao.findAllNames();
    }

    public List<Customer> listAll() throws SQLException {
        return customerDao.findAll();
    }

    public Customer getById(String id) throws SQLException {
        return customerDao.findById(id);
    }

    public Customer getByName(String name) throws SQLException {
        return customerDao.findByName(name);
    }

    public List<Customer> searchByName(String name) throws SQLException {
        return customerDao.findByNameLike(name);
    }

    public List<Customer> search(PartyFilter filter) throws SQLException {
        return customerDao.findByFilter(filter);
    }

    public List<Customer> listWithCreditDue() throws SQLException {
        SessionContext.require(Permission.CUSTOMER);
        return customerDao.findWithCreditDue();
    }

    public List<String[]> outstandingCsvRows() throws SQLException {
        List<Customer> due = listWithCreditDue();
        List<String[]> rows = new ArrayList<String[]>();
        for (Customer c : due) {
            rows.add(new String[] {
                c.getId(),
                c.getName(),
                c.getPhone(),
                c.getCreditBalance() == null ? "0" : c.getCreditBalance()
            });
        }
        return rows;
    }

    public void save(Customer customer) throws SQLException {
        SessionContext.require(Permission.CUSTOMER);
        validate(customer);
        assertNoDuplicate(customer, null);
        customerDao.insert(customer);
    }

    public void update(Customer customer) throws SQLException {
        SessionContext.require(Permission.CUSTOMER);
        if (Validation.isBlank(customer.getId())) {
            throw new IllegalArgumentException("Select a customer id to update.");
        }
        validate(customer);
        assertNoDuplicate(customer, customer.getId().trim());
        customerDao.update(customer);
    }

    public void delete(String id) throws SQLException {
        SessionContext.require(Permission.CUSTOMER);
        if (Validation.isBlank(id)) {
            throw new IllegalArgumentException("Select a customer id to delete.");
        }
        customerDao.delete(id.trim());
    }

    private void validate(Customer customer) {
        if (customer == null) {
            throw new IllegalArgumentException("Customer is required.");
        }
        PartyValidation.requireName(customer.getName(), "Customer");
        PartyValidation.requirePhone(customer.getPhone(), "Customer");
    }

    private void assertNoDuplicate(Customer customer, String excludeId) throws SQLException {
        Customer byName = customerDao.findByName(customer.getName().trim());
        if (byName != null && (excludeId == null || !excludeId.equals(byName.getId()))) {
            throw new IllegalArgumentException("A customer with this name already exists.");
        }
        Customer byPhone = customerDao.findByPhone(customer.getPhone().trim());
        if (byPhone != null && (excludeId == null || !excludeId.equals(byPhone.getId()))) {
            throw new IllegalArgumentException("A customer with this phone already exists.");
        }
    }
}
