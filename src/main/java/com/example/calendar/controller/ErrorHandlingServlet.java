package com.example.calendar.controller;

import java.io.IOException;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/errorHandler")
public class ErrorHandlingServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        processError(request, response);
    }

    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        processError(request, response);
    }

    private void processError(HttpServletRequest request, HttpServletResponse response)
            throws IOException, ServletException {
        HttpSession session = request.getSession(false);

        if (session == null || session.getAttribute("userId") == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        String errorTitle = (String) request.getAttribute("errorTitle");
        if (errorTitle != null) {
            String errorMessage = (String) request.getAttribute("errorMessage");
            request.setAttribute("errorTitle", errorTitle);
            request.setAttribute("errorMessage", errorMessage);
            // エラーページにフォワード
            request.getRequestDispatcher("/WEB-INF/views/error.jsp").forward(request, response);
            return;
        }

        // エラー情報を取得
        Integer statusCode = (Integer) request.getAttribute("jakarta.servlet.error.status_code");
        String errorMessage = (String) request.getAttribute("jakarta.servlet.error.message");
        Throwable throwable = (Throwable) request.getAttribute("jakarta.servlet.error.exception");
        String requestUri = (String) request.getAttribute("jakarta.servlet.error.request_uri");

        // デフォルトのエラーメッセージ
        if (errorMessage == null) {
            errorMessage = "不明なエラーが発生しました。";
        }

        // リクエスト属性にエラー情報を設定
        request.setAttribute("statusCode", statusCode);
        request.setAttribute("errorMessage", errorMessage);
        request.setAttribute("exception", throwable);
        request.setAttribute("requestUri", requestUri);

        // エラーページにフォワード
        request.getRequestDispatcher("/WEB-INF/views/error.jsp").forward(request, response);
    }
}
