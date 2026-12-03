package sptech.example;

public class HeroiAranha extends Personagem {
    private String equipe;

    public HeroiAranha(String nome, String codinome, Integer idade, String habilidadeEspecial, TipoPersonagem tipo, Universo universo, String equipe) {
        super(nome, codinome, idade, habilidadeEspecial, tipo, universo);
        this.equipe = equipe;
    }

    public HeroiAranha(Integer id, String nome, String codinome, Integer idade, String habilidadeEspecial, TipoPersonagem tipo, Universo universo, String equipe) {
        super(id, nome, codinome, idade, habilidadeEspecial, tipo, universo);
        this.equipe = equipe;
    }

    public String getEquipe() {
        return equipe;
    }

    public void setEquipe(String equipe) {
        this.equipe = equipe;
    }

    @Override
    public void exibirInformacoes() {
        System.out.println("\nHERÓI-ARANHA");
        System.out.println("ID: " + getId());
        System.out.println("Nome: " + getNome());
        System.out.println("Codinome: " + getCodinome());
        System.out.println("Idade: " + getIdade());
        System.out.println("Habilidade especial: " + getHabilidadeEspecial());
        System.out.println("Universo: " + getUniverso().getNome());
        System.out.println("Equipe: " + equipe);
        System.out.println("==================================");
    }
}