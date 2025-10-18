package services;

import java.util.List;
import java.util.concurrent.Semaphore;

import daos.Dao;
import daos.SupplyDao;
import model.Supply;
import model.Warehouse;

public class WarehouseService {

    private Warehouse warehouse;

    private Dao<Supply, String> supplyDao;

    private Semaphore semaphore = new Semaphore(1);

    public WarehouseService() {
        warehouse = new Warehouse();
        this.supplyDao = new SupplyDao();
        supplyDao = new SupplyDao();
    
    }

    public Supply addSupply(String name, double unitPrice, int quantity) throws Exception {
        Supply nuevo = new Supply();
        nuevo.setName(name);
        nuevo.setUnitPrice(unitPrice);
        nuevo.setQuantity(quantity);

        throw new UnsupportedOperationException("Not implemented yet");
    }

    public Supply increaseSupply(Supply supply) throws Exception {
        Supply nuevo = new Supply();
        Supply s = buscarSupply(name);
        if (s == null) {
            throw new Exception("Supply does not exist");
        }
        s.setQuantity(s.getQuantity() + quantity);
        SupplyDao supplyDao = new SupplyDao();
        supplyDao.update(s);
        return s;
    }

    public Supply decreaseSupply(Supply supply) throws Exception {
        //TODO implement decreaseSupply
        throw new UnsupportedOperationException("Not implemented yet");
    }

    public static Warehouse getWarehouse() {
        List<Supply> supplies = supplyDao.findAll();
        warehouse.setSupplies(supplies);
        return warehouse;
    }

    public Supply getSupply(String name) throws Exception {
        Supply supply = supplyDao.findById(name);
        if (supply == null) {
            throw new Exception("Supply with name " + name + " does not exist.");
        }
        supply.setWarehouse(warehouse);
        return supply;
    }
    
    public Supply buscarSupply(String name) {
        for (Supply s : warehouse.getSupplies()) {
            if (s.getName().equals(name)) {
                return s;
            }
        }
        return null;
    }


}
