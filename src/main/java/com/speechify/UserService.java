package com.speechify;

import java.io.File;
import java.io.IOException;
import java.time.LocalDate;
import java.time.Period;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.fasterxml.jackson.databind.node.ArrayNode;

public class UserService {
    private static final String DB_FILE = "db.json";
    private final ObjectMapper objectMapper;
    private final ClientRepository clientRepository;

                    //Consturctor

    public UserService(ClientRepository clientRepository) {
        this.objectMapper = new ObjectMapper();
        this.objectMapper.registerModule(new JavaTimeModule());
        this.clientRepository = clientRepository;
    }
      
                     //Function 1//
     
    // ---------- Helper Methods ----------
    private ObjectNode loadDatabase() throws IOException {
        File dbFile = new File(DB_FILE);
        if (!dbFile.exists()) {
            throw new IOException("Database file not found");
        }
        return (ObjectNode) objectMapper.readTree(dbFile);
    }

    private void saveDatabase(ObjectNode root) throws IOException {
        objectMapper.writeValue(new File(DB_FILE), root);
    }

    private ArrayNode getUsersArray(ObjectNode root) {
        return (ArrayNode) root.get("users");
    }

            //Function 2//  

    // ---------- Business Methods ----------
    public CompletableFuture<Boolean> addUser(
            String firstname,
            String surname,
            String email,
            LocalDate dateOfBirth,
            String clientId) {

        return CompletableFuture.supplyAsync(() -> {
            try {
                if (firstname == null || surname == null || email == null) return false;

                ObjectNode root = loadDatabase();
                ArrayNode users = getUsersArray(root);

                // Check if user with email already exists
                for (int i = 0; i < users.size(); i++) {
                    if (users.get(i).get("email").asText().equals(email)) {
                        return false;
                    }
                }

                // Check age
                int age = Period.between(dateOfBirth, LocalDate.now()).getYears();
                if (age < 21) return false;

                // Get client
                Client client = clientRepository.getById(clientId).join();
                if (client == null) {
                    System.err.println("Client not found");
                    return false;
                }

                // Create user
                User user = new User();
                user.setId(UUID.randomUUID().toString());
                user.setClient(client);
                user.setDateOfBirth(dateOfBirth);
                user.setEmail(email);
                user.setFirstname(firstname);
                user.setSurname(surname);

                // Set credit limit based on client type
                switch (client.getName()) {
                    case "VeryImportantClient":
                        user.setHasCreditLimit(false);
                        break;
                    case "ImportantClient":
                        user.setHasCreditLimit(true);
                        user.setCreditLimit(20000);
                        break;
                    default:
                        user.setHasCreditLimit(true);
                        user.setCreditLimit(10000);
                        break;
                }

                // Add user to database
                users.add(objectMapper.valueToTree(user));
                saveDatabase(root);
                return true;

            } catch (IOException e) {
                e.printStackTrace();
                return false;
            }
        });
    }

                   //Function 3//

    public CompletableFuture<Boolean> updateUser(User user) {
        return CompletableFuture.supplyAsync(() -> {
            try {
                if (user == null) return false;

                ObjectNode root = loadDatabase();
                ArrayNode users = getUsersArray(root);

                for (int i = 0; i < users.size(); i++) {
                    if (users.get(i).get("id").asText().equals(user.getId())) {
                        users.set(i, objectMapper.valueToTree(user));
                        saveDatabase(root);
                        return true;
                    }
                }
                return false;

            } catch (IOException e) {
                e.printStackTrace();
                return false;
            }
        });
    }

                    //Function 4//

    public CompletableFuture<List<User>> getAllUsers() {
        return CompletableFuture.supplyAsync(() -> {
            try {
                System.out.println("Fetching from database...");
                ObjectNode root = loadDatabase();
                ArrayNode users = getUsersArray(root);

                List<User> userList = new ArrayList<>();
                for (int i = 0; i < users.size(); i++) {
                    userList.add(objectMapper.treeToValue(users.get(i), User.class));
                }
                return userList;

            } catch (IOException e) {
                e.printStackTrace();
                return new ArrayList<>();
            }
        });
    }

                 //Function 5//

    public CompletableFuture<User> getUserByEmail(String email) {
        return CompletableFuture.supplyAsync(() -> {
            try {
                System.out.println("Fecthing from databases...");
                ObjectNode root = loadDatabase();
                ArrayNode users = getUsersArray(root);

                for (int i = 0; i < users.size(); i++) {
                    ObjectNode userNode = (ObjectNode) users.get(i);
                    if (userNode.get("email").asText().equals(email)) {
                        return objectMapper.treeToValue(userNode, User.class);
                    }
                }
                return null;

            } catch (IOException e) {
                e.printStackTrace();
                return null;
            }
        });
    }


    
}
