package com.filter;

import java.io.IOException;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import com.service.AccountLogin.LoginUser;

// ログイン確認とロール確認だけを受け持つ共通の門番
// 通してよいロールはサブクラスが requiredRole() で決める
public abstract class RoleCheckFilter implements Filter {

    // サブクラスごとに「このURLに入れるロール」を返す
    protected abstract String requiredRole();

    @Override
    public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain) throws IOException, ServletException {
        // Filter の引数は Http 用ではないので、セッションやリダイレクトを使うために型を変換する
        HttpServletRequest request   = (HttpServletRequest) req;
        HttpServletResponse response = (HttpServletResponse) res;

        // セッションを取り出す(なければ作らない)
        HttpSession session = request.getSession(false);
        LoginUser loginUser = null;
        if (session != null) {
            loginUser = (LoginUser) session.getAttribute("loginUser");
        }

        // 未ログイン
        if (loginUser == null) {
            // Ajax からの通信にログイン画面の HTML を返すと JS 側で JSON を読めないので、401 を返す
            if (isAjax(request)) {
                response.sendError(HttpServletResponse.SC_UNAUTHORIZED);
                return;
            }
            response.sendRedirect(request.getContextPath() + "/Login");
            return;
        }

        // ログインはしているが、ロールが違う
        if (!requiredRole().equals(loginUser.getRole())) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }

        // 確認OK → 本来のサーブレットへ通す
        chain.doFilter(request, response);
    }

    // JS 側で付けた目印のヘッダーで Ajax かどうかを見分ける
    private boolean isAjax(HttpServletRequest request) {
        return "XMLHttpRequest".equals(request.getHeader("X-Requested-With"));
    }
}
