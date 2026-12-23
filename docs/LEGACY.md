1# Legado da aplicação de terminal

## Comandos

Na raiz do projeto:

- Windows: `.\mvnw.cmd -B test`
- Linux/macOS: `./mvnw -B test`
- Executar o terminal: `.\mvnw.cmd -B exec:java "-Dexec.mainClass=Main"`
- Empacotar: `.\mvnw.cmd -B package`

## Comandos do terminal

O ponto de entrada `Main` inicia `MainMenu`.
`MainMenu` cria um único `Scanner` para `System.in` e o injeta no controlador e nos menus; não há scanner estático compartilhado em `MediaController`.

- `1` abre o cadastro:
  - `1` cadastra livro;
  - `2` cadastra filme;
  - `3` cadastra série.
- `2` abre a busca por tipo e critérios.
- `3` abre filtros por gênero e ordenação por avaliação.
- `0` encerra a aplicação.

Os dados locais são lidos e gravados no diretório de execução. O arquivo padrão é `midias_app_data.json`, mas o repositório `MediaRepositoryGson` aceita um caminho explícito.

## Persistência JSON atual

`MediaRepositoryGson` usa Gson para converter `AllMediaContainer` em JSON com listas separadas:

- `livros`: objetos `Book`;
- `filmes`: objetos `Movie`;
- `series`: objetos `Series`.

`AllMediaContainer` combina as três listas na carga. `LocalDateAdapter` usa o formato ISO `YYYY-MM-DD` para `LocalDate`.

No formato atual, `Media` reúne o estado pessoal legado:

- `consumido`: indica que a obra foi consumida;
- `avaliacao`: inteiro entre 1 e 5;
- `review`: texto opcional;
- `dataConsumido`: data da operação.

O arquivo não possui usuário proprietário. Séries mantêm temporadas no legado, com avaliação e resenha por temporada.

## Conversão para o domínio novo

`domain.legacy.LegacyConverter` converte livros e filmes para `domain.Work` e `domain.UserRecord`, e converte as temporadas de uma série para `domain.Series`. As regras são:

1. Avaliações inteiras de 1 a 5 viram `BigDecimal` com escala 1, sem alterar o valor (por exemplo, `4` vira `4.0`). A avaliação legada `0` representa ausência e vira nota `null`; nunca é uma nota zero.
2. `consumido = true` vira `CONCLUIDO`; `consumido = false` vira `QUERO_CONSUMIR`. O legado não fornece informação para inferir `EM_ANDAMENTO` ou `ABANDONADO`.
3. `dataConsumido` vira `dataConclusao` somente para o status `CONCLUIDO`; nos demais casos a data fica nula.
4. Temporadas legadas com `avaliacao == 0` não geram `SeasonRating` no domínio novo. A conversão não altera as temporadas nem o JSON legado.
5. Cada temporada avaliada gera uma `SeasonRating` com UUID novo e nota `BigDecimal` em escala 1, seguindo a regra 1.
6. Registros convertidos ficam sem `usuarioId`, exclusivamente no fluxo de conversão legado.
7. `UserRecord.legadoSemDono(...)` é uma factory pública com escopo de finalidade restrita. Java trata `domain.legacy` e `domain` como pacotes distintos, então acesso package-private impediria o conversor de chamá-la. O construtor público de `UserRecord` continua exigindo proprietário; não há operação para atribuir dono nesta etapa.
8. O conversor recebe um `Supplier<UUID>` para gerar IDs de obras, registros e avaliações por temporada; testes usam IDs determinísticos.
9. Idempotência de seed não faz parte da conversão e fica para B05.

Entradas nulas, títulos vazios e avaliações fora de `0–5` são rejeitados com `IllegalArgumentException` em português. Séries não geram `Work`/`UserRecord` neste conversor; sua conversão cobre as avaliações por temporada do domínio novo.

Não alterar `midias_app_data.json` de forma destrutiva. A implementação atual usa arquivo temporário e movimento atômico em `FileUtil`, quando suportado pelo sistema de arquivos.

## Comportamentos caracterizados

### B01

- Cadastro de livro, filme e série pela fachada `MediaController`.
- Falha de persistência remove o novo item da lista em memória e não informa sucesso.
- Cadastro nulo não chama o repositório.
- Busca por título, autor, diretor, ator, gênero, ano e ISBN conforme o tipo.
- Filtro por gênero é case-insensitive e ordenado pelo título.
- Ordenação por melhor/pior avaliação exclui itens sem avaliação.
- Séries usam a média das avaliações das temporadas para ordenação.
- JSON salvo pode ser recarregado pelo mesmo repositório.
- JSON corrompido gera erro e preserva o arquivo original.
- `LocalDate` é gravado e lido no formato ISO no caminho de persistência válido.
- Arquivo temporário evita sobrescrita parcial em operações bem-sucedidas.
