package com.Front.web;

import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.net.InetAddress;
import java.net.InetSocketAddress;

/** Starts the website: static files from /web on the classpath, everything under /api/ goes to ApiHandler. */
public class WebServer {
    private final HttpServer server;

    public WebServer(int port, ApiHandler api) throws IOException {
        // Loopback only: other machines on the network cannot reach the site.
        server = HttpServer.create(new InetSocketAddress(InetAddress.getLoopbackAddress(), port), 0);
        server.createContext("/api/", api);
        server.createContext("/", new StaticHandler("/web"));
        // null executor = one dispatcher thread, so requests run one at a time and the
        // plain HashMaps in AccountManager and the session store need no locking.
        server.setExecutor(null);
    }

    public void start() { server.start(); }
}
