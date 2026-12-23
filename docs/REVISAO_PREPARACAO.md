# Revisão da preparação do MVP

## Testes e reprodução

Executar na raiz do repositório:

- Windows PowerShell: `.\mvnw.cmd -B test`
- Linux/macOS: `./mvnw -B test`

Resultados desta preparação:

| Etapa | Testes | Resultado |
| --- | ---: | --- |
| Linha de base antes das mudanças | 61 | 0 falhas, 0 erros |
| Passo 1, caracterização do legado | 68 | 0 falhas, 0 erros |
| Passo 2, domínio inicial | 80 | 0 falhas, 0 erros |

O teste do Passo 1 carrega a fixture sintética de JSON, valida Livro, Filme, Série, Temporada e datas, grava em `@TempDir` e recarrega o resultado.

## Arquivos e commits desta preparação

- `docs/LEGACY.md`: documenta comandos, formato JSON legado e comportamentos caracterizados.
- `src/test/resources/fixtures/midias-legado.json`: fixture sintética, sem dados pessoais reais.
- Quatro classes `*CharacterizationTest.java`: caracterizam cadastro, busca, filtros, ordenação, persistência e datas.
- `src/main/java/domain/{Work,UserRecord,RecordStatus,WorkType}.java`: catálogo e diário pessoal em modelo independente do terminal.
- `src/test/java/domain/{ObraTest,RegistroTest}.java`: validações de domínio e regras de US04/US05 com relógio controlado.
- Commits separados: `test: adiciona linha de base e testes de caracterizacao` e `feat: adiciona modelo de dominio Obra e Registro`.
- Consulte `git log --oneline -n 3` para os hashes e histórico da branch.

Nenhum arquivo foi removido. As mudanças pré-existentes em `Main.java` e `.github/workflows/backend-ci.yml`, e o diretório não rastreado `backend/`, foram mantidos fora dos commits desta preparação.

## Checklist até o Passo 2

- [x] A suíte anterior foi executada antes de alterar o domínio: 61 testes passaram.
- [x] O legado foi caracterizado sem alteração de `src/main/java` no Passo 1.
- [x] `Work` separa metadados de catálogo do estado pessoal.
- [x] `UserRecord` valida status, nota e resenha e usa `Clock` injetável.
- [x] Datas de conclusão são definidas ao concluir e removidas ao sair de concluído.
- [x] Falhas de validação não alteram estado nem `dataAtualizacao`.
- [x] Os testes Maven passam após o Passo 2: 80 testes, 0 falhas.
- [x] Conversão entre modelos legados e domínio novo (Passo 3).
- [x] Interfaces de repositório do domínio e isolamento do estado de entrada (Passo 4).
- [ ] Demais ajustes de inconsistências, README e revisão da CI (Passos 5–6).

## Decisões e pontos de atenção

- Nota no novo domínio é `BigDecimal`, normalizada a uma casa decimal, entre `0.5` e `5.0`, em incrementos de `0.5`; `null` representa ausência.
- O domínio novo exige `usuarioId` UUID para criar um `UserRecord`; o terminal legado não carrega esse campo. A política para associação futura dos registros legados a contas continua pendente.
- Resenha vazia ou composta somente por espaços é normalizada para `null`; não foi aplicado limite de tamanho, pois MVP/PRD não especificam um.
- Temporadas não fazem parte de `Work`; permanecem no modelo legado e sua conversão será tratada no Passo 3.
- Não há migração de dados reais.

## Divergências e estado pré-existente

- O diretório `backend/` está não rastreado e o workflow `.github/workflows/backend-ci.yml` foi alterado para executar testes em `backend/pom.xml`. São uma frente paralela B02 e não foram incluídos nos commits de caracterização/domínio nem avaliados como parte desta preparação.
- `src/main/java/Main.java` já tinha uma linha em branco removida antes do trabalho; a alteração foi mantida intacta e fora dos commits.
- `.idea/` está parcialmente rastreada: `.idea/.gitignore`, `.idea/misc.xml`, `.idea/modules.xml` e `.idea/vcs.xml`. Não foram removidos.
- `.gitignore` ignora `midias_app_data.json`, mas não há regra para `*.tmp`; a cobertura deve ser decidida no Passo 4 ou relatório final.
- As cópias encontradas de `PRD.md`, `MVP.md` e `BACKLOG.md` ficam em `docs/`; não foram encontradas cópias na raiz do projeto ou na pasta pai examinada.
- Os testes não deixaram `midias_app_data.json` nem `.tmp` na raiz do projeto.

