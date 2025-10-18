import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.Buffer;
import java.util.Map;
import model.Supply;
import model.Warehouse;

import com.google.gson.Gson;

import dtos.Request;
import dtos.Response;
import services.WarehouseService;

public class Server {

    private WarehouseService warehouseService;
    private Gson gson;
    public static int port = 5001;
    public static int backlog = 100;

    public static void main(String[] args) throws Exception {
        Server server = new Server();
        server.init(50);
    }

    public void init(double totalValue) throws Exception {
        warehouseService = new WarehouseService();
        gson = new Gson();
     
          try (ServerSocket serverSocket = new ServerSocket(5001, 100)) {
            System.out.println ("Servidor iniciado en puerto 5001");
              while (true) {
                Socket cliente = serverSocket.accept();
                System.out.println("Cliente conectado!");
                new Thread(() -> {
                    try {
                        handleClient(cliente);
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }).start();
            }
        }
    }
 
    

    public void handleClient(Socket socket) {
        try {
            BufferedReader reader = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            BufferedWriter writer = new BufferedWriter(new OutputStreamWriter(socket.getOutputStream()));

            String linea;
            while ((linea = reader.readLine()) != null) {
                Request req = gson.fromJson(linea, Request.class);
                Response res = handleRequest(req);
                writer.write(gson.toJson(res));
                writer.newLine();
                writer.flush();
                System.out.println("Petición procesada: " + req.action);
            }

            socket.close();
        } catch (Exception e) {
            System.out.println("Error con cliente: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public Response handleRequest(Request request)throws Exception {
        Response response = new Response();
        try {
        switch (request.action) {
            case "ADD_SUPPLY":
                String SupplyName= request.data.get("name");
                double unitPrice = Double.parseDouble(request.data.get("unitPrice"));
                int quantity = Integer.parseInt(request.data.get ("quantity"));
                Supply newSupply = warehouseService.addSupply(SupplyName, unitPrice, quantity);
                Warehouse tempSupplyAdd = new Warehouse();
                tempSupplyAdd.setTotalValue(tempSupplyAdd, quantity);
                tempSupplyAdd.setSupplies(null);
                newSupply.setWarehouse(tempSupplyAdd);

                response.status = "ok";
                response.data = gson.toJsonTree(newSupply).getAsJsonObject();
                break;

                try {
                } catch (Exception e) {
                    response.status = "error";
                    response.data = gson.toJsonTree(Map.of("message", e.getMessage())).getAsJsonObject();
                    return response;
                }
                break;
            case "INCREASE_SUPPLY":
                try{
                    String increaseSupply= request.data.get("name");
                    int increaseQuantity = Integer.parseInt(request.data.get("quantity"));
                    Supply supplyAfterincrease = warehouseService.increaseSupply(newSupply);

                    Warehouse tempIncreaseSupply = new Warehouse();
                    tempIncreaseSupply .setSupplies(null);
                    tempIncreaseSupply.setTotalValue(tempSupplyAdd, quantity);
                  } catch (Exception e) {
                    response.status = "error";
                    response.data = gson.toJsonTree(Map.of("message", e.getMessage())).getAsJsonObject();
                    return response;
                }
                break;
            case "DECREASE_SUPPLY":
                try{
                    String increaseSupply= request.data.get("name");
                    int increaseQuantity = Integer.parseInt(request.data.get("quantity"));
                    Supply supplyAfterincrease = warehouseService.decreaseSupply(newSupply);

                    Warehouse tempIncreaseSupply = new Warehouse();
                    tempIncreaseSupply .setSupplies(null);
                    tempIncreaseSupply.setTotalValue(tempSupplyAdd, quantity);                } catch (Exception e) {
                    response.status = "error";
                    response.data = gson.toJsonTree(Map.of("message", e.getMessage())).getAsJsonObject();
                    return response;
                }
                break;
            case "GET_WAREHOUSE":
                try {
                    Warehouse warehouse = WarehouseService.getWarehouse();

                } catch (Exception e) {
                    response.status = "error";
                    response.data = gson.toJsonTree(Map.of("message", e.getMessage())).getAsJsonObject();
                    return response;
                }
                break;
            default:
                response.status = "error";
                response.data = gson.toJsonTree(Map.of("message", "Unknown action")).getAsJsonObject();
                break;

        }
        
        return response;
    }

	
}
}