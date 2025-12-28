package com.speechify;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;

import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.fasterxml.jackson.databind.node.ArrayNode;

public class ClientRepository {
    private static final String DB_FILE = "db.json";
    private final ObjectMapper objectMapper;

    public ClientRepository() {
        this.objectMapper = new ObjectMapper();
        this.objectMapper.registerModule(new JavaTimeModule());
    }

    // ---------- Helper Methods ----------
    private ObjectNode loadDatabase() throws IOException {
        File dbFile = new File(DB_FILE);
        if (!dbFile.exists()) {
            throw new IOException("Database file not found");
        }
        return (ObjectNode) objectMapper.readTree(dbFile);
    }

    private ArrayNode getClientsArray(ObjectNode root) {
        return (ArrayNode) root.get("clients");
    }

    // ---------- Business Methods ----------
    public CompletableFuture<Client> getById(String id) {
        return CompletableFuture.supplyAsync(() -> {
            try {
                ObjectNode root = loadDatabase();
                ArrayNode clients = getClientsArray(root);

                for (int i = 0; i < clients.size(); i++) {
                    ObjectNode clientNode = (ObjectNode) clients.get(i);
                    if (clientNode.get("id").asText().equals(id)) {
                        return objectMapper.treeToValue(clientNode, Client.class);
                    }
                }
                return null;

            } catch (IOException e) {
                e.printStackTrace();
                return null;
            }
        });
    }

    public CompletableFuture<List<Client>> getAll() {
        return CompletableFuture.supplyAsync(() -> {
            try {
                ObjectNode root = loadDatabase();
                ArrayNode clients = getClientsArray(root);

                List<Client> clientList = new ArrayList<>();
                for (int i = 0; i < clients.size(); i++) {
                    clientList.add(objectMapper.treeToValue(clients.get(i), Client.class));
                }
                return clientList;

            } catch (IOException e) {
                e.printStackTrace();
                return new ArrayList<>();
            }
        });
    }
}
