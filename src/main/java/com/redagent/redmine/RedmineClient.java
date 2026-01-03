package com.redagent.redmine;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.redagent.config.Settings;
import com.redagent.model.*;
import okhttp3.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

public class RedmineClient {
    private static final Logger logger = LoggerFactory.getLogger(RedmineClient.class);
    private final OkHttpClient client;
    private final Settings settings;
    private final Gson gson;
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss'Z'");

    public RedmineClient() {
        this.settings = Settings.getInstance();
        this.client = new OkHttpClient.Builder()
                .connectTimeout(30, TimeUnit.SECONDS)
                .readTimeout(30, TimeUnit.SECONDS)
                .build();
        this.gson = new Gson();
    }

    private Request.Builder createRequestBuilder(String endpoint) {
        String url = settings.getRedmineServerUrl();
        if (!url.endsWith("/")) {
            url += "/";
        }
        url += endpoint;
        
        return new Request.Builder()
                .url(url)
                .addHeader("X-Redmine-API-Key", settings.getApiKey())
                .addHeader("Content-Type", "application/json");
    }

    public List<Ticket> getAssignedTickets(int userId) throws IOException {
        if (!settings.isConfigured()) {
            throw new IllegalStateException("Redmine nicht konfiguriert");
        }

        String endpoint = "issues.json?assigned_to_id=" + userId + "&status_id=open&limit=100";
        Request request = createRequestBuilder(endpoint).get().build();

        try (Response response = client.newCall(request).execute()) {
            if (!response.isSuccessful()) {
                throw new IOException("Unexpected code " + response);
            }

            String json = response.body().string();
            JsonObject jsonObject = gson.fromJson(json, JsonObject.class);
            JsonArray issues = jsonObject.getAsJsonArray("issues");

            List<Ticket> tickets = new ArrayList<>();
            for (JsonElement element : issues) {
                JsonObject issue = element.getAsJsonObject();
                tickets.add(parseTicket(issue));
            }

            // Sortiere nach verbleibender Zeit (aufsteigend)
            tickets.sort((t1, t2) -> {
                int time1 = t1.getEstimatedHours() != null ? t1.getEstimatedHours() : Integer.MAX_VALUE;
                int time2 = t2.getEstimatedHours() != null ? t2.getEstimatedHours() : Integer.MAX_VALUE;
                return Integer.compare(time1, time2);
            });

            return tickets;
        }
    }

    public Ticket getTicket(int ticketId) throws IOException {
        String endpoint = "issues/" + ticketId + ".json";
        Request request = createRequestBuilder(endpoint).get().build();

        try (Response response = client.newCall(request).execute()) {
            if (!response.isSuccessful()) {
                throw new IOException("Unexpected code " + response);
            }

            String json = response.body().string();
            JsonObject jsonObject = gson.fromJson(json, JsonObject.class);
            JsonObject issue = jsonObject.getAsJsonObject("issue");
            return parseTicket(issue);
        }
    }

    public List<Comment> getComments(int ticketId) throws IOException {
        String endpoint = "issues/" + ticketId + ".json?include=journals";
        Request request = createRequestBuilder(endpoint).get().build();

        try (Response response = client.newCall(request).execute()) {
            if (!response.isSuccessful()) {
                throw new IOException("Unexpected code " + response);
            }

            String json = response.body().string();
            JsonObject jsonObject = gson.fromJson(json, JsonObject.class);
            JsonObject issue = jsonObject.getAsJsonObject("issue");
            JsonArray journals = issue.getAsJsonArray("journals");

            List<Comment> comments = new ArrayList<>();
            if (journals != null) {
                for (JsonElement element : journals) {
                    JsonObject journal = element.getAsJsonObject();
                    String notes = journal.has("notes") && !journal.get("notes").isJsonNull() 
                        ? journal.get("notes").getAsString() 
                        : null;
                    
                    if (notes != null && !notes.isEmpty()) {
                        Comment comment = new Comment();
                        comment.setId(journal.get("id").getAsInt());
                        comment.setNotes(notes);
                        
                        JsonObject user = journal.getAsJsonObject("user");
                        comment.setAuthor(user.get("name").getAsString());
                        
                        String createdOn = journal.get("created_on").getAsString();
                        comment.setCreatedOn(LocalDateTime.parse(createdOn, DATE_FORMATTER));
                        
                        comments.add(comment);
                    }
                }
            }

            return comments;
        }
    }

