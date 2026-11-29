
package model.bean;


public class Eleitor extends Pessoa {

    private String tituloEleitoral;
    private String zona;
    private boolean jaVotou;

    /* Construtor completo */
    public Eleitor(int id, String nome, String cpf, String tituloEleitoral, String zona, boolean jaVotou) {
        super(id, nome, cpf);
        this.tituloEleitoral = tituloEleitoral;
        this.zona = zona;
        this.jaVotou = jaVotou;
    }

    /* Construtor vazio*/
    public Eleitor() {
        super();
    }

    /* Saber se já votou e se está qapto para votar*/
    public boolean AptoParaVotar() {
        return !this.jaVotou;
    }

    /* Exibir da classe mãe (Abstrato de Pessoa*/
    public void exibirInfo() {
        String statusVoto = jaVotou ? "Sim" : "Não";
        System.out.printf("Eleitor [ID: %d | Nome: %s | CPF: %s | Título: %s | Zona: %s | Já votou: %s]%n",
                getId(), getNome(), getCpf(), tituloEleitoral, zona, statusVoto);
    }

    /* Getters e Setters */
    public String getTituloEleitoral() {
        return tituloEleitoral;
    }

    public void setTituloEleitoral(String tituloEleitoral) {
        this.tituloEleitoral = tituloEleitoral;
    }

    public String getZona() {
        return zona;
    }

    public void setZona(String zona) {
        this.zona = zona;
    }

    public boolean isJaVotou() {
        return jaVotou;
    }

    public void setJaVotou(boolean jaVotou) {
        this.jaVotou = jaVotou;
    }
}