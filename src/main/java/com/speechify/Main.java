package com.speechify;

public class Main {
    public static void main(String[] args) { 
    System.out.println("Application started..."); // Example: UserService को call करके demo run कर सकते हो 
    UserService userService = new UserService(new ClientRepository());
    System.out.println("Users count: " + userService.getAllUsers().join().size()); 
  
 }
}
