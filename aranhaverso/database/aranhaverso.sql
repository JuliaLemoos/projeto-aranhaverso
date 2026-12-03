CREATE DATABASE IF NOT EXISTS aranhaverso;
USE aranhaverso;

CREATE TABLE universo (
id INT AUTO_INCREMENT PRIMARY KEY,
nome VARCHAR(100) NOT NULL,
codigo VARCHAR(20) NOT NULL UNIQUE,
descricao VARCHAR(255)
);

CREATE TABLE personagem (
id INT AUTO_INCREMENT PRIMARY KEY,
nome VARCHAR(100) NOT NULL,
codinome VARCHAR(100) NOT NULL,
idade INT NOT NULL,
habilidade_especial VARCHAR(255) NOT NULL,
tipo VARCHAR(20) NOT NULL,
equipe VARCHAR(100),
nivel_ameaca VARCHAR(20),
objetivo VARCHAR(255),
universo_id INT NOT NULL,
CONSTRAINT fk_personagem_universo FOREIGN KEY (universo_id) REFERENCES universo(id),
CONSTRAINT chk_tipo_personagem CHECK (tipo IN ('HEROI', 'VILAO')),
CONSTRAINT chk_nivel_ameaca CHECK (nivel_ameaca IS NULL OR nivel_ameaca IN ('BAIXO', 'MEDIO', 'ALTO', 'CRITICO'))
)