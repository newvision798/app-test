package com.dolbyhub.monitor.appender;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.List;
import java.util.Map;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;

/**
 * HttpTransport
 *
 * @author dashan
 */

public class HttpTransport {
    private final OkHttpClient client = new OkHttpClient();
    private final String remoteUrl;
    private static final MediaType JSON = MediaType.get((String)"application/json; charset=utf-8");

    public HttpTransport(String remoteUrl) {
        this.remoteUrl = remoteUrl;
    }

    public void sendBatch(List<Map<String, Object>> logs) throws Exception {
        String json = new ObjectMapper().writeValueAsString(logs);
        RequestBody body = RequestBody.create((String)json, (MediaType)JSON);
        Request request = new Request.Builder().url(this.remoteUrl).post(body).build();
        this.client.newCall(request).execute();
    }
}
