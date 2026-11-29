# Patas & Cia - Sistema para PetShop

Aplicação web em **Java (Servlets + JSP) com MySQL**, em camadas **MVC + DAO**, para cadastrar clientes,
animais e serviços, agendar atendimentos e controlar pagamentos.
É a versão corrigida e completa do projeto `MuriloSilvaCoelho/PetShop`.

## O que o sistema faz

| Tela | O que você faz |
|---|---|
| Início | Agenda do dia, números da loja (a receber, recebido no mês) e aniversariantes do mês |
| Clientes | Cadastrar, consultar (lista, busca e detalhe), editar e excluir |
| Animais | Cadastrar, consultar, editar e excluir; ver histórico de atendimentos |
| Serviços | Cadastrar, editar, ativar/desativar e excluir |
| Atendimentos | Agendar com vários serviços, acompanhar status (agendado, em andamento, concluído, cancelado), editar e excluir |
| Pagamentos | Confirmar, cancelar ou trocar a forma de pagamento |

**Processo de negócio automatizado:** ao agendar, o sistema busca o preço de cada serviço no banco,
**calcula o total sozinho** (o valor nunca vem do formulário) e **gera o pagamento pendente** (relação 1:1).
Cancelar o atendimento cancela o pagamento pendente junto. Tudo é gravado em uma única transação.

## Relacionamentos

```
Cliente 1 ──── n Animal 1 ──── n Atendimento 1 ──── 1 Pagamento
                                     n
                                     │  (tabela atendimento_servico, guarda o valor cobrado)
                                     n
                                  Servico
```

## Requisitos

- **JDK 17 ou superior** (recomendado 17 ou 21)
- **MySQL 8**
- **Apache Tomcat 9.0.x** (usa `javax.servlet`; veja "Tomcat 10+" mais abaixo)
- **Maven 3.9+** (o NetBeans já traz um embutido)

## Passo a passo para rodar

### 1. Criar o banco de dados

No terminal (na pasta do projeto):

```bash
mysql -u root -p < database/schema.sql
mysql -u root -p < database/dados_exemplo.sql     # opcional: dados de exemplo
```

No **MySQL Workbench**: *File > Open SQL Script*, abra `database/schema.sql` e clique no raio. Depois repita com
`dados_exemplo.sql`. Os scripts criam o schema `petshop` (e **apagam** as tabelas dele se já existirem).

### 2. Configurar a conexão

Edite `src/main/resources/db.properties`:

```properties
db.url=jdbc:mysql://localhost:3306/petshop?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=America/Sao_Paulo&useUnicode=true&characterEncoding=UTF-8
db.user=root
db.password=SUA_SENHA
```

Se o seu banco da disciplina tem outro nome (por exemplo `aula_ioo`), troque `petshop` na URL **e** no `USE`/`CREATE DATABASE` do `schema.sql`.

Para não deixar senha em arquivo, use variáveis de ambiente (elas têm prioridade):
`PETSHOP_DB_URL`, `PETSHOP_DB_USER`, `PETSHOP_DB_PASSWORD`.

### 3. Compilar e executar

**NetBeans:** *File > Open Project*, escolha a pasta, clique com o botão direito no projeto, *Run*, e escolha o Tomcat 9.

**Maven + Tomcat manual:**

```bash
mvn clean package
# copie target/petshop.war para a pasta webapps do Tomcat 9 e inicie o Tomcat
```

### 4. Abrir no navegador

`http://localhost:8080/petshop/`

## Estrutura do projeto

```
database/                 schema.sql e dados_exemplo.sql
src/main/java/com/mycompany/petshop/
  model/                  entidades com regras de negócio (Cliente, Animal, Servico, Atendimento, ItemAtendimento, Pagamento)
  model/enums/            StatusAtendimento, StatusPagamento, FormaPagamento, Porte, Sexo
  dao/                    CrudDAO (interface), AbstractDAO, e um DAO por entidade
  controller/             BaseController e um Servlet por tela
  filter/                 SegurancaFilter (CSRF, cabeçalhos, UTF-8)
  util/                   Conexao, Validador, Validacao, Formatador
  exception/              DaoException (técnica) e RegraNegocioException (mensagem ao usuário)
src/main/webapp/
  WEB-INF/views/          páginas JSP (inacessíveis direto pelo navegador)
  WEB-INF/tags/           layout.tag (estrutura comum) e acaoPost.tag (botões POST com CSRF)
  assets/                 CSS, JavaScript e ícone
```

## Como cada critério é atendido

