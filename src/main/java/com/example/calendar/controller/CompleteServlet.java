package com.example.calendar.controller;

import java.io.IOException;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/complete")
public class CompleteServlet extends HttpServlet {
    protected void doGet(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        // /WEB-INF 内のJSPにフォワードして画面を表示させる
        request.getRequestDispatcher("/WEB-INF/views/registerUserComplete.jsp")
               .forward(request, response);
    }
}

