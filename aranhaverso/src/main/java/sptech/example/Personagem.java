package sptech.example;

public abstract class Personagem {
    private Integer id;
    private String nome;
    private String codinome;
    private Integer idade;
    private String habilidadeEspecial;
    private TipoPersonagem tipo;
    private Universo universo;

    public Personagem(String nome, String codinome, Integer idade, String habilidadeEspecial, TipoPersonagem tipo, Universo universo) {
        this.nome = nome;
        this.codinome = codinome;
        this.idade = idade;
        this.habilidadeEspecial = habilidadeEspecial;
        this.tipo = tipo;
        this.universo = universo;
    }

    public Personagem(Integer id, String nome, String codinome, Integer idade, String habilidadeEspecial, TipoPersonagem tipo, Universo universo) {
        this.id = id;
        this.nome = nome;
        this.codinome = codinome;
        this.idade = idade;
        this.habilidadeEspecial = habilidadeEspecial;
        this.tipo = tipo;
        this.universo = universo;
    }

    public abstract void exibirInformacoes();

    public int getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getCodinome() {
        return codinome;
    }

    public void setCodinome(String codinome) {
        this.codinome = codinome;
    }

    public int getIdade() {
        return idade;
    }

    public void setIdade(Integer idade) {
        this.idade = idade;
    }

    public String getHabilidadeEspecial() {
        return habilidadeEspecial;
    }

    public void setHabilidadeEspecial(String habilidadeEspecial) {
        this.habilidadeEspecial = habilidadeEspecial;
    }

    public TipoPersonagem getTipo() {
        return tipo;
    }

    public void setTipo(TipoPersonagem tipo) {
        this.tipo = tipo;
    }

    public Universo getUniverso() {
        return universo;
    }

    public void setUniverso(Universo universo) {
        this.universo = universo;
    }
}