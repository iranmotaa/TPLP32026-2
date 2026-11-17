package org.iran.dto.participante;

public class ParticipanteDTO {
    private Long id;
    private String nome;
    private String email;
    private String telefone;
    private String credencialCodigo;
    private String credencialTipo;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getTelefone() { return telefone; }
    public void setTelefone(String telefone) { this.telefone = telefone; }
    public String getCredencialCodigo() { return credencialCodigo; }
    public void setCredencialCodigo(String credencialCodigo) { this.credencialCodigo = credencialCodigo; }
    public String getCredencialTipo() { return credencialTipo; }
    public void setCredencialTipo(String credencialTipo) { this.credencialTipo = credencialTipo; }
}
