package org.example.ems.Service;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;
import org.example.ems.Exception.FileUploadException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.io.ByteArrayOutputStream;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Duration;
import java.time.Instant;
import java.util.HexFormat;
import java.util.UUID;

@Service
public class CloudinaryService {
    private static final String FOLDER = "orgnexa/employees";
    private final String cloudName;
    private final String apiKey;
    private final String apiSecret;
    private final JsonMapper objectMapper;
    private final HttpClient httpClient = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(10)).build();

    public CloudinaryService(
            @Value("${cloudinary.cloud-name:}") String cloudName,
            @Value("${cloudinary.api-key:}") String apiKey,
            @Value("${cloudinary.api-secret:}") String apiSecret,
            JsonMapper objectMapper) {
        this.cloudName = cloudName;
        this.apiKey = apiKey;
        this.apiSecret = apiSecret;
        this.objectMapper = objectMapper;
    }

    public UploadedImage upload(Long employeeId, MultipartFile file) {
        ensureConfigured();
        if (file == null || file.isEmpty()) throw new FileUploadException("Choose an image file to upload.", true);
        if (file.getSize() > 5L * 1024 * 1024) throw new FileUploadException("Profile photos must be 5 MB or smaller.", true);
        String contentType = file.getContentType();
        if (contentType == null || !contentType.matches("image/(jpeg|png|webp)"))
            throw new FileUploadException("Only JPG, PNG, and WEBP images are accepted.", true);
        try {
            byte[] bytes = file.getBytes();
            if (!hasValidSignature(contentType, bytes)) throw new FileUploadException("The file content does not match a supported image format.", true);
            long timestamp = Instant.now().getEpochSecond();
            String publicId = "employee_" + employeeId + "_" + UUID.randomUUID();
            String signature = sha1("folder=" + FOLDER + "&public_id=" + publicId + "&timestamp=" + timestamp + apiSecret);
            String boundary = "----Orgnexa" + UUID.randomUUID().toString().replace("-", "");
            ByteArrayOutputStream body = new ByteArrayOutputStream();
            writeField(body, boundary, "folder", FOLDER);
            writeField(body, boundary, "public_id", publicId);
            writeField(body, boundary, "timestamp", Long.toString(timestamp));
            writeField(body, boundary, "api_key", apiKey);
            writeField(body, boundary, "signature", signature);
            body.write(("--" + boundary + "\r\nContent-Disposition: form-data; name=\"file\"; filename=\"profile\"\r\nContent-Type: " + contentType + "\r\n\r\n").getBytes(StandardCharsets.UTF_8));
            body.write(bytes);
            body.write(("\r\n--" + boundary + "--\r\n").getBytes(StandardCharsets.UTF_8));
            HttpRequest request = HttpRequest.newBuilder(uploadUri()).timeout(Duration.ofSeconds(30))
                    .header("Content-Type", "multipart/form-data; boundary=" + boundary)
                    .POST(HttpRequest.BodyPublishers.ofByteArray(body.toByteArray())).build();
            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            JsonNode json = objectMapper.readTree(response.body());
            if (response.statusCode() / 100 != 2 || json.path("secure_url").asText().isBlank())
                throw new FileUploadException("Cloudinary rejected the profile photo upload.");
            return new UploadedImage(json.path("secure_url").asText(), json.path("public_id").asText(publicId));
        } catch (FileUploadException ex) {
            throw ex;
        } catch (Exception ex) {
            throw new FileUploadException("Profile photo upload failed. Please try again.", ex);
        }
    }

    public void delete(String publicId) {
        if (publicId == null || publicId.isBlank()) return;
        ensureConfigured();
        try {
            long timestamp = Instant.now().getEpochSecond();
            String signature = sha1("public_id=" + publicId + "&timestamp=" + timestamp + apiSecret);
            String form = "public_id=" + enc(publicId) + "&timestamp=" + timestamp + "&api_key=" + enc(apiKey) + "&signature=" + signature;
            HttpRequest request = HttpRequest.newBuilder(URI.create("https://api.cloudinary.com/v1_1/" + enc(cloudName) + "/image/destroy"))
                    .timeout(Duration.ofSeconds(20)).header("Content-Type", "application/x-www-form-urlencoded")
                    .POST(HttpRequest.BodyPublishers.ofString(form)).build();
            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            JsonNode json = objectMapper.readTree(response.body());
            if (response.statusCode() / 100 != 2 || !("ok".equals(json.path("result").asText()) || "not found".equals(json.path("result").asText())))
                throw new FileUploadException("Cloudinary could not remove the old profile photo.");
        } catch (FileUploadException ex) {
            throw ex;
        } catch (Exception ex) {
            throw new FileUploadException("Profile photo removal failed. Please try again.", ex);
        }
    }

    private URI uploadUri() { return URI.create("https://api.cloudinary.com/v1_1/" + enc(cloudName) + "/image/upload"); }
    private void ensureConfigured() {
        if (cloudName.isBlank() || apiKey.isBlank() || apiSecret.isBlank())
            throw new FileUploadException("Profile photo storage is not configured on the server.");
    }
    private static boolean hasValidSignature(String mime, byte[] bytes) {
        if ("image/jpeg".equals(mime)) return bytes.length > 3 && (bytes[0] & 255) == 255 && (bytes[1] & 255) == 216 && (bytes[2] & 255) == 255;
        if ("image/png".equals(mime)) return bytes.length > 8 && (bytes[0] & 255) == 137 && bytes[1] == 80 && bytes[2] == 78 && bytes[3] == 71;
        return "image/webp".equals(mime) && bytes.length > 12 && new String(bytes, 0, 4, StandardCharsets.US_ASCII).equals("RIFF") && new String(bytes, 8, 4, StandardCharsets.US_ASCII).equals("WEBP");
    }
    private static void writeField(ByteArrayOutputStream body, String boundary, String key, String value) throws Exception {
        body.write(("--" + boundary + "\r\nContent-Disposition: form-data; name=\"" + key + "\"\r\n\r\n" + value + "\r\n").getBytes(StandardCharsets.UTF_8));
    }
    private static String enc(String value) { return URLEncoder.encode(value, StandardCharsets.UTF_8); }
    private static String sha1(String value) throws Exception { return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-1").digest(value.getBytes(StandardCharsets.UTF_8))); }

    public record UploadedImage(String url, String publicId) {}
}
