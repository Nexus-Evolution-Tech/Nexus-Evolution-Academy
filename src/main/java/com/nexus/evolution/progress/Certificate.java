package com.nexus.evolution.progress;

import java.time.LocalDateTime;

import com.nexus.evolution.enrollment.Enrollment;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "certificates",
       uniqueConstraints = {
           @UniqueConstraint(columnNames = {"enrollment_id"})
       })
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Certificate {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "enrollment_id")
    private Enrollment enrollment;

    private LocalDateTime issuedAt;

    // código para validar/consultar o certificado (UUID)
    @Column(nullable = false, unique = true)
    private String code;

    // URL para download do PDF (pode ser gerada posteriormente)
    private String pdfUrl;
}
