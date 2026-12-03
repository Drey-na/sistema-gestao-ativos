package com.sga.sistema.auditoria;

import org.hibernate.envers.RevisionListener;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

// Associa cada revisão ao usuário autenticado que fez a alteração

public class AuditoriaRevisionListener implements RevisionListener {

    @Override
    public void newRevision(Object objetoRevisao) {
        Authentication autenticacao =
                SecurityContextHolder.getContext().getAuthentication();

        if (autenticacao == null
                || !autenticacao.isAuthenticated()
                || autenticacao instanceof AnonymousAuthenticationToken) {
            return;
        }

        try {
            Long usuarioId = Long.valueOf(autenticacao.getName());
            ((RevisaoAuditoria) objetoRevisao).setUsuarioId(usuarioId);
        } catch (NumberFormatException erro) {
            throw new IllegalStateException(
                    "O subject do JWT precisa conter o ID numérico do usuário.",
                    erro);
        }
    }
}