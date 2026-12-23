package com.projetolpoo.business;

import com.projetolpoo.database.UserRepository;
import com.projetolpoo.exception.BusinessException;
import com.projetolpoo.service.EmailService;
import java.security.SecureRandom;
import java.time.Instant;

public class EmailController {
    private static final EmailController INSTANCE = new EmailController();
    private static final SecureRandom RANDOM = new SecureRandom();
    private final EmailService emailService = new EmailService();
    private String code;
    private String email;
    private Instant expires;
    private boolean recovery;
    private int attempts;
    private String confirmedRecovery;
    private Instant confirmedUntil;

    private EmailController() {}
    public static EmailController getInstance() { return INSTANCE; }

    public synchronized void enviaEmailRecuperacao(String email) { send(email, true); }
    public synchronized void enviaEmailRegistro(String email) { send(email, false); }

    private void send(String target, boolean forRecovery) {
        clearChallenge();
        confirmedRecovery = null;
        confirmedUntil = null;
        if (target == null || target.isBlank()) throw new BusinessException("Informe o e-mail.");
        boolean exists = new UserRepository().confirm(target);
        if (forRecovery != exists) throw new BusinessException(forRecovery ? "Email não cadastrado." : "O email já está sendo usado.");
        String generated = String.format(java.util.Locale.ROOT, "%06d", RANDOM.nextInt(1_000_000));
        emailService.enviarEmail(target, forRecovery ? "Recuperação de Senha" : "Confirmação de Email",
            "Seu código de autenticação é: " + generated + "\nVálido por 5 minutos.");
        code = generated;
        email = target;
        recovery = forRecovery;
        expires = Instant.now().plusSeconds(300);
        attempts = 5;
    }

    public synchronized boolean confirmaCodigo(String provided, String target, boolean forRecovery) {
        if (code == null || expires == null || !Instant.now().isBefore(expires) || attempts <= 0) {
            clearChallenge();
            throw new BusinessException("Código expirado ou indisponível.");
        }
        if (!email.equals(target) || recovery != forRecovery || !code.equals(provided)) {
            if (--attempts <= 0) clearChallenge();
            throw new BusinessException("Código inválido.");
        }
        if (recovery) {
            confirmedRecovery = email;
            confirmedUntil = expires;
        }
        clearChallenge();
        return true;
    }

    synchronized boolean consumeRecovery(String target) {
        boolean authorized = confirmedRecovery != null && confirmedRecovery.equals(target) &&
            confirmedUntil != null && Instant.now().isBefore(confirmedUntil);
        if (authorized) { confirmedRecovery = null; confirmedUntil = null; }
        return authorized;
    }

    private void clearChallenge() { code = null; email = null; expires = null; attempts = 0; }
}
