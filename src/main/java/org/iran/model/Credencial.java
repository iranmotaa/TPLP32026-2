package org.iran.model;

import jakarta.persistence.*;

@Entity
@Table(name = "credenciais")
public class Credencial {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String codigo;

    @Enumerated(EnumType.STRING)
    private TipoCredencial tipo;

    @OneToOne(mappedBy = "credencial")
    private Participante participante;

    public Credencial() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getCodigo() { return codigo; }
    public void setCodigo(String codigo) { this.codigo = codigo; }
    public TipoCredencial getTipo() { return tipo; }
    public void setTipo(TipoCredencial tipo) { this.tipo = tipo; }
    public Participante getParticipante() { return participante; }
    public void setParticipante(Participante participante) { this.participante = participante; }
}
