package com.puco98.playerEventListener;

import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.client.methods.HttpDelete;
import org.apache.http.client.methods.HttpEntityEnclosingRequestBase;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.entity.StringEntity;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.util.EntityUtils;

import java.io.IOException;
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
        String world_ID = event.getEntity().getLevel().dimension().location().toString();
        
        // Send HTTP POST request when player joins
        sendPostRequest(playerName, playerUUID, world_ID);
    }
    
    @SubscribeEvent
    public void onPlayerLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        String playerName = event.getEntity().getName().getString();
        String playerUUID = event.getEntity().getUUID().toString();
        String world_ID = event.getEntity().getLevel().dimension().location().toString();
        
        // Send HTTP DELETE request when player quits
        sendDeleteRequest(playerUUID, world_ID);
    }
    
    private void sendPostRequest(String playerName, String playerUUID, String world_ID) {
        try (CloseableHttpClient httpClient = HttpClients.createDefault()) {
            HttpPost httpPost = new HttpPost(ENDPOINT_URL);
            
            // Create JSON body with player data
            String timestamp = Instant.now().toString();
            String jsonBody = String.format("{\"world_ID\":\"%s\",\"IDs_connected\":{\"%s\":\"%s\"},\"timestamp\":\"%s\"}", 
                                          world_ID, playerUUID, playerName, timestamp);
            httpPost.setEntity(new StringEntity(jsonBody));
            httpPost.setHeader("Content-Type", "application/json");
            
            // Execute request
            CloseableHttpResponse response = httpClient.execute(httpPost);
            int statusCode = response.getStatusLine().getStatusCode();
            
            System.out.println("Player " + playerName + " joined - HTTP POST status: " + statusCode);
            
            EntityUtils.consume(response.getEntity());
            response.close();
            
        } catch (IOException e) {
            System.err.println("Failed to send POST request for player " + playerName);
            e.printStackTrace();
        }
    }
    
    private void sendDeleteRequest(String playerUUID, String world_ID) {
        try (CloseableHttpClient httpClient = HttpClients.createDefault()) {
            // Create custom DELETE request with body
            HttpEntityEnclosingRequestBase httpDelete = new HttpEntityEnclosingRequestBase() {
                @Override
                public String getMethod() {
                    return "DELETE";
                }
            };
            httpDelete.setURI(java.net.URI.create(ENDPOINT_URL));
            
            // Create JSON body with player data
            String timestamp = Instant.now().toString();
            String jsonBody = String.format("{\"world_ID\":\"%s\",\"user_ID\":\"%s\",\"timestamp\":\"%s\"}", 
                                          world_ID, playerUUID, timestamp);
            httpDelete.setEntity(new StringEntity(jsonBody));
            httpDelete.setHeader("Content-Type", "application/json");
            
            // Execute request
            CloseableHttpResponse response = httpClient.execute(httpDelete);
            int statusCode = response.getStatusLine().getStatusCode();
            
            System.out.println("Player " + playerUUID + " quit - HTTP DELETE status: " + statusCode);
            
            EntityUtils.consume(response.getEntity());
            response.close();
            
        } catch (IOException e) {
            System.err.println("Failed to send DELETE request for player " + playerUUID);
            e.printStackTrace();
        }
    }
}