    public List<Attachment> getAttachments(int ticketId) throws IOException {
        String endpoint = "issues/" + ticketId + ".json?include=journals,attachments";
        Request request = createRequestBuilder(endpoint).get().build();

        try (Response response = client.newCall(request).execute()) {
            if (!response.isSuccessful()) {
                throw new IOException("Unexpected code " + response);
            }

            String json = response.body().string();
            JsonObject jsonObject = gson.fromJson(json, JsonObject.class);
            JsonObject issue = jsonObject.getAsJsonObject("issue");
            JsonArray attachments = issue.getAsJsonArray("attachments");
            JsonArray journals = issue.getAsJsonArray("journals");

            List<Attachment> attachmentList = new ArrayList<>();
            
            if (attachments != null) {
                // Erstelle eine Map von Journal-ID zu Attachment-IDs
                java.util.Map<Integer, Integer> journalToAttachmentMap = new java.util.HashMap<>();
                
                if (journals != null) {
                    for (JsonElement journalElement : journals) {
                        JsonObject journal = journalElement.getAsJsonObject();
                        int journalId = journal.get("id").getAsInt();
                        
                        // Prüfe ob dieses Journal Attachments hat
                        if (journal.has("details")) {
                            JsonArray details = journal.getAsJsonArray("details");
                            for (JsonElement detailElement : details) {
                                JsonObject detail = detailElement.getAsJsonObject();
                                if ("attachment".equals(detail.get("property").getAsString()) && 
                                    "add".equals(detail.get("name").getAsString())) {
                                    int attachmentId = detail.get("new_value").getAsInt();
                                    journalToAttachmentMap.put(attachmentId, journalId);
                                }
                            }
                        }
                    }
                }
                
                // Parse Attachments
                for (JsonElement element : attachments) {
                    JsonObject att = element.getAsJsonObject();
                    Attachment attachment = new Attachment();
                    attachment.setId(att.get("id").getAsInt());
                    attachment.setFilename(att.get("filename").getAsString());
                    attachment.setFilesize(att.has("filesize") ? att.get("filesize").getAsLong() : 0);
                    
                    // Stelle sicher, dass die URL vollständig ist
                    String contentUrl = att.get("content_url").getAsString();
                    if (!contentUrl.startsWith("http")) {
                        String baseUrl = settings.getRedmineServerUrl();
                        if (!baseUrl.endsWith("/")) {
                            baseUrl += "/";
                        }
                        contentUrl = baseUrl + contentUrl;
                    }
                    attachment.setContentUrl(contentUrl);
                    
                    if (att.has("author")) {
                        JsonObject author = att.getAsJsonObject("author");
                        attachment.setAuthor(author.get("name").getAsString());
                    }
                    
                    if (att.has("created_on")) {
                        String createdOn = att.get("created_on").getAsString();
                        attachment.setCreatedOn(LocalDateTime.parse(createdOn, DATE_FORMATTER));
                    }
                    
                    // Setze Kommentar-ID falls vorhanden
                    if (journalToAttachmentMap.containsKey(attachment.getId())) {
                        attachment.setCommentId(journalToAttachmentMap.get(attachment.getId()));
                    }
                    
                    attachmentList.add(attachment);
                }
            }

            return attachmentList;
        }
    }

    public void addComment(int ticketId, String comment, Integer parentCommentId) throws IOException {
        String endpoint = "issues/" + ticketId + ".json";
        
        JsonObject issue = new JsonObject();
        JsonObject notes = new JsonObject();
        notes.addProperty("notes", comment);
        issue.add("issue", notes);

        RequestBody body = RequestBody.create(
            issue.toString(),
            MediaType.get("application/json; charset=utf-8")
        );

        Request request = createRequestBuilder(endpoint).put(body).build();

        try (Response response = client.newCall(request).execute()) {
            if (!response.isSuccessful()) {
                throw new IOException("Unexpected code " + response);
            }
        }
    }

    public int getCurrentUserId() throws IOException {
        String endpoint = "users/current.json";
        Request request = createRequestBuilder(endpoint).get().build();

        try (Response response = client.newCall(request).execute()) {
            if (!response.isSuccessful()) {
                throw new IOException("Unexpected code " + response);
            }

            String json = response.body().string();
            JsonObject jsonObject = gson.fromJson(json, JsonObject.class);
            JsonObject user = jsonObject.getAsJsonObject("user");
            return user.get("id").getAsInt();
        }
    }

