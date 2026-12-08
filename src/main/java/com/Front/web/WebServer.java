package com.Front.web;

import java.io.IOException;
import java.net.InetAddress;
import java.net.InetSocketAddress;

import com.sun.net.httpserver.HttpServer;

/** Starts the website: static files from /web on the classpath, everything under /api/ goes to ApiHandler. */
public class WebServer {
    private final HttpServer server;

    public WebServer(int port, ApiHandler api) throws IOException {
        server = HttpServer.create(new InetSocketAddress(InetAddress.getLoopbackAddress(), port), 0);
        server.createContext("/api/", api);
        server.createContext("/", new StaticHandler("/web"));
        server.setExecutor(null);
    }

    public void start() { server.start(); }

    public int port() { return server.getAddress().getPort(); }

    public void stop() { server.stop(0); }
}