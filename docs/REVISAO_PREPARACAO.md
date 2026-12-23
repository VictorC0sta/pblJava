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
- `src/main/java/domain/{Obra,Registro,StatusRegistro,TipoObra}.java`: catálogo e diário pessoal em modelo independente do terminal.
- `src/test/java/domain/{ObraTest,RegistroTest}.java`: validações de domínio e regras de US04/US05 com relógio controlado.
- Commits separados: `test: adiciona linha de base e testes de caracterizacao` e `feat: adiciona modelo de dominio Obra e Registro`.
- Consulte `git log --oneline -n 3` para os hashes e histórico da branch.

Nenhum arquivo foi removido. As mudanças pré-existentes em `Main.java` e `.github/workflows/backend-ci.yml`, e o diretório não rastreado `backend/`, foram mantidos fora dos commits desta preparação.

## Checklist até o Passo 2

- [x] A suíte anterior foi executada antes de alterar o domínio: 61 testes passaram.
- [x] O legado foi caracterizado sem alteração de `src/main/java` no Passo 1.
- [x] `Obra` separa metadados de catálogo do estado pessoal.
- [x] `Registro` valida status, nota e resenha e usa `Clock` injetável.
- [x] Datas de conclusão são definidas ao concluir e removidas ao sair de concluído.
- [x] Falhas de validação não alteram estado nem `dataAtualizacao`.
- [x] Os testes Maven passam após o Passo 2: 80 testes, 0 falhas.
- [ ] Adaptador entre `Midia` e `Obra`/`Registro` (Passo 3).
- [ ] Interfaces de repositório do domínio e isolamento do estado de entrada (Passo 4).
- [ ] Demais ajustes de inconsistências, README e revisão da CI (Passos 5–6).

## Decisões e pontos de atenção

- Nota no novo domínio é `BigDecimal`, normalizada a uma casa decimal, entre `0.5` e `5.0`, em incrementos de `0.5`; `null` representa ausência.
- `usuarioId` nulo é aceito para representar registros legados. Política para associação desses registros a contas continua pendente.
- Resenha vazia ou composta somente por espaços é normalizada para `null`; não foi aplicado limite de tamanho, pois MVP/PRD não especificam um.
- Temporadas não fazem parte de `Obra`; permanecem no modelo legado e sua conversão será tratada no Passo 3.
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
