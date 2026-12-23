# Julius Finance — Gestão Financeira em Java

**Portfólio de Elton Santos · Interface gráfica desktop com Java Swing**

Projeto acadêmico desenvolvido em equipe para a disciplina de Linguagem de Programação Orientada a Objetos no IFPE Campus Paulista. O Julius Finance aplica conceitos de POO a um sistema de gestão financeira com interface desktop.

Este fork destaca minha participação na construção e no refinamento das telas, com evidências no histórico Git. Os créditos da equipe e a descrição original foram preservados.

[Meu perfil](https://github.com/Elton-dev01) · [Projeto original](https://github.com/isjustjefferson/Projeto-LPOO) · [Código da interface](src/com/projetolpoo/gui/) · [Configuração Maven](pom.xml)

[![Java build](https://github.com/Elton-dev01/Projeto-LPOO/actions/workflows/java-build.yml/badge.svg?branch=main)](https://github.com/Elton-dev01/Projeto-LPOO/actions/workflows/java-build.yml)

[Execução local](#compilação-e-execução-local) · [Arquitetura](#arquitetura-da-aplicação) · [Evidências de contribuição](#evidências-por-commit)

## Prévia da interface

![Tela de login do Julius Finance em Java Swing](docs/portfolio/login.jpg)

*Captura real da janela Swing executada em Java 21 com display virtual Linux, no [GitHub Actions](https://github.com/Elton-dev01/Projeto-LPOO/actions/runs/51412792623). O botão de recuperação de senha foi ajustado para evitar corte do texto. Nenhum dado de usuário foi informado e os fluxos de autenticação não foram testados nessa captura.*

## Minha participação

Minha atuação documentada concentra-se na interface gráfica. Analisei os quatro commits registrados com autoria de Elton Santos, incluindo o conteúdo das alterações e as branches em que aparecem.

| Frente | Contribuição |
| --- | --- |
| Estrutura das telas | Início das classes gráficas de login, cadastro, recuperação de senha e dashboard no pacote gui, preparadas para edição com WindowBuilder |
| Login | Campos com textos de orientação, tratamento de foco, ajustes de layout e controle de exibição da senha com ícones |
| Cadastro | Refinamento dos campos, botões, apresentação e comportamento visual do fluxo |
| Recuperação de senha | Ajustes na tela de entrada de e-mail, navegação e interação com os controladores existentes |
| Recursos visuais | Inclusão de imagens, botões e ícones e ajustes do classpath para os recursos da interface |

O código atual das telas chama UserController e EmailController e apresenta mensagens ao usuário. Esses controladores e as regras de negócio são componentes do trabalho coletivo. A contribuição individual descrita acima corresponde às alterações dos commits, sem atribuir a mim toda a autenticação ou o envio de e-mails.

## Evidências por commit

| Commit | Data | O que mudou | Presença no histórico original |
| --- | --- | --- | --- |
| [2c7b590](https://github.com/isjustjefferson/Projeto-LPOO/commit/2c7b5902ce4fd10caa789d7475eb1f9d9856acf7) | 19/06/2025 | Substituição das classes iniciais por estruturas gráficas de login, cadastro, recuperação e dashboard | main e test |
| [a0d50d5](https://github.com/isjustjefferson/Projeto-LPOO/commit/a0d50d5b35bca0c9d4dfb24501f58134212faa78) | 15/07/2025 | Placeholders, recursos de imagem, classpath e evolução visual do login | test |
| [5dcbc94](https://github.com/isjustjefferson/Projeto-LPOO/commit/5dcbc94284bbe29c7de85eb21bfb45b938a1dd10) | 17/07/2025 | Refinamento das telas de cadastro, login e recuperação de senha e dos botões gráficos | test |
| [9b05db8](https://github.com/isjustjefferson/Projeto-LPOO/commit/9b05db867bcb3bedb1a6e42b9ebc12b2df4e3828) | 18/07/2025 | Ajustes finais do login, foco dos campos, visibilidade da senha, imagens e correções nas telas de acesso | main |

Há **quatro commits distintos entre as branches examinadas**, dos quais dois são alcançáveis pela main e dois somente pela test. Alterações com propósitos semelhantes podem aparecer na versão final por outros caminhos do histórico. A contagem acima acompanha os identificadores dos commits e não presume um merge da test.

## Tecnologias e organização

| Parte do sistema | Tecnologia ou estrutura observada |
| --- | --- |
| Linguagem | Java, com compilação para Java 21 no pom.xml |
| Interface | Swing e AWT, com componentes JFrame, JPanel, JTextField, JPasswordField e botões |
| Edição visual | Estruturas de interface preparadas para WindowBuilder |
| Dependências | Maven |
| Persistência descrita pelo projeto | SQLite |
| Comunicação entre camadas | Telas em gui acionam controladores em business e tratam exceções da aplicação |

A experiência deste projeto envolveu composição de componentes, programação orientada a eventos, tratamento de foco, navegação entre janelas e organização dos recursos visuais. O controle de visibilidade da senha atua na apresentação do campo. A segurança da conta também depende das camadas de negócio e persistência.

## Arquitetura da aplicação

~~~mermaid
flowchart LR
  GUI["Swing/AWT · telas e diálogos"] --> B["Controladores · regras e operações"]
  B --> E["Entidades Java"]
  B --> R["Repositórios JDBC"]
  R --> D[("SQLite")]
  B --> S["Serviço de e-mail"]
  S --> P["Servidor SMTP configurado"]
~~~

As classes de [interface](src/com/projetolpoo/gui), [negócio](src/com/projetolpoo/business), [entidades](src/com/projetolpoo/entities) e [persistência](src/com/projetolpoo/database) ficam separadas em pacotes. É uma aplicação desktop, não uma API HTTP.

## Compilação e execução local

Pré-requisitos: JDK 21, Maven e um ambiente gráfico para abrir o Swing. Na raiz do repositório:

~~~bash
mvn clean verify
mvn exec:java
~~~

O segundo comando abre a classe LoginInterface. Na primeira conexão, o programa cria automaticamente um SQLite vazio em data/julius.db com as tabelas necessárias. Para usar outro arquivo local, configure JULIUS_DB_PATH. Os bancos e arquivos auxiliares locais não são incluídos no código atual nem no empacotamento. Use apenas dados fictícios.

Para o fluxo de envio de e-mails, configure as variáveis de ambiente JULIUS_SMTP_HOST, JULIUS_SMTP_PORT (padrão 587), JULIUS_SMTP_USER e JULIUS_SMTP_PASSWORD. Não são necessárias para compilar. Não use credenciais reais em arquivos versionados.

### Evidência de build

Em 23/12/2026, o [GitHub Actions](https://github.com/Elton-dev01/Projeto-LPOO/actions/runs/51410485542) compilou e empacotou o projeto em Java 21 e verificou que as classes e imagens esperadas estão no JAR, sem incluir os arquivos SQLite. Essa validação não é um teste funcional da interface, do banco ou de e-mail.

### Limites do projeto acadêmico

A configuração SMTP é externa. A revisão de portfólio assistida por IA acrescenta uma base SQLite limpa por padrão, validação da senha informada, hashes PBKDF2-HMAC-SHA256 com salt aleatório, recuperação de senha com validade e uso limitado e remoção de metas restrita à conta. O algoritmo utiliza 600 mil iterações, seguindo o [guia OWASP](https://cheatsheetseries.owasp.org/cheatsheets/Password_Storage_Cheat_Sheet.html), sem afirmar conformidade de todo o sistema.

O banco antigo não é migrado automaticamente: a aplicação usa um arquivo novo e rejeita credenciais legadas sem hash. O histórico acadêmico não foi reescrito; as versões antigas podem conter dados de demonstração. Não reutilize esse banco nem credenciais antigas em um serviço real. Os testes de integração usam banco temporário e contas sintéticas. Execute `mvn test` para verificar autenticação, isolamento e criação do schema. O envio SMTP real não foi testado e a aplicação continua sendo um exercício desktop, não um serviço financeiro de produção.

## Escopo da análise

O projeto original registra a entrega como concluída. A análise original foi baseada no código e no histórico. A revisão de portfólio subsequente validou a compilação Java 21 em CI, mas não executou a interface nem testou o envio de e-mails.

A main original examinada foi 6856eb03af5c3eb096a5a33c2d96238e13d21aa3. O fork preserva também a branch test para manter as contribuições consultáveis. Para executar ou evoluir o sistema, confira as dependências do pom.xml e a configuração dos serviços utilizados pela equipe.

## Créditos da equipe

O histórico registra contribuições de:

- Jefferson — autoria registrada no Git.
- Enderson Carvalho — autoria registrada no Git.
- David-DEV — autoria registrada no Git.
- Vinícius Castro — autoria registrada no Git.
- Arthur Vinícius — autoria registrada no Git.
- ArthurJoseV — autoria registrada no Git.
- [Elton Santos](https://github.com/Elton-dev01) — contribuições de interface detalhadas acima.

Os nomes foram mantidos como aparecem no histórico, sem presumir que aliases diferentes representam pessoas diferentes. O [repositório original](https://github.com/isjustjefferson/Projeto-LPOO) conserva o contexto do trabalho coletivo.

## Descrição original do projeto

### Julius Finance - Projeto LPOO

Projeto prático desenvolvido para a disciplina de Linguagem de Programação Orientada a Objetos no IFPE - Campus Paulista.

## Descrição
Este projeto aplica os fundamentos da POO para um sistema de gestão financeira. O foco principal foi a estruturação de um código escalável, organizado e seguindo boas práticas de desenvolvimento Java.

## Conceitos Aplicados
* **Abstração e Encapsulamento**: Proteção de dados e modelagem de entidades reais.
* **Herança e Polimorfismo**: Reuso de código e flexibilidade entre classes.
* **Tratamento de Exceções**: Garantia de robustez do sistema.

## Tecnologias
* **Java**: Linguagem de programação.
* **SQLite**: SGBD.
* **IDE**: Eclipse/NetBeans/VSCode (a depender do integrante).

## Status do Projeto
Concluído e entregue.
