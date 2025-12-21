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
    
    private static final String ENDPOINT_URL = "http://mcco.gbe.ovh:30183/mcco";
    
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
            conn.setConnectTimeout(10000);
            conn.setReadTimeout(10000);
            
            // Create JSON body with player data
            String timestamp = Instant.now().toString();
            String jsonBody = String.format("{\"world_ID\":\"%s\",\"IDs_connected\":{\"%s\":\"%s\"},\"timestamp\":\"%s\"}", 
                                          world_ID, playerUUID, playerName, timestamp);
            
            // Send request
            try (OutputStream os = conn.getOutputStream()) {
                byte[] input = jsonBody.getBytes(StandardCharsets.UTF_8);
                os.write(input, 0, input.length);
                os.flush();
            }
            
            int statusCode = conn.getResponseCode();
            String responseMessage = conn.getResponseMessage();
            
            // Read response body
            try {
                java.io.InputStream is = (statusCode >= 400) ? conn.getErrorStream() : conn.getInputStream();
                if (is != null) {
                    java.io.BufferedReader br = new java.io.BufferedReader(new java.io.InputStreamReader(is, StandardCharsets.UTF_8));
                    StringBuilder response = new StringBuilder();
                    String line;
                    while ((line = br.readLine()) != null) {
                        response.append(line);
                    }
                    br.close();
                }
            } catch (Exception e) {
            }
            
            System.out.println("[STDOUT]: Player " + playerName + " joined - HTTP POST status: " + statusCode);
            
            conn.disconnect();
            
        } catch (Exception e) {
            System.err.println("[MOD-ERROR] Failed to send POST request for player " + playerName);
            System.err.println("[MOD-ERROR] Exception type: " + e.getClass().getName());
            System.err.println("[MOD-ERROR] Exception message: " + e.getMessage());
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
            conn.setConnectTimeout(10000);
            conn.setReadTimeout(10000);
            
            // Create JSON body with player data
            String timestamp = Instant.now().toString();
            String jsonBody = String.format("{\"world_ID\":\"%s\",\"user_ID\":\"%s\",\"timestamp\":\"%s\"}", 
                                          world_ID, playerUUID, timestamp);
            
            // Send request
            try (OutputStream os = conn.getOutputStream()) {
                byte[] input = jsonBody.getBytes(StandardCharsets.UTF_8);
                os.write(input, 0, input.length);
                os.flush();
            }
            
            int statusCode = conn.getResponseCode();
            String responseMessage = conn.getResponseMessage();
            
            // Read response body
            try {
                java.io.InputStream is = (statusCode >= 400) ? conn.getErrorStream() : conn.getInputStream();
                if (is != null) {
                    java.io.BufferedReader br = new java.io.BufferedReader(new java.io.InputStreamReader(is, StandardCharsets.UTF_8));
                    StringBuilder response = new StringBuilder();
                    String line;
                    while ((line = br.readLine()) != null) {
                        response.append(line);
                    }
                    br.close();
                }
            } catch (Exception e) {
            }
            
            System.out.println("[STDOUT]: Player " + playerUUID + " quit - HTTP DELETE status: " + statusCode);
            
            conn.disconnect();
            
        } catch (Exception e) {
            System.err.println("[MOD-ERROR] Failed to send DELETE request for player " + playerUUID);
            System.err.println("[MOD-ERROR] Exception type: " + e.getClass().getName());
            System.err.println("[MOD-ERROR] Exception message: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