- **Funcionalidades e relacionamentos:** CRUD completo de Cliente (12 atributos) e Animal (12), mais Serviço, Atendimento e Pagamento; relações 1:n, n:n e 1:1 com chaves estrangeiras; consulta por id e listagem.
- **Boas práticas de OO:** encapsulamento, validação dentro da própria entidade, enums com regras (transições de status), interface `CrudDAO`, herança (`BaseController`, `AbstractDAO`), exceções específicas, `BigDecimal` para dinheiro.
- **MVC:** Model (entidades), View (JSP sem scriptlets, proibidos no `web.xml`), Controller (Servlets). GET só exibe; POST altera e redireciona (Post-Redirect-Get).
- **DAO:** todo acesso ao banco fica em `dao/`, só com `PreparedStatement` e `try-with-resources`; gravações em várias tabelas usam transação.
- **WEB, HTML, CSS, JS:** HTML semântico, CSS responsivo próprio e JavaScript externo (busca instantânea, máscaras de CPF/telefone/CEP, preenchimento de endereço pelo CEP, total estimado ao marcar serviços).
- **Usabilidade:** mensagens claras, formulários que mantêm o que foi digitado quando há erro, confirmação antes de excluir, estados vazios com orientação, foco visível e "pular para o conteúdo".
- **Toque pessoal:** identidade visual da loja (verde-petróleo e amarelo "biscoito"), agenda do dia como tela inicial e aniversariantes do mês. Para trocar o nome da loja, edite `WEB-INF/tags/layout.tag`; as cores ficam no começo do `style.css`.
- **Neutralização de vulnerabilidades:**
  - SQL Injection: apenas `PreparedStatement`.
  - XSS: toda saída escapada (`c:out` e `fn:escapeXml`) e Content-Security-Policy sem JS/CSS inline.
  - CSRF: token por sessão exigido em todo POST.
  - Exclusões nunca por GET.
  - Erros técnicos só no log (o usuário vê mensagem genérica).
  - Cookie de sessão HttpOnly, sem sessão na URL.
  - Cabeçalhos X-Frame-Options, nosniff, Referrer-Policy e Cache-Control: no-store.
  - Validação no servidor (inclusive dígitos verificadores do CPF) e senha do banco fora do código.

## O que foi corrigido em relação à versão do GitHub

| Problema encontrado | Correção |
|---|---|
| `AtendimentoDAO.java` continha a classe `PagamentoDAO` duplicada | `AtendimentoDAO` real, com transação, itens e pagamento |
| Import de `util.Conexao` apontava para pacote inexistente | `util/Conexao` criada, com configuração externa |
| `getCEP` x `getCep`, `isAtivo` x `getAtivo`, `getDuracaominutos` x `getDuracaoMinutos` | Nomes padronizados em JavaBeans |
| Métodos que lançavam `UnsupportedOperationException` | Removidos |
| `catch (NumberFormatException \| IllegalArgumentException)` (não compila) | Tratamento centralizado no `BaseController` |
| `pom.xml` sem servlet, JSTL e driver MySQL; empacotamento `jar` | `war` com todas as dependências |
| Nenhuma tela JSP; `index.xhtml` na pasta errada | 15 telas, CSS e JS |
| Atualizar sobrescrevia a data de cadastro | Gravada só na inserção |
| Valor total digitado no formulário | Calculado no servidor |
| Enums existiam mas não eram usados | Usados nas entidades, DAOs e telas |
| `PetShop.java` com menu de console vazio | Removido |
| Pastas `Controller`/`serivce`/`Conexao` em desacordo com os pacotes | Pacotes em minúsculas e coerentes |
| Sem script SQL e README vazio | `schema.sql`, `dados_exemplo.sql` e este README |

## Testes realizados

Foram executados 116 testes automatizados de ponta a ponta (Tomcat 9 + MySQL 8) cobrindo CRUD, validações,
regras de negócio (cálculo do total, status, cancelamento em cadeia), CSRF, XSS, SQL Injection, erros e
acessos indevidos, além de conferência no navegador (JavaScript, CSP e layout em 360 a 1280 px).

Observação: no ambiente de teste não havia acesso ao Maven Central, então os testes usaram o driver
JDBC do MariaDB apontando para um servidor MySQL 8 real. O código usa apenas JDBC padrão, mas o
`mvn package` e o driver `mysql-connector-j` não foram executados lá; rode o build no seu computador.

## Problemas comuns

- **`Communications link failure` / `Não foi possível conectar ao banco`:** MySQL desligado, porta diferente de 3306 ou URL errada no `db.properties`.
- **`Access denied for user`:** usuário ou senha do `db.properties` incorretos.
- **`Unknown database 'petshop'`:** o `schema.sql` ainda não foi executado.
- **Erro 404 ao abrir `http://localhost:8080/`:** o endereço certo inclui o contexto: `/petshop/`.
- **Tomcat 10 ou 11:** esses usam `jakarta.*` em vez de `javax.*`. Prefira o Tomcat 9.0.x; para migrar, troque os imports `javax.servlet` por `jakarta.servlet`, use as dependências Jakarta no `pom.xml` e as URIs `jakarta.tags.core` e `jakarta.tags.functions` nas JSPs.
- **JDK muito novo (por exemplo 26) com Tomcat 9 antigo:** se as JSPs não compilarem, use JDK 17 ou 21 ou atualize o Tomcat 9.0.x.
