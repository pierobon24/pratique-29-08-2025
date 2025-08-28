package modelo;

public class Usuario {
    private String username;
    private String nome;
    private String email;
    private String telefone;

    public Usuario(String username, String nome, String email, String telefone) {
        this.username = username;
        this.nome = nome;
        this.email = email;
        this.telefone = telefone;
    }

    public String getNome() { return nome; }
    public String getEmail() { return email; }
    public String getTelefone() { return telefone; }
    public String getUsername() {return username; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Usuario usuario = (Usuario) o;
        return username.equalsIgnoreCase(usuario.username); // compara pelo username
    }

    @Override
    public int hashCode() {
        return username.toLowerCase().hashCode();
    }
    @Override
    public String toString() {
        return nome + " (" + email + ", " + telefone + "). Username: " + username;
    }
}




