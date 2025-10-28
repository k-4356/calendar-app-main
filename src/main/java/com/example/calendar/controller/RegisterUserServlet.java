package com.example.calendar.controller;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.util.regex.Pattern;

import com.example.calendar.model.User;
import com.example.calendar.service.RegisterUserService;

@WebServlet("/register")
public class RegisterUserServlet extends HttpServlet {

    // RegisterService.java をインスタンス化
    private final RegisterUserService registerService = new RegisterUserService();

    // パスワードの平文の長さを一時的に保存するセッションキー
    private static final String PLAIN_PASSWORD_LENGTH_KEY = "plainPasswordLength";

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.getRequestDispatcher("/WEB-INF/views/registerUser.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");
        List<String> errors = new ArrayList<>();

        // html の hidden などでフォーム送信時なのかデータ登録時なのか判定
        String action = request.getParameter("action");

        if ("confirm".equals(action)) {
            // 確認画面へ
            handleFormSubmission(request, response, errors);
        } else if ("register".equals(action)) {
            // データ保存へ
            handleFinalRegistration(request, response, errors);
        } else {
            // 不正なアクセス
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "不正なリクエストです。");
        }
    }

    // フォーム送信時：データ検証、重複チェック、ハッシュ化を行い、セッションにデータを保存 を行う
    private void handleFormSubmission(HttpServletRequest request, HttpServletResponse response, List<String> errors)
            throws ServletException, IOException {

        // データ受け取り
        String userId = request.getParameter("userId");
        String email = request.getParameter("email");
        String plainPassword = request.getParameter("plainPassword");
        String plainPasswordConfirm = request.getParameter("plainPasswordConfirm");

        User userData = new User(userId, plainPassword, email);

        // バリデーションチェック(パスワード)
        if (plainPassword == null || plainPassword.isEmpty()) {
            errors.add("パスワードは必須項目です。");
        } else {
            if (!plainPassword.equals(plainPasswordConfirm)) {
                errors.add("パスワードと確認用パスワードが一致しません。");
            }
            if (plainPassword.length() < 8 || plainPassword.length() > 16) {
                errors.add("パスワードは8文字以上16文字以下で入力してください。");
            }
            Pattern requiredCharsPattern = Pattern.compile("^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d).+$");
            if (!requiredCharsPattern.matcher(plainPassword).matches()) {
                errors.add("パスワードには英小文字、英大文字、数字をそれぞれ1文字以上含めてください。");
            }
        }

        // ユーザーIDとメールアドレスのバリデーションチェック
        List<String> serviceErrors = registerService.validateRegistrationData(userData);
        errors.addAll(serviceErrors); // 合算

        // バリデーションエラーがあった場合の処理
        if (!errors.isEmpty()) {
            // データ保持
            request.setAttribute("userId", userId);
            request.setAttribute("email", email);
            request.setAttribute("errors", errors);
            request.getRequestDispatcher("/WEB-INF/views/registerUser.jsp").forward(request, response);
            return;
        }

        // サービス呼び出し
        int serviceResult = registerService.validateAndPrepareUser(userData);

        // 結果判定と画面遷移
        if (serviceResult == 0) { // 成功
            HttpSession session = request.getSession();
            session.setAttribute("userData", userData);
            // マスク表示のため、パスワードの長さをセッションに格納
            session.setAttribute(PLAIN_PASSWORD_LENGTH_KEY, plainPassword.length());
            // 確認画面へフォワード
            request.getRequestDispatcher("/WEB-INF/views/registerUserCheck.jsp").forward(request, response);
        } else if (serviceResult == 1) {
            errors.add("このユーザーIDは既に使用されています。");
            // データ保持
            request.setAttribute("userId", userId);
            request.setAttribute("email", email);
            request.setAttribute("errors", errors);
            request.getRequestDispatcher("/WEB-INF/views/registerUser.jsp").forward(request, response);
            return;
        } else if (serviceResult == 2) {
            errors.add("このメールアドレスは既に使用されています。");
            // データ保持
            request.setAttribute("userId", userId);
            request.setAttribute("email", email);
            request.setAttribute("errors", errors);
            request.getRequestDispatcher("/WEB-INF/views/registerUser.jsp").forward(request, response);
            return;
        } else if (serviceResult == -1) {
            // システムエラー
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "システムエラーが発生しました。時間を置いて再度お試しください。");
            return;
        }

    }

    // DBへ保存時：セッションのデータを使用してデータの保存を行うメソッド
    private void handleFinalRegistration(HttpServletRequest request, HttpServletResponse response, List<String> errors)
            throws ServletException, IOException {

        // セッション取得
        HttpSession session = request.getSession();
        User userData = (User) session.getAttribute("userData");

        if (userData == null) {
            errors.add("セッション情報が見つかりません。お手数ですが、最初から入力し直してください。");
            request.setAttribute("errors", errors);
            request.getRequestDispatcher("/WEB-INF/views/registerUser.jsp").forward(request, response);
            return;
        }

        // 登録成功前にパスワード長情報もセッションから削除
        session.removeAttribute(PLAIN_PASSWORD_LENGTH_KEY);

        // バリデーションチェック
        String userId = userData.getUserId();
        String email = userData.getEmail();
        List<String> serviceErrors = registerService.validateRegistrationData(userData);
        errors.addAll(serviceErrors); // 合算

        // バリデーションエラーがあった場合の処理
        if (!errors.isEmpty()) {
            // データ保持
            request.setAttribute("userId", userId);
            request.setAttribute("email", email);
            request.setAttribute("errors", errors);
            request.getRequestDispatcher("/WEB-INF/views/registerUser.jsp").forward(request, response);
            return;
        }

        // サービス呼び出し
        boolean isSuccess = registerService.finalizeRegistration(userData);

        // 結果判定と画面遷移
        if (isSuccess) { // 成功
            // セッションの破棄
            if (session != null) session.invalidate();
            response.sendRedirect(request.getContextPath() + "/complete");
        } else if (!isSuccess) {
            // システムエラー
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "システムエラーが発生しました。時間を置いて再度お試しください。");
            return;
        }
    }
}
