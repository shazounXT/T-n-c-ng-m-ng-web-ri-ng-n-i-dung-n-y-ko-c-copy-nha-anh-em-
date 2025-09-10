package com.example.web;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.*;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

@WebServlet(name = "DownloadServlet", urlPatterns = {"/download"})
public class DownloadServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        // Nếu có DOWNLOAD_URL thì redirect sang link đó
        String externalUrl = getServletContext().getInitParameter("DOWNLOAD_URL");
        if (externalUrl != null && !externalUrl.isBlank()) {
            resp.sendRedirect(externalUrl);
            return;
        }

        // Nếu không có link ngoài thì lấy file trong WEB-INF/downloads
        String relativePath = "/WEB-INF/downloads/app.exe";
        try (InputStream in = getServletContext().getResourceAsStream(relativePath)) {
            if (in == null) {
                resp.sendError(HttpServletResponse.SC_NOT_FOUND, "Không tìm thấy file để tải.");
                return;
            }

            String filename = "app.exe";
            String encoded = URLEncoder.encode(filename, StandardCharsets.UTF_8).replace("+", "%20");

            resp.setContentType("application/octet-stream");
            resp.setHeader("Content-Disposition", "attachment; filename=\"" + filename + "\"; filename*=UTF-8''" + encoded);

            try (OutputStream out = resp.getOutputStream()) {
                byte[] buffer = new byte[8192];
                int len;
                while ((len = in.read(buffer)) != -1) {
                    out.write(buffer, 0, len);
                }
            }
        }
    }
}
