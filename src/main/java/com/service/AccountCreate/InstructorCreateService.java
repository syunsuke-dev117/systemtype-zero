package com.service.AccountCreate;

import java.sql.Connection;
import java.sql.SQLException;

import com.service.ConnectionManager;

public class InstructorCreateService {

    // 入力値の名前のチェック/パスワードハッシュ化をおこない、そのあと情報を登録する
    public int registerAccount(String name, String accountPw) throws IllegalArgumentException , SQLException{
        // アカウントID
        int accountId;

        CommonAccountCreateService cl = new CommonAccountCreateService();
        // 登録する名前に不備がないか確認
        String checkedName   = cl.validateName(name);
        // ハッシュ化
        String accountPwHash = cl.passwordHash(accountPw);

        try(Connection cn = ConnectionManager.getConnection()){
            // DAOにハッシュを渡す
            accountId = new InstructorCreateDAO(cn).saveUserInfomation(checkedName, accountPwHash);
        }
        
        return accountId;
    }
   
}
