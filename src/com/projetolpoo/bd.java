package com.projetolpoo;

import com.projetolpoo.database.UserRepository;
import java.sql.ResultSet;

public class bd {
    public static void main(String[] args) throws Exception {
        if (args.length != 1) {
            System.err.println("Informe o e-mail de uma conta fictícia do banco local.");
            return;
        }
        try (ResultSet rs = new UserRepository().selecionarSaldo(args[0])) {
            if (rs.next()) System.out.println(rs.getInt("saldo"));
        }
    }
}
