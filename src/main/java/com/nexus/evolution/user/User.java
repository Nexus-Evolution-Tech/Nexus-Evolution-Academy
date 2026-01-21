package com.nexus.evolution.user;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "users")

// Sem o Lombok, é preciso criar tudo abaixo na mão para o JPA persistir a tabela no banco
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class User {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	
	@Column(nullable = false)
	private String nome;
	
	@Column(nullable = false, unique = true)
	private String email;
	
	@Column(nullable = false)
	private String password;
	
	@Column(nullable = false)
	@Enumerated(EnumType.STRING)
	private Role role;
}
