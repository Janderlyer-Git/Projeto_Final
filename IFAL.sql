DROP DATABASE IF EXISTS Projeto_Final;
CREATE DATABASE Projeto_Final;
USE Projeto_Final;

CREATE TABLE Administrador (
    id INT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    login VARCHAR(255) NOT NULL UNIQUE,
    senha VARCHAR(255) NOT NULL,
    nome VARCHAR(255) NOT NULL,
    cpf VARCHAR(14) UNIQUE
);

CREATE TABLE Eleitor (
    id INT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    nome VARCHAR(255) NOT NULL,
    cpf VARCHAR(14) NOT NULL UNIQUE,
    tituloEleitoral VARCHAR(255) NOT NULL UNIQUE,
    zona VARCHAR(255),
    jaVotou BOOLEAN NOT NULL DEFAULT FALSE
);

CREATE TABLE Partido (
    id INT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    numeroPartido INT NOT NULL UNIQUE,
    sigla VARCHAR(50) NOT NULL,
    nomePartido VARCHAR(255) NOT NULL
);

CREATE TABLE Cargo (
    id INT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    nome VARCHAR(255) NOT NULL,
    quantidadeDigitos INT NOT NULL,
    descricao VARCHAR(1000)
);

CREATE TABLE Candidato (
    id INT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    nome VARCHAR(255) NOT NULL,
    cpf VARCHAR(14) NOT NULL UNIQUE,
    numero INT NOT NULL,
    foto LONGBLOB,
    votos INT NOT NULL DEFAULT 0,
    idPartido INT NOT NULL,
    idCargo INT NOT NULL,
    FOREIGN KEY (idPartido) REFERENCES Partido(id),
    FOREIGN KEY (idCargo) REFERENCES Cargo(id)
);

CREATE TABLE Voto (
    id INT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    idCandidato INT NULL,
    idCargo INT NOT NULL,
    tipoVoto ENUM('VALIDO', 'BRANCO', 'NULO') NOT NULL,
    dataHora DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    zona VARCHAR(255) NOT NULL DEFAULT 'Geral',
    FOREIGN KEY (idCandidato) REFERENCES Candidato(id),
    FOREIGN KEY (idCargo) REFERENCES Cargo(id)
);

-- Administrador padrão para acesso inicial
INSERT INTO Administrador (login, senha, nome, cpf) 
VALUES ('admin', '1234', 'Administrador Geral', '000.000.000-00');
