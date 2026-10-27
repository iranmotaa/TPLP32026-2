package org.iran.model;

import jakarta.persistence.*;

@Entity
@Table(name = "credenciais")
public class Credencial {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String codigo;
    private TipoCredencial tipo;

    public Credencial() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getCodigo() { return codigo; }
    public void setCodigo(String codigo) { this.codigo = codigo; }
    public TipoCredencial getTipo() { return tipo; }
    public void setTipo(TipoCredencial tipo) { this.tipo = tipo; }
}