## Perguntas abertas para etapas futuras

- Qual estratégia de geração/atribuição de IDs será usada para obras e registros?
- Como registros legados sem `usuarioId` serão tratados quando houver contas?
- Quais idioma e convenções de DTOs/rotas serão adotados na API futura?
- Quais decisões pendentes de conta, recuperação, exclusão/retenção e implantação serão aprovadas antes da abertura do MVP?

## Fora do escopo desta preparação

REST, Spring Boot, PostgreSQL, autenticação e frontend React não foram implementados nesta preparação do domínio e caracterização. Alterações existentes da frente B02 foram preservadas, sem serem misturadas aos commits acima.

## Revisão complementar — 2026-12-23

### Testes e compilação

| Etapa | Testes | Resultado |
| --- | ---: | --- |
| Antes desta revisão (estado do Passo 2) | 80 | 0 falhas, 0 erros |
| Depois desta revisão | 93 | 0 falhas, 0 erros; `.\mvnw.cmd -B test` passou |

`.\mvnw.cmd -B -q compile` também passou, confirmando a compilação do terminal legado.

### Arquivos criados, alterados e intocados

- **Criados:** `src/main/java/domain/SeasonRating.java` (nota opcional por temporada, UUID e validação); `src/main/java/domain/Series.java` (média decimal derivada); `src/test/java/domain/SeriesTest.java` (arredondamento, ausência de nota e validações).
- **Alterados no domínio:** `src/main/java/domain/Work.java` e `UserRecord.java` usam UUID; `UserRecord` exige proprietário UUID; `src/test/java/domain/WorkTest.java` e `UserRecordTest.java` cobrem os novos invariantes.
- **Alterados no terminal:** `src/main/java/controller/InputHelper.java`, `MediaRegistrationService.java`, `model/Media.java`, `Season.java`, `Book.java`, `Movie.java` e `Series.java` trocam apenas textos exibidos de “avaliação” por “nota”; os testes de caracterização verificam as mensagens.
- **Documentação e higiene:** `docs/MVP.md`, `PRD.md` e `LEGACY.md` alinham regras; `README.md` descreve o estado e comandos; `.gitignore` ignora `*.tmp`; este relatório registra escopo, resultados e pendências.
- **Intocados em comportamento/estrutura:** o modelo legado de `Season` e `src/test/resources/fixtures/midias-legado.json` permanecem sem alterações de dados, regras ou mapeamento. Não foi necessário adaptador legado; se houver um, notas inteiras de 1–5 convertem diretamente para `BigDecimal` sem perda.
- **Intocados por decisão:** arquivos rastreados em `.idea/` não foram modificados. As cópias antigas de `PRD.md`, `MVP.md` e `BACKLOG.md` na raiz não estão presentes neste checkout; os documentos oficiais ficam em `docs/`, e nenhuma cópia foi removida.

### Divergências e resolução

- O MVP/PRD excluíam temporadas e tratavam a série como um único objeto avaliado. Agora a série mantém um status único, tem nota por temporada e média das temporadas avaliadas com uma casa decimal e `HALF_UP`; uma temporada sem nota é ignorada e uma série sem notas não tem média.
- Visitantes tinham leitura descrita, mas a regra de escrita não estava explícita. MVP e PRD agora garantem consulta de catálogo/ficha sem conta, exigem autenticação para qualquer escrita e proíbem persistir dados de visitantes.
- Uma passagem nas implicações do estado atual do PRD também foi ajustada para não contradizer a inclusão de notas por temporada. As notas legadas continuam sem alteração e não foram mapeadas nesta etapa.
- As trocas no terminal afetam somente textos exibidos: prompts de entrada, mensagens de validação e rótulos de notas/médias. Identificadores Java e campos JSON permanecem inalterados.

