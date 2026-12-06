package sptech.example;

public class Vilao extends Personagem {
    private NivelAmeaca nivelAmeaca;
    private String objetivo;
    private HeroiAranha heroiRival;

    public Vilao(String nome, String codinome, Integer idade, String habilidadeEspecial, Universo universo,
                 NivelAmeaca nivelAmeaca, String objetivo, HeroiAranha heroiRival) {
        super(nome, codinome, idade, habilidadeEspecial, TipoPersonagem.VILAO, universo);
        this.nivelAmeaca = nivelAmeaca;
        this.objetivo = objetivo;
        this.heroiRival = heroiRival;
    }

    public Vilao(Integer id, String nome, String codinome, Integer idade, String habilidadeEspecial,
                 Universo universo, NivelAmeaca nivelAmeaca, String objetivo, HeroiAranha heroiRival) {
        super(id, nome, codinome, idade, habilidadeEspecial, TipoPersonagem.VILAO, universo);
        this.nivelAmeaca = nivelAmeaca;
        this.objetivo = objetivo;
        this.heroiRival = heroiRival;
    }

    public NivelAmeaca getNivelAmeaca() {
        return nivelAmeaca;
    }

    public void setNivelAmeaca(NivelAmeaca nivelAmeaca) {
        this.nivelAmeaca = nivelAmeaca;
    }

    public String getObjetivo() {
        return objetivo;
    }

    public void setObjetivo(String objetivo) {
        this.objetivo = objetivo;
    }

    public HeroiAranha getHeroiRival() {
        return heroiRival;
    }

    public void setHeroiRival(HeroiAranha heroiRival) {
        this.heroiRival = heroiRival;
    }

    @Override
    public void exibirInformacoes() {
        System.out.println("\nVILÃO");
        System.out.println("ID: " + getId());
        System.out.println("Nome: " + getNome());
        System.out.println("Codinome: " + getCodinome());
        System.out.println("Idade: " + getIdade());
        System.out.println("Habilidade especial: " + getHabilidadeEspecial());
        System.out.println("Universo: " + getUniverso().getNome());
        System.out.println("Nível de ameaça: " + nivelAmeaca);
        System.out.println("Objetivo: " + objetivo);
        System.out.println("Herói rival: " + (heroiRival == null ? "Não definido" : heroiRival.getCodinome()));
        System.out.println("=====================================");
    }
}