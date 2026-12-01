
# SIGESAMU — Sistema de Gestão do SAMU

![Java](https://img.shields.io/badge/Java-21-orange)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-4.1.2-green)
![MySQL](https://img.shields.io/badge/MySQL-Database-blue)
![Thymeleaf](https://img.shields.io/badge/Thymeleaf-Template-green)
![Status](https://img.shields.io/badge/Status-Projeto%20Acadêmico-red)

## Sobre o projeto

O SIGESAMU é um sistema web desenvolvido para auxiliar no gerenciamento de ocorrências e atendimentos de emergência do Serviço de Atendimento Móvel de Urgência (SAMU).

O sistema tem como objetivo centralizar informações sobre pacientes, ocorrências, equipes de atendimento, ambulâncias e hospitais, facilitando a organização e o acompanhamento dos chamados de emergência.

Este projeto foi desenvolvido para fins acadêmicos no curso Técnico em Informática do Instituto Federal de São Paulo (IFSP) — Campus Itapetininga.

## Objetivos

- Organizar os registros de atendimentos de emergência.
- Facilitar o cadastro e a consulta de pacientes.
- Classificar ocorrências conforme sua gravidade.
- Gerenciar equipes e ambulâncias disponíveis.
- Acompanhar as etapas dos atendimentos.
- Auxiliar no encaminhamento hospitalar.
- Manter o histórico das ocorrências.
- Controlar o acesso às funcionalidades do sistema.

## Tecnologias utilizadas

| Tecnologia | Finalidade |
|---|---|
| Java 21 | Linguagem de programação |
| Spring Boot | Desenvolvimento back-end |
| Spring MVC | Organização da aplicação |
| Spring Data JPA | Persistência de dados |
| Hibernate | Mapeamento objeto-relacional |
| Spring Security | Autenticação e autorização |
| BCrypt | Proteção de senhas |
| MySQL | Banco de dados relacional |
| Thymeleaf | Integração entre back-end e front-end |
| HTML5 | Estrutura das páginas |
| CSS3 | Estilização e responsividade |
| JavaScript | Interatividade |
| Maven | Gerenciamento de dependências |
| Git e GitHub | Controle de versão |

## Product Backlog — 21 User Stories

| ID | Funcionalidade |
|---|---|
| US01 | Cadastro de Ocorrência |
| US02 | Classificação da Ocorrência |
| US03 | Localização da Ocorrência |
| US04 | Cadastro de Paciente |
| US05 | Cadastro de Equipes |
| US06 | Cadastro de Ambulâncias |
| US07 | Controle de Disponibilidade |
| US08 | Distribuição de Ocorrências |
| US09 | Acompanhamento do Atendimento |
| US10 | Status da Ambulância |
| US11 | Histórico de Ocorrências |
| US12 | Pesquisa de Ocorrências |
| US13 | Login e Controle de Acesso |
| US14 | Perfis de Usuário |
| US15 | Dashboard |
| US16 | Cadastro de Hospitais |
| US17 | Encaminhamento do Paciente |
| US18 | Notificação de Nova Ocorrência |
| US19 | Banco de Dados |
| US20 | Responsividade |
| US21 | Segurança dos Dados |

## Fluxo operacional

1. Autenticação do usuário.
2. Identificação ou cadastro do paciente.
3. Registro da ocorrência.
4. Classificação da gravidade.
5. Registro da localização.
6. Consulta de equipes e ambulâncias disponíveis.
7. Distribuição da ocorrência.
8. Acompanhamento do atendimento.
9. Seleção do hospital de destino.
10. Encaminhamento do paciente.
11. Encerramento do atendimento.
12. Liberação dos recursos e consulta do histórico.

## Arquitetura do sistema

O projeto utiliza o padrão MVC (Model-View-Controller), com separação das responsabilidades em camadas.

- Model: representação das entidades do banco de dados.
- Repository: comunicação com o banco de dados.
- Service: implementação das regras de negócio.
- Controller: gerenciamento das requisições.
- View: interface gráfica utilizando Thymeleaf, HTML e CSS.
- Config: configurações da aplicação e segurança.

## Estrutura do projeto

    sigesamu/
    ├── src/
    │   ├── main/
    │   │   ├── java/
    │   │   │   └── br/com/sigesamu/
    │   │   │       ├── config/
    │   │   │       ├── controller/
    │   │   │       ├── model/
    │   │   │       ├── repository/
    │   │   │       └── service/
    │   │   └── resources/
    │   │       ├── static/
    │   │       ├── templates/
    │   │       └── application.properties
    │   └── test/
    ├── .mvn/
    ├── .gitignore
    ├── mvnw
    ├── mvnw.cmd
    └── pom.xml

## Banco de dados

O sistema utiliza MySQL para o armazenamento e gerenciamento das informações.

Principais tabelas:

- usuarios
- pacientes
- ocorrencias
- equipes
- ambulancias
- distribuicoes
- hospitais
- encaminhamentos
- notificacoes_ocorrencia
- ocorrencia_paciente

O relacionamento entre pacientes e ocorrências permite que um paciente esteja associado a diversos atendimentos, preservando seu histórico.

## Perfis de acesso

### Administrador (ADMIN)

Responsável pelo gerenciamento administrativo, usuários, recursos e indicadores do sistema.

### Atendente (ATENDENTE)

Responsável pelo registro de pacientes, ocorrências e informações iniciais do atendimento.

### Operador (OPERADOR)

Responsável pela distribuição das ocorrências, acompanhamento dos atendimentos e consulta dos recursos operacionais.

## Segurança

O sistema utiliza Spring Security para autenticação e controle de acesso.

As senhas dos usuários são protegidas com BCrypt. As credenciais de configuração são fornecidas por variáveis de ambiente, evitando seu armazenamento direto no código-fonte.

## Como executar o projeto

### Pré-requisitos

- Java JDK 21
- Maven
- MySQL Server
- Git
- Navegador web
- VS Code ou outra IDE Java

### 1. Clonar o repositório

    git clone https://github.com/sabrinafernandes0803-hue/sigesamu.git

    cd sigesamu

### 2. Configurar o banco de dados

No MySQL Workbench, execute:

    CREATE DATABASE IF NOT EXISTS sigesamu;

A aplicação utiliza o Hibernate para criação e atualização das tabelas.

Em bancos existentes de versões anteriores, pode ser necessário executar as migrações correspondentes.

### 3. Configurar as variáveis de ambiente

No PowerShell:

    $env:DB_PASSWORD="SUA_SENHA_MYSQL"
    $env:SIGESAMU_ADMIN_EMAIL="SEU_EMAIL"
    $env:SIGESAMU_ADMIN_PASSWORD="SUA_SENHA_ADMIN"

Substitua os valores pelos dados do seu ambiente.

### 4. Compilar o projeto

    mvn clean compile

### 5. Executar a aplicação

    mvn spring-boot:run

### 6. Acessar o sistema

Abra o navegador:

http://localhost:8080

## Diferenciais do projeto

- Interface personalizada e responsiva.
- Integração entre front-end, back-end e banco de dados.
- Controle de acesso por perfil de usuário.
- Histórico de atendimentos por paciente.
- Pesquisa por nome, CPF e Cartão SUS.
- Controle de disponibilidade dos recursos.
- Notificações de novas ocorrências.
- Apoio à recomendação de hospitais por distância.

## Status do desenvolvimento

Projeto acadêmico com funcionalidades implementadas e em validação integrada.

A recomendação hospitalar utiliza distância geográfica estimada e não substitui a avaliação dos profissionais responsáveis.

O sistema não possui integração real com serviços de emergência e não deve ser utilizado em atendimentos médicos reais.

## Instituição de ensino

Instituto Federal de Educação, Ciência e Tecnologia de São Paulo — IFSP

Campus Itapetininga

Curso Técnico em Informática

Ano: 2026

---

SIGESAMU — Tecnologia aplicada à organização e ao gerenciamento de atendimentos de emergência.
