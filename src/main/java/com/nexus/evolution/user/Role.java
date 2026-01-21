package com.nexus.evolution.user;

public enum Role {
//	OWNER, //Controle total: criar cursos, gerenciar pagamentos, adicionar admins, ver relatórios, deletar qualquer conteúdo.
	ADMIN, //equipe de confiança: Criar/editar cursos, gerenciar usuários, aprovar conteúdos, ver relatórios parciais.
	STUDENT, // usuários da plataforma: Acessar cursos pagos que comprou, ver histórico, baixar materiais.
//	GUEST //visitantes sem conta: Ver cursos disponíveis, acessar conteúdos gratuitos ou pré-visualizações.
}