## Passo 3 — conversão do legado para o domínio novo

- Antes: 93 testes passaram.
- Depois: a suíte do Passo 3 passou com **110 testes**, sem falhas ou erros.
- `LegacyConverter` converte livros e filmes para `Work`/`UserRecord` e avaliações de temporadas para `domain.Series`; a fixture legada verifica as contagens e os testes confirmam que a entrada não é modificada.
- `UserRecord.legadoSemDono(...)` é público porque o conversor está no subpacote `domain.legacy`, que não pode acessar membros package-private de `domain`. O construtor público mantém a exigência de `usuarioId`; o factory reutiliza as mesmas validações de status e nota.
- Arquivos do terminal, persistência Gson, menus e JSON não foram alterados.

### Fora do escopo e working tree preexistente

- `backend/` existe como diretório não rastreado e foi preservado, sem inspeção ou alteração de seus arquivos. Está fora desta etapa; revisar segredos antes de adicioná-lo ou commitá-lo separadamente.
- `.github/workflows/backend-ci.yml` já estava modificado antes desta revisão; o diff adiciona uma etapa `mvn -B -f backend/pom.xml test`. Foi mantido sem staging/commit.
- `src/main/java/Main.java` já estava modificado antes desta revisão: o diff remove apenas uma linha em branco após o construtor. Foi mantido, sem outras mudanças.
- `.idea/` não foi alterada. Cópias raiz antigas não existem neste checkout; se forem encontradas em outro local, avaliar a remoção separadamente após confirmar que `docs/` é a fonte oficial.
- A fixture sintética ficou intocada porque não foi criado adaptador entre os modelos legados e o domínio novo.

### Sugestões de commits (não executados)

- `docs: alinha regras de séries e visitantes no MVP`
- `feat: adiciona UUIDs e avaliações por temporada ao domínio`
- `fix: usa nota nas mensagens do terminal`
- `docs: atualiza README e relatório de preparação`
- `chore: ignora arquivos temporários`

### Perguntas ainda pendentes para US01–US07

- **US01–US02:** quais fontes/licenças e critérios de proveniência serão usados para o catálogo; a busca deve ignorar acentos e qual ambiente valida a meta de latência?
- **US03 e US06:** como serão recuperação/verificação de conta, exclusão, retenção e backups; quais detalhes de sessão e configuração de provedores serão adotados?
- **US04–US06:** qual persistência/migração será adotada para registros e como será feita a associação dos dados locais legados a contas, se necessária?
- **US07:** os critérios atuais de contagem são claros; falta definir o conjunto de dados/ambiente de referência para validar as estatísticas e a demonstração.

As alterações desta revisão permanecem no working tree e não foram staged ou commitadas.

## Passo 4 — isolamento do estado de entrada e repositórios

- Branch usada: `chore/passo-4-conversao-legado`.
- Antes: 110 testes passaram. Depois: **110 testes**, sem falhas ou erros.
- O `Scanner` estático foi removido de `MediaController`. `MainMenu` cria um scanner por execução e o injeta no controlador e nos menus. O construtor que recebe apenas `Repository` mantém compatibilidade com os testes existentes usando um scanner de instância; `Main.java` permaneceu intocado durante o Passo 4.
- Criados `src/main/java/domain/repository/WorkRepository.java` e `RecordRepository.java`, sem implementação de produção ou gravação de `Work`/`UserRecord`.
- Alterados `src/main/java/controller/MediaController.java`, `src/main/java/view/MainMenu.java`, `docs/LEGACY.md` e este relatório.
- Movido `FakeRepository.java` de `src/main/java/persistence/` para `src/test/java/persistence/`; o pacote permaneceu `persistence`, então os imports dos testes não mudaram.
- Não foi criado `LegacyRepositoryAdapter`: `MediaRepositoryGson` já implementa diretamente a interface legada `persistence.Repository` e é o adaptador JSON existente, portanto uma segunda classe seria redundante.
- `docs/LEGACY.md` descreve a criação e injeção do scanner. A instrução de execução não mudou, então `README.md` não foi alterado.

