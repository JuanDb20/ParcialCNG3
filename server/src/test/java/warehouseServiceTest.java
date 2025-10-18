import static org.junit.Assert.assertTrue;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.net.Socket;
import java.sql.Connection;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.CountDownLatch;
import java.util.stream.Collectors;

import org.junit.BeforeClass;
import org.junit.FixMethodOrder;
import org.junit.Test;
import org.junit.runners.MethodSorters;

import com.google.gson.Gson;
import com.google.gson.JsonObject;

import DBConfig.ConnectionManager;
import model.Supply;
import model.Warehouse;

@FixMethodOrder(MethodSorters.NAME_ASCENDING)
public class warehouseServiceTest {
    private class Request {
        public String action;
        public Map<String, String> data;
    }

    private class Response {
        public String status;
        public JsonObject data;
    }

    private static Gson gson = new Gson();
    private static Connection connection;
    private static int port = Server.port;

    @BeforeClass
    public static void init() throws Exception {
        System.out.println("Starting test...");
        connection = ConnectionManager.getInstance("jdbc:h2:mem:warehouse_manager_db", "sa", "").getConnection();
        new Thread(() -> {
            try {
                new Server().init();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }).start();
        Thread.sleep(2000);
    }

    public Response addSupply(String name, double price, int quantity, BufferedReader reader,
            BufferedWriter writer) throws Exception {
        Request request = new Request();
        request.action = "ADD_SUPPLY";
        request.data = Map.of("name", name, "price", String.valueOf(price), "quantity", String.valueOf(quantity));

        String jsonRequest = gson.toJson(request);
        writer.write(jsonRequest);
        writer.newLine();
        writer.flush();

        String line = reader.readLine();
        Response response = gson.fromJson(line, Response.class);
        return response;
    }

    @Test
    public void A_testAddSupply() throws Exception {
        Socket socket = new Socket("localhost", port);
        BufferedReader reader = new BufferedReader(new InputStreamReader(socket.getInputStream()));
        BufferedWriter writer = new BufferedWriter(new OutputStreamWriter(socket.getOutputStream()));
        Response response = addSupply("Test Supply", 1000.0, 10, reader, writer);

        System.out.println(response);

        socket.close();
        assert response.status.equals("ok");
        Supply supply = gson.fromJson(response.data, Supply.class);

        assert supply.getName().equals("Test Supply");
        assert supply.getUnitPrice() == 1000.0;
        assert supply.getQuantity() == 10;
        assert supply.getWarehouse() != null;
        assert supply.getWarehouse().getTotalValue() == 10000.0;
    }

    public Response increaseSupply(String name, int amount, BufferedReader reader, BufferedWriter writer)
            throws Exception {
        Request request = new Request();
        request.action = "INCREASE_SUPPLY";
        request.data = Map.of("name", name, "amount", String.valueOf(amount));

        String jsonRequest = gson.toJson(request);
        writer.write(jsonRequest);
        writer.newLine();
        writer.flush();

        String line = reader.readLine();
        Response response = gson.fromJson(line, Response.class);
        return response;
    }

    @Test
    public void B_testIncreaseSupply() throws Exception {
        Socket socket = new Socket("localhost", port);
        BufferedReader reader = new BufferedReader(new InputStreamReader(socket.getInputStream()));
        BufferedWriter writer = new BufferedWriter(new OutputStreamWriter(socket.getOutputStream()));
        Response response = increaseSupply("Test Supply", 5, reader, writer);

        System.out.println(response);
        socket.close();
        assert response.status.equals("ok");
        Supply supply = gson.fromJson(response.data, Supply.class);

        assert supply.getName().equals("Test Supply");
        assert supply.getUnitPrice() == 1000.0;
        assert supply.getQuantity() == 15;
        assert supply.getWarehouse() != null;
        assert supply.getWarehouse().getTotalValue() == 15000.0;

    }

    @Test
    public void C_testDecreaseSupply() throws Exception {
        Socket socket = new Socket("localhost", port);

        Request request = new Request();
        request.action = "DECREASE_SUPPLY";
        request.data = Map.of("name", "Test Supply", "amount", "8");
        BufferedReader reader = new BufferedReader(new InputStreamReader(socket.getInputStream()));
        BufferedWriter writer = new BufferedWriter(new OutputStreamWriter(socket.getOutputStream()));
        String jsonRequest = gson.toJson(request);
        writer.write(jsonRequest);
        writer.newLine();
        writer.flush();

        String line = reader.readLine();
        Response response = gson.fromJson(line, Response.class);
        System.out.println(response);

        socket.close();

        assert response.status.equals("ok");
        Supply supply = gson.fromJson(response.data, Supply.class);

        assert supply.getName().equals("Test Supply");
        assert supply.getUnitPrice() == 1000.0;
        assert supply.getQuantity() == 7;
        assert supply.getWarehouse() != null;
        assert supply.getWarehouse().getTotalValue() == 7000.0;

    }

    @Test
    public void D_testDecreasePocketFailed() throws Exception {
        Socket socket = new Socket("localhost", port);

        Request request = new Request();
        request.action = "DECREASE_SUPPLY";
        request.data = Map.of("name", "Test Supply", "amount", "10");
        BufferedReader reader = new BufferedReader(new InputStreamReader(socket.getInputStream()));
        BufferedWriter writer = new BufferedWriter(new OutputStreamWriter(socket.getOutputStream()));
        String jsonRequest = gson.toJson(request);
        writer.write(jsonRequest);
        writer.newLine();
        writer.flush();

        String line = reader.readLine();
        Response response = gson.fromJson(line, Response.class);
        System.out.println(response);

        socket.close();

        assert response.status.equals("error");

    }

    public Warehouse getWarehouse() throws Exception {
        Socket socket = new Socket("localhost", port);

        Request request = new Request();
        request.action = "GET_WAREHOUSE";
        request.data = Map.of();
        BufferedReader reader = new BufferedReader(new InputStreamReader(socket.getInputStream()));
        BufferedWriter writer = new BufferedWriter(new OutputStreamWriter(socket.getOutputStream()));
        String jsonRequest = gson.toJson(request);
        writer.write(jsonRequest);
        writer.newLine();
        writer.flush();

        String line = reader.readLine();
        Response response = gson.fromJson(line, Response.class);
        System.out.println(response);

        socket.close();
        assert response.status.equals("ok");
        Warehouse responseWarehouse = gson.fromJson(response.data, Warehouse.class);
        return responseWarehouse;
    }

    @Test
    public void E_testGetWarehouse() throws Exception {
        Warehouse responseWarehouse = getWarehouse();

        assert responseWarehouse.getTotalValue() == 7000.0;
        assert responseWarehouse.getSupplies().size() == 1;
        Supply supply = responseWarehouse.getSupplies().get(0);
        assert supply.getName().equals("Test Supply");
        assert supply.getUnitPrice() == 1000.0;
        assert supply.getQuantity() == 7;
    }

    @Test
    public void F_testConcurrence() throws Exception {

        int n = 100;

        CountDownLatch ready = new CountDownLatch(n);
        CountDownLatch start = new CountDownLatch(1);
        CountDownLatch done = new CountDownLatch(n);

        List<ConcurrentTest> tests = new ArrayList<>();
        for (int i = 0; i < n; i++) {
            ConcurrentTest test = new ConcurrentTest(i, ready, start, done);
            tests.add(test);
            test.start();
        }
        ready.await();

        long t0 = System.currentTimeMillis();
        start.countDown();
        done.await();
        long t1 = System.currentTimeMillis();
        long totalTime = t1 - t0 ;


        double avgTime = tests.stream().mapToLong(ConcurrentTest::getTime).average().orElse(0);
        System.out.println("Total time for " + n + " requests: " + totalTime + " ms");

        assertTrue("Total time is greater than " + n * avgTime, totalTime < n * avgTime * 0.7);

        Set<String> badResponses = tests.stream()
                .map(ConcurrentTest::getResponse)
                .filter(r -> !"ok".equals(r.status))
                .map(r -> r.status)
                .collect(Collectors.toSet());

        assertTrue("Hubo respuestas con error: " + badResponses, badResponses.isEmpty());
        if (badResponses.size() > 0) {
            System.out.println("Bad responses: " + badResponses);
            
        }

        double totalDeposited = tests.size() * 50;
        Warehouse responseWarehouse = getWarehouse();

        assert responseWarehouse.getTotalValue() == 7000 + totalDeposited;
        assert responseWarehouse.getSupplies().size() == 1 + tests.size();
        assert responseWarehouse.getSupplies().get(0).getName().equals("Test Supply");
        assert responseWarehouse.getSupplies().get(0).getQuantity() == 7;
        double pocketsBalance = responseWarehouse.getSupplies().stream().mapToDouble(s -> s.getUnitPrice() * s.getQuantity()).sum();
        assert pocketsBalance == 7000 + totalDeposited;

    }

    private class ConcurrentTest extends Thread {

        private Response response;
        private CountDownLatch ready;
        private CountDownLatch start;
        private CountDownLatch done;
        private long time;
        private int id;

        public ConcurrentTest(int id, CountDownLatch ready, CountDownLatch start, CountDownLatch done) {
            this.id = id;
            this.ready = ready;
            this.start = start;
            this.done = done;
        }

        public Response getResponse() {
            return response;
        }

        public long getTime() {
            return time;
        }

        public void run() {
            try {
                ready.countDown();
                start.await();
                time = System.currentTimeMillis();
                Socket socket = new Socket("localhost", port);
                BufferedReader reader = new BufferedReader(new InputStreamReader(socket.getInputStream()));
                BufferedWriter writer = new BufferedWriter(new OutputStreamWriter(socket.getOutputStream()));
                response = addSupply("Test Supply " + id, 5.0, 5, reader, writer);
                socket.close();
                socket = new Socket("localhost", port);
                reader = new BufferedReader(new InputStreamReader(socket.getInputStream()));
                writer = new BufferedWriter(new OutputStreamWriter(socket.getOutputStream()));
                response = increaseSupply("Test Supply " + id, 5, reader, writer);
                time = System.currentTimeMillis() - time;
                socket.close();
            } catch (Exception e) {
                e.printStackTrace();
            } finally {
                done.countDown();
            }
        }

    }

}
