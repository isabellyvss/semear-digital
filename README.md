# Semear Digital

MVP de gestão de cestas básicas para associações comunitárias, desenvolvido na disciplina **Projeto de Software** (Análise e Desenvolvimento de Sistemas – Cruzeiro do Sul Virtual).

O sistema atende ao cenário do **Instituto Semear Juntos** (organização fictícia usada no projeto acadêmico), que distribui cestas básicas para cerca de 120 famílias e controlava cadastro, estoque e entregas em papel. O projeto está ligado ao **ODS 2 – Fome Zero** (meta 2.1).

## O que o MVP faz

| Requisito | Funcionalidade |
|---|---|
| RF01 | Cadastro de famílias com telefone único e consentimento LGPD |
| RF02 | Busca por nome ou telefone mostrando se a família já retirou a cesta no mês |
| RF03 | Registro de entrega com **bloqueio de cesta duplicada no mesmo mês** e baixa automática no estoque |
| RF04 | Entrada de doações e alerta de itens abaixo da quantidade mínima |
| RNF01/02 | Autenticação com senha em hash BCrypt, perfis (Coordenação/Voluntário), validação no servidor, consultas parametrizadas, mensagens de erro sem detalhes técnicos |

## Tecnologias

- Java 21 + Spring Boot 3 (Web, Data JPA, Validation, Security)
- H2 em memória (desenvolvimento e testes) e PostgreSQL (produção)
- Front-end web responsivo em HTML/CSS/JS servido pela própria aplicação
- JUnit 5, Mockito e Spring MockMvc nos testes
- GitHub Actions para Integração Contínua

## Como rodar

```bash
mvn spring-boot:run
```

Acesse `http://localhost:8080`. Usuários de desenvolvimento: `coordenacao` e `voluntario`, ambos com senha `troque-esta-senha` (definidas por propriedade; em produção vêm de variáveis de ambiente).

Os dados carregados em `data.sql` são **fictícios**.

## Testes

```bash
mvn verify
```

- **Unitários** (`EntregaServiceTest`, `FamiliaServiceTest`): regras de negócio isoladas com Mockito.
- **Integração** (`FluxoEntregaIntegracaoTest`): sobem a aplicação com H2 e testam a API de ponta a ponta, incluindo bloqueio de duplicidade, alerta de estoque, controle de acesso, tentativa de injeção de SQL e de XSS.

A cada push ou Pull Request para `main`, o workflow `.github/workflows/ci.yml` compila o projeto e roda todos os testes.

## Produção

Ative o perfil `prod` e defina as variáveis `DATABASE_URL`, `DATABASE_USERNAME`, `DATABASE_PASSWORD`, `SEMEAR_COORDENACAO_USUARIO`, `SEMEAR_COORDENACAO_SENHA`, `SEMEAR_VOLUNTARIO_USUARIO` e `SEMEAR_VOLUNTARIO_SENHA`. Há um `Dockerfile` para empacotar a aplicação.

## Fluxo de trabalho

- `main` protegida: mudanças entram por Pull Request, com CI verde e revisão.
- Branches por funcionalidade (`feature/...`) e commits no padrão *Conventional Commits* (`feat:`, `fix:`, `test:`, `docs:`, `ci:`).
