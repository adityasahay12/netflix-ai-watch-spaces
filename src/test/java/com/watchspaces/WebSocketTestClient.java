
package com.watchspaces;

import org.junit.jupiter.api.Test;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.WebSocket;
import java.time.Duration;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;

class WebSocketTestClient {

    private static final String URL = "ws://localhost:8080/ws";

    private static class Client implements WebSocket.Listener {

        private final BlockingQueue<String> messages = new LinkedBlockingQueue<>();

        private final StringBuilder buffer = new StringBuilder();

        private WebSocket socket;

        void connect(String token) throws Exception {
            socket = HttpClient.newBuilder()
                    .connectTimeout(Duration.ofSeconds(10))
                    .build()
                    .newWebSocketBuilder()
                    .buildAsync(URI.create(URL), this)
                    .join();

            send("CONNECT\n"
                    + "accept-version:1.2\n"
                    + "host:localhost\n"
                    + "Authorization:Bearer " + token + "\n\n"
                    + "\u0000");

            String response = receive();

            if (!response.startsWith("CONNECTED")) {
                throw new IllegalStateException(
                        "STOMP connection failed: " + response);
            }

            System.out.println("Connected successfully.");
        }

        void send(String frame) {
            socket.sendText(frame, true).join();
        }

        String receive() throws Exception {
            String response = messages.poll(10, TimeUnit.SECONDS);

            if (response == null) {
                throw new IllegalStateException(
                        "Timed out waiting for WebSocket message");
            }

            return response;
        }

        @Override
        public void onOpen(WebSocket webSocket) {
            webSocket.request(1);
        }

        @Override
        public java.util.concurrent.CompletionStage<?> onText(
                WebSocket webSocket,
                CharSequence data,
                boolean last) {

            buffer.append(data);

            if (last) {
                messages.offer(buffer.toString());
                buffer.setLength(0);
            }

            webSocket.request(1);
            return null;
        }

        void close() {
            if (socket != null) {
                socket.sendClose(
                        WebSocket.NORMAL_CLOSURE, "Test complete").join();
            }
        }
    }

    @Test
    void hostShouldBroadcastPlaybackToViewer() throws Exception {

        String hostToken = System.getenv("HOST_TOKEN");
        String viewerToken = System.getenv("VIEWER_TOKEN");

        assertNotNull(hostToken, "HOST_TOKEN environment variable missing");
        assertNotNull(viewerToken, "VIEWER_TOKEN environment variable missing");

        Client host = new Client();
        Client viewer = new Client();

        try {
            host.connect(hostToken);
            viewer.connect(viewerToken);

            viewer.send(
                    "SUBSCRIBE\n"
                            + "id:viewer-sub\n"
                            + "destination:/topic/watch-spaces/1/playback\n\n"
                            + "\u0000");

            Thread.sleep(500);

            host.send(
                    "SEND\n"
                            + "destination:/app/watch-spaces/1/playback\n"
                            + "content-type:application/json\n\n"
                            + "{\"positionSeconds\":200,\"playing\":true}\u0000");

            String received = viewer.receive();

            System.out.println("Viewer received:");
            System.out.println(received);

            assertTrue(received.startsWith("MESSAGE"));
            assertTrue(received.contains("\"positionSeconds\":200"));
            assertTrue(received.contains("\"playing\":true"));

            System.out.println("HOST TO VIEWER PLAYBACK TEST PASSED!");

        } finally {
            host.close();
            viewer.close();
        }
    }
}
