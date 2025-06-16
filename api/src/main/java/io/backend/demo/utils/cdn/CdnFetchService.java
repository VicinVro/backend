package io.backend.demo.utils.cdn;


import org.springframework.core.io.ByteArrayResource;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;

@Service
public class CdnFetchService {

    public MediaObject fetchMedia(String cdnUrl) throws Exception {
        URL url = new URL(cdnUrl);
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setRequestProperty("User-Agent", "SpringBootCDNProxy");

        int responseCode = conn.getResponseCode();
        if (responseCode != HttpURLConnection.HTTP_OK) {
            throw new RuntimeException("Failed to fetch file. HTTP code: " + responseCode);
        }

        String contentType = conn.getContentType();
        String mediaType;

        if (contentType == null) {
            throw new RuntimeException("Content-Type is missing from response.");
        }

        if (contentType.startsWith("image/")) {
            mediaType = "image";
        } else if (contentType.startsWith("video/")) {
            mediaType = "video";
        } else {
            throw new RuntimeException("Unsupported media type: " + contentType);
        }

        try (InputStream in = conn.getInputStream(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            byte[] buffer = new byte[4096];
            int n;
            while ((n = in.read(buffer)) != -1) {
                out.write(buffer, 0, n);
            }

            ByteArrayResource resource = new ByteArrayResource(out.toByteArray());
            return new MediaObject(resource, mediaType, contentType);
        }
    }
}
