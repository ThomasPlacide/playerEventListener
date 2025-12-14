package com.puco98.playerEventListener;

import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;

import java.io.IOException;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.time.Instant;

@Mod("playereventlistener")
public class Main {
    
    private static final String ENDPOINT_URL = "http://mcco-service.default.svc.cluster.local:5000/mc_co";
    
    public Main() {
        // Register this class to the event bus to listen for events
        NeoForge.EVENT_BUS.register(this);
    }
    
    @SubscribeEvent
    public void onPlayerLogin(PlayerEvent.PlayerLoggedInEvent event) {
        String playerName = event.getEntity().getName().getString();
        String playerUUID = event.getEntity().getUUID().toString();
        String world_ID = event.getEntity().level().dimension().location().toString();
        
        // Send HTTP POST request when player joins
        sendPostRequest(playerName, playerUUID, world_ID);
    }
    
    @SubscribeEvent
    public void onPlayerLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        String playerName = event.getEntity().getName().getString();
        String playerUUID = event.getEntity().getUUID().toString();
        String world_ID = event.getEntity().level().dimension().location().toString();
        
        // Send HTTP DELETE request when player quits
        sendDeleteRequest(playerUUID, world_ID);
    }
    
    private void sendPostRequest(String playerName, String playerUUID, String world_ID) {
        try {
            URL url = new URL(ENDPOINT_URL);
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("POST");
            conn.setRequestProperty("Content-Type", "application/json");
            conn.setDoOutput(true);
            
            // Create JSON body with player data
            String timestamp = Instant.now().toString();
            String jsonBody = String.format("{\"world_ID\":\"%s\",\"IDs_connected\":{\"%s\":\"%s\"},\"timestamp\":\"%s\"}", 
                                          world_ID, playerUUID, playerName, timestamp);
            
            // Send request
            try (OutputStream os = conn.getOutputStream()) {
                byte[] input = jsonBody.getBytes(StandardCharsets.UTF_8);
                os.write(input, 0, input.length);
            }
            
            int statusCode = conn.getResponseCode();
            System.out.println("Player " + playerName + " joined - HTTP POST status: " + statusCode);
            
            conn.disconnect();
            
        } catch (IOException e) {
            System.err.println("Failed to send POST request for player " + playerName);
            e.printStackTrace();
        }
    }
    
    private void sendDeleteRequest(String playerUUID, String world_ID) {
        try {
            URL url = new URL(ENDPOINT_URL);
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("DELETE");
            conn.setRequestProperty("Content-Type", "application/json");
            conn.setDoOutput(true);
            
            // Create JSON body with player data
            String timestamp = Instant.now().toString();
            String jsonBody = String.format("{\"world_ID\":\"%s\",\"user_ID\":\"%s\",\"timestamp\":\"%s\"}", 
                                          world_ID, playerUUID, timestamp);
            
            // Send request
            try (OutputStream os = conn.getOutputStream()) {
                byte[] input = jsonBody.getBytes(StandardCharsets.UTF_8);
                os.write(input, 0, input.length);
            }
            
            int statusCode = conn.getResponseCode();
            System.out.println("Player " + playerUUID + " quit - HTTP DELETE status: " + statusCode);
            
            conn.disconnect();
            
        } catch (IOException e) {
            System.err.println("Failed to send DELETE request for player " + playerUUID);
            e.printStackTrace();
        }
    }
}