    private Ticket parseTicket(JsonObject issue) {
        Ticket ticket = new Ticket();
        ticket.setId(issue.get("id").getAsInt());
        ticket.setSubject(issue.has("subject") ? issue.get("subject").getAsString() : "");
        ticket.setDescription(issue.has("description") ? issue.get("description").getAsString() : "");
        
        if (issue.has("status")) {
            JsonObject status = issue.getAsJsonObject("status");
            ticket.setStatus(status.get("name").getAsString());
        }
        
        if (issue.has("estimated_hours") && !issue.get("estimated_hours").isJsonNull()) {
            ticket.setEstimatedHours(issue.get("estimated_hours").getAsInt());
        }
        
        if (issue.has("spent_hours") && !issue.get("spent_hours").isJsonNull()) {
            ticket.setSpentHours(issue.get("spent_hours").getAsDouble());
        }

        // Parse attachments
        if (issue.has("attachments")) {
            JsonArray attachments = issue.getAsJsonArray("attachments");
            List<Attachment> attachmentList = new ArrayList<>();
            for (JsonElement element : attachments) {
                JsonObject att = element.getAsJsonObject();
                Attachment attachment = new Attachment();
                attachment.setId(att.get("id").getAsInt());
                attachment.setFilename(att.get("filename").getAsString());
                attachment.setFilesize(att.has("filesize") ? att.get("filesize").getAsLong() : 0);
                attachment.setContentUrl(att.get("content_url").getAsString());
                
                if (att.has("author")) {
                    JsonObject author = att.getAsJsonObject("author");
                    attachment.setAuthor(author.get("name").getAsString());
                }
                
                if (att.has("created_on")) {
                    String createdOn = att.get("created_on").getAsString();
                    attachment.setCreatedOn(LocalDateTime.parse(createdOn, DATE_FORMATTER));
                }
                
                attachmentList.add(attachment);
            }
            ticket.setAttachments(attachmentList);
        }

        return ticket;
    }

    public String getTicketUrl(int ticketId) {
        String url = settings.getRedmineServerUrl();
        if (!url.endsWith("/")) {
            url += "/";
        }
        return url + "issues/" + ticketId;
    }

    public void updateTicket(int ticketId, Integer assignedToId, Integer statusId, Integer estimatedHours) throws IOException {
        String endpoint = "issues/" + ticketId + ".json";
        
        JsonObject issue = new JsonObject();
        JsonObject issueData = new JsonObject();
        
        if (assignedToId != null) {
            issueData.addProperty("assigned_to_id", assignedToId);
        }
        if (statusId != null) {
            issueData.addProperty("status_id", statusId);
        }
        if (estimatedHours != null) {
            issueData.addProperty("estimated_hours", estimatedHours);
        }
        
        issue.add("issue", issueData);

        RequestBody body = RequestBody.create(
            issue.toString(),
            MediaType.get("application/json; charset=utf-8")
        );

        Request request = createRequestBuilder(endpoint).put(body).build();

        try (Response response = client.newCall(request).execute()) {
            if (!response.isSuccessful()) {
                throw new IOException("Unexpected code " + response);
            }
        }
    }

    public List<String> getUsers() throws IOException {
        String endpoint = "users.json";
        Request request = createRequestBuilder(endpoint).get().build();

        try (Response response = client.newCall(request).execute()) {
            if (!response.isSuccessful()) {
                throw new IOException("Unexpected code " + response);
            }

            String json = response.body().string();
            JsonObject jsonObject = gson.fromJson(json, JsonObject.class);
            JsonArray users = jsonObject.getAsJsonArray("users");

            List<String> userList = new ArrayList<>();
            if (users != null) {
                for (JsonElement element : users) {
                    JsonObject user = element.getAsJsonObject();
                    userList.add(user.get("firstname").getAsString() + " " + user.get("lastname").getAsString());
                }
            }
            return userList;
        }
    }

    public List<String> getStatuses() throws IOException {
        String endpoint = "issue_statuses.json";
        Request request = createRequestBuilder(endpoint).get().build();

        try (Response response = client.newCall(request).execute()) {
            if (!response.isSuccessful()) {
                throw new IOException("Unexpected code " + response);
            }

            String json = response.body().string();
            JsonObject jsonObject = gson.fromJson(json, JsonObject.class);
            JsonArray statuses = jsonObject.getAsJsonArray("issue_statuses");

            List<String> statusList = new ArrayList<>();
            if (statuses != null) {
                for (JsonElement element : statuses) {
                    JsonObject status = element.getAsJsonObject();
                    statusList.add(status.get("name").getAsString());
                }
            }
            return statusList;
        }
    }
}