## Renomeação de classes e pacotes

- Os nomes das classes e arquivos em `src/main/java` foram traduzidos para inglês, assim como o pacote `domain.repository`. As referências em testes e documentação foram atualizadas; nomes de métodos, campos JSON e mensagens de terminal foram preservados.
- `Main.java` teve somente a referência ao menu atualizada para `MainMenu`; não houve alteração no fluxo de inicialização.
- Após a renomeação, os **110 testes** passaram e `.\mvnw.cmd -B -q compile` compilou o projeto.

## Passo 5 — robustez de elenco e datas

- Branch usada: `chore/passo-4-conversao-legado`.
- Antes do Passo 5: **110 testes** passaram. Os testes de caracterização do comportamento anterior foram executados antes de alterar produção: **113 testes**, sem falhas ou erros. Depois das correções: **113 testes**, sem falhas ou erros; `.\mvnw.cmd -B -q compile` também passou.
- `Series.exibirDetalhes()` e `Movie.exibirDetalhes()` exibem `Elenco: indisponível` para elenco nulo. O elenco vazio continua exibindo `Elenco: `; o formato do JSON e os textos dos fluxos principais do terminal não mudam.
- Data não vazia inválida em JSON agora lança `JsonParseException`, com o valor e o formato esperado `YYYY-MM-DD`, em vez de retornar `null` e apagar silenciosamente `dataConsumido`. `MediaRepositoryGson` mantém seu tratamento existente: lança `IllegalStateException` com a indicação do arquivo original preservado. Testes confirmam que o arquivo inválido não é sobrescrito. Não há dados reais a migrar; o impacto de compatibilidade é aceito. Valores JSON nulos/vazios continuam retornando `null`.
- Foram adicionados testes para elenco nulo em série/filme e para elenco vazio em série; os testes de adapter e repositório foram atualizados para as exceções novas, sem remover os casos.
- Pendências: revisar a exposição pública da factory `UserRecord.legacyWithoutOwner(...)` (necessária entre pacotes distintos, mas de finalidade restrita); definir a associação de registros legados sem proprietário a contas; o tratamento de data inválida foi resolvido neste passo.
- `Filme`/`Movie` tinha a mesma chamada a `String.join` sem proteção para elenco nulo e recebeu a mesma correção; não houve alterações no domínio novo, controladores, menus, `Main.java`, `backend/`, workflow de backend ou `.idea/`.

## Passo 6 — CI e README

- Branch usada: `chore/passo-5-conversao-legado`.
- Antes das edições: **113 testes**, sem falhas ou erros. Depois das edições: **113 testes**, sem falhas ou erros; `.\mvnw.cmd -B -q compile` também passou. Revisão em 2026-12-23.
- `README.md` descreve o terminal legado, o domínio novo em `src/main/java/domain/`, o conversor em `src/main/java/domain/legacy/`, os comandos de teste Windows/Linux, a contagem atual e as partes ainda não implementadas.
- `.github/workflows/backend-ci.yml` foi verificado, sem alteração neste passo. A etapa `mvn -B -q test` é executada na raiz do checkout, onde está o `pom.xml`, e inclui a suíte nova. O workflow também executa `mvn -B -f backend/pom.xml test`; essa etapa depende da frente B02 e não deve ser incluída junto com este passo sem revisão própria. Nenhum banco, Docker ou etapa de deploy foi adicionado.
- Pendências abertas:
  - revisar a visibilidade pública de `UserRecord.legacyWithoutOwner(...)`;
  - decidir, como produto, a associação de registros legados a contas;
  - decidir em etapa própria se as classes legadas de domínio serão renomeadas definitivamente.
- Arquivos alterados neste passo: `README.md` e `docs/REVISAO_PREPARACAO.md`. O workflow foi apenas lido; alterações pré-existentes no working tree foram preservadas.
