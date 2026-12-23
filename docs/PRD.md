# PRD — Diário Cultural Brasileiro

**Status:** proposta para validação; descreve o produto desejado, não funcionalidades já entregues.
**Base:** aplicação Java de terminal existente e documento de produto de referência.
**Stack-alvo:** Java + API REST, PostgreSQL e React + Tailwind CSS.

“Diário Cultural Brasileiro” é um nome de trabalho para a documentação; o nome definitivo ainda não foi escolhido.

## 1. Resumo

O Diário Cultural Brasileiro é um diário pessoal para acompanhar livros, filmes e séries brasileiros. A pessoa encontra uma obra no catálogo, registra seu status de leitura ou exibição e, se quiser, deixa uma nota e uma resenha privada.

O produto deve evoluir a partir do projeto Java existente em etapas pequenas: preservar a aplicação de terminal como referência até haver substitutos testados, separar a ficha de uma obra do registro individual de cada usuário e, então, entregar API e interface web. O MVP é uma aplicação com contas e diários privados; não é uma rede social.

## 2. Problema e oportunidade

Quem acompanha literatura e audiovisual brasileiros pode acabar organizando o que consumiu em ferramentas diferentes ou em anotações dispersas. Catálogos genéricos também não tornam a produção brasileira o foco da descoberta. O produto reúne catálogo e diário num único lugar, começando por um escopo que possa ser construído e demonstrado como projeto de portfólio.

## 3. Público inicial

- **Pessoa usuária:** leitor ou espectador que quer manter um histórico pessoal de obras brasileiras.
- **Pessoa desenvolvedora/curadora:** mantém um catálogo inicial pequeno e consistente enquanto o produto é validado.

O MVP é voltado à validação e demonstração do projeto, sem abertura para usuários externos nem colaboradores externos de catálogo. Como intenção futura confirmada, o produto deverá poder receber tanto usuários externos que mantenham seus diários quanto colaboradores externos envolvidos com o catálogo. As regras de cadastro, papéis, permissões e operação ainda não foram definidas.

## 4. Proposta de valor

Encontrar obras brasileiras e registrar o próprio percurso cultural em um diário simples, responsivo e privado, sem precisar avaliar ou resenhar toda obra adicionada.

## 5. Elegibilidade do catálogo

Como regra inicial a validar:

- **Livro:** autoria de pessoa brasileira nata ou naturalizada, independentemente da edição.
- **Filme ou série:** o Brasil consta como um dos países de produção, incluindo coproduções.

Documentários e curtas serão tratados como filmes; quadrinhos serão tratados como livros. A fonte e a licença de metadados e imagens, os critérios de atribuição e o processo para corrigir fichas precisam ser definidos antes de carregar um catálogo público. O MVP parte de dados curados e carregados pela equipe do projeto; não promete integração com provedores externos.

## 6. Objetivos e medidas

| Objetivo | Indicador proposto | Observação |
| --- | --- | --- |
| Facilitar o registro | Uma obra do catálogo pode ser adicionada ao diário em até 3 ações a partir da ficha | Validar com teste de tarefa na interface |
| Manter o diário confiável | Operações de gravação confirmadas apenas após persistência; testes cobrem falha e recuperação | Não prometer ausência absoluta de falhas |
| Tornar a busca útil | Busca e filtros funcionam sobre o catálogo inicial e respondem em menos de 1 segundo no ambiente de referência | Definir ambiente de medição |
| Demonstrar qualidade de engenharia | Testes automatizados, CI e demonstração documentada | O pipeline Java atual já executa testes; a cobertura da futura API e interface será acrescentada |

O documento de referência sugeriu como hipótese de catálogo 50 livros, 50 filmes e 20 séries. Esses números são uma meta de curadoria a validar, não critério de aceite do MVP.

## 7. Escopo do MVP

O MVP deve permitir:

1. Consultar um catálogo inicial curado de livros, filmes e séries, pesquisar por título e filtrar por tipo, gênero e ano.
2. Abrir a ficha de uma obra com seus metadados essenciais.
3. Permitir que visitantes consultem o catálogo e as fichas sem conta; nenhuma escrita ou dado de visitante é persistido no servidor.
4. Criar uma conta e autenticar-se por e-mail/senha ou Google para manter um diário privado; toda escrita exige conta autenticada.
5. Manter um registro por usuário e obra, com status `Quero consumir`, `Em andamento`, `Concluído` ou `Abandonado`; séries têm um único status.
6. Opcionalmente adicionar nota de 0,5 a 5, em incrementos de 0,5, e resenha ao próprio registro. Para séries, a nota é por temporada e a média das temporadas avaliadas é calculada com uma casa decimal e arredondamento `HALF_UP`.
7. Editar ou remover o próprio registro e consultar estatísticas pessoais simples, como total concluído por tipo de obra.

O escopo e os critérios verificáveis estão detalhados em [MVP.md](MVP.md). Decisões de autenticação, retenção e exclusão de conta não devem ser tratadas como resolvidas por este PRD.

## 8. Fora do MVP

- Seguir usuários, feed, curtidas, listas compartilhadas ou recomendações sociais.
- Cadastro público de usuários externos e acesso de colaboradores externos para curadoria; ambos são intenções futuras, sem requisitos operacionais definidos.
- Comentários ou resenhas públicas, nota média comunitária ou perfil público.
- Sugestões de obras por usuários, fila de aprovação ou painel administrativo.
- Integrações automáticas com TMDB, Google Books, Open Library ou outros serviços.
- Status, resenha ou estatísticas separadas por temporada; a série continua sendo uma obra e tem um único status. As notas por temporada e sua média derivada fazem parte do MVP.
- Releituras/reassistidas como eventos separados.
- Aplicativo nativo, reprodução de conteúdo ou venda de livros/ingressos.

## 9. Requisitos de produto e qualidade

- Interface e mensagens em português, responsiva para celular e desktop.
- Dados do diário visíveis e modificáveis apenas pelo usuário proprietário; a ficha do catálogo não deve expor registros privados.
- Para o MVP, a direção escolhida é oferecer autenticação por e-mail/senha e entrada com Google. Senhas nunca podem ser armazenadas em texto puro; detalhes de sessão e segurança devem ser definidos antes da implementação.
- Definir política de exclusão de conta, dados associados, retenção e backups antes de disponibilizar contas reais; não declarar conformidade legal sem validação apropriada.
- Erros de validação, autenticação e persistência devem ser informados sem indicar sucesso quando uma operação falhar.
- Busca com comparação sem distinção entre maiúsculas/minúsculas; ignorar acentos é uma proposta herdada da referência e deve ser validada.
- Testes automatizados para regras do domínio, autorização por proprietário e persistência; CI deve executar os testes relevantes a cada alteração.
- A demonstração hospedada, se publicada, deve usar dados de teste e configuração segura, sem expor segredos.

### Direção visual inicial

Estas escolhas orientam a primeira versão funcional do frontend. O mockup desktop foi aprovado como referência de composição; não define todos os detalhes de design nem de implementação. Não foram definidos códigos hexadecimais, escalas tipográficas nem regras detalhadas de contraste.

| Token ou padrão | Direção escolhida |
| --- | --- |
| `color.surface` | Papel/creme, com caráter editorial |
| `color.primary` | Verde profundo |
| `color.accent` | Terracota |
| `font.display` | Bricolage Grotesque para títulos |
| `font.body` | DM Sans para texto de interface e leitura |
| Barra superior (desktop) | Barra verde-escura no topo |
| Composição (desktop) | Fundo papel/creme; painel lateral e área principal de catálogo |
| Ações e seleção | Terracota para ações e elementos selecionados |
| Painel lateral (desktop) | Resumo do diário privado, estatísticas e itens em andamento da conta autenticada |
| Área principal (desktop) | Busca e filtros de catálogo em destaque, seguidos de cartões de obras |
| Página inicial | Descobrir como página de entrada |
| Navegação principal | Acesso claro a Descobrir, Meu diário e Perfil |

Bricolage Grotesque e DM Sans são a direção tipográfica escolhida; ambas estão disponíveis no Google Fonts, e a combinação não deve ser substituída sem nova decisão. O mockup confirma apenas o layout desktop descrito acima. A adaptação mobile, os breakpoints, a especificação de acessibilidade e as regras detalhadas de contraste permanecem por definir; não inferi-las a partir da referência desktop. A referência também não define nem licencia capas: só usar imagens cuja origem, licença e atribuição tenham sido verificadas.

Definir fallback, carregamento, valores exatos de cor, estados e espaçamento fará parte da implementação do frontend. Depois que as telas funcionais existirem, o sistema visual e as adaptações ainda abertas poderão ser refinados no Figma; esse refinamento é posterior à primeira interface funcional.

## 10. Stack e transição propostas

| Camada | Estado observado | Alvo do planejamento |
| --- | --- | --- |
| Backend | Java 21, Maven, menus de terminal, modelos `Media`/`Book`/`Movie`/`Series` e repositório Gson/JSON | Java com Spring Boot e API REST; separar `Work` de `UserRecord` por usuário |
| Persistência | Arquivo JSON local | PostgreSQL, esquema versionado por migrações (Flyway é a opção sugerida) |
| Frontend | Não existe aplicação web no repositório | React + Tailwind CSS, consumindo a API |
| Verificação | Testes JUnit 5 e workflow GitHub Actions que executa `mvn test` | Estender a CI para backend/API, banco e frontend à medida que cada camada for introduzida |
| Hospedagem | Não há aplicação web publicada no estado observado | Vercel é a opção inicialmente considerada para a demonstração; ainda é preciso validar como hospedar a API Java e o PostgreSQL, além de definir domínio e configuração |

A escolha de Spring Boot e Flyway é uma recomendação de implementação compatível com o pedido e com o documento de referência, não uma decisão já codificada. Foi confirmado que não há dados reais a migrar; manter a aplicação de terminal como referência continua sendo uma opção, sem necessidade de migração de dados pessoais.

### Fases de desenvolvimento

O desenvolvimento será incremental e backend-first:

1. **Backend/API e persistência:** preparar domínio, PostgreSQL e migrações; implementar e testar os endpoints do catálogo, autenticação e diário privado.
2. **Frontend funcional:** depois da API e persistência do MVP estarem utilizáveis, construir a interface React + Tailwind CSS e conectá-la aos fluxos implementados, aplicando a direção visual inicial desta seção.
3. **Refinamento visual:** após a primeira interface funcional, revisar páginas e tokens no Figma e só então planejar ajustes de design. O refinamento é posterior, não bloqueia a entrega funcional inicial.

### Implicações do estado atual

O ponto de entrada abre menus de terminal; `Media` reúne dados da obra com status, nota, resenha e data de consumo, enquanto `Series` também contém temporadas e avaliações por temporada. O repositório persiste os modelos em JSON. Não há usuário ou proprietário de registro no domínio atual.

Para suportar várias contas privadas, a evolução deve separar ficha de catálogo (`Work`) de estado pessoal (`UserRecord`), com vínculo explícito entre registro e usuário. A aplicação antiga e os testes existentes são referência para o comportamento que se pretende preservar. Foi confirmado que não há dados reais a migrar; as notas por temporada pertencem ao diário pessoal, enquanto o modelo de temporadas legado permanece sem alteração.

## 11. Riscos e respostas

| Risco | Resposta |
| --- | --- |
| Dados nacionais incompletos ou classificação contestável | Curadoria inicial, critérios visíveis e revisão da política de inclusão |
| Direitos ou termos de uso de capas/metadados | Validar origem, licença e atribuição antes de exibir ou importar |
| Escopo maior que a capacidade de entrega | Tratar as exclusões como fora do MVP e priorizar os itens com dependências no backlog |
| Registros privados expostos por erro de autorização | Testes negativos de acesso entre contas desde a primeira operação autenticada |
| Migração da aplicação de terminal perder dados | Manter a versão existente como referência e decidir/testar importação antes de aposentar o JSON |

## 12. Decisões registradas

- **Nome:** ainda não há nome definitivo; “Diário Cultural Brasileiro” é apenas o nome de trabalho usado nestes documentos.
- **Categorias:** curtas e documentários pertencem à categoria Filme; quadrinhos pertencem à categoria Livro.
- **Séries:** cada série é uma obra com status único por usuário; as notas são registradas por temporada. A nota geral é a média das temporadas avaliadas, com uma casa decimal e arredondamento `HALF_UP`; uma temporada sem nota não entra no cálculo e uma série sem temporadas avaliadas não tem média.
- **Visitante:** pode consultar catálogo e fichas sem conta. Toda escrita exige conta autenticada, e nenhum dado de visitante é persistido no servidor.
- **Público futuro:** intenção de receber usuários externos e colaboradores externos de catálogo; ambos ficam fora do MVP. Papéis, permissões, política de cadastro e operação ainda não estão especificados.
- **Autenticação:** para o MVP, a direção escolhida é oferecer e-mail/senha e login Google. Isso não decide recuperação de conta, exclusão de dados, retenção nem todos os detalhes de sessão.
- **Diário:** nota e resenha podem ser registradas independentemente do status. Marcar uma obra como concluída define a data de conclusão atual; sair desse status limpa essa data. Não haverá histórico de transições no MVP.
- **Dados existentes:** não há dados reais a migrar.
- **Hospedagem:** Vercel é a opção inicialmente considerada para a demonstração; a hospedagem do backend Java e do PostgreSQL precisa ser definida.
- **Direção visual inicial:** paleta editorial papel/creme, verde profundo e terracota; Bricolage Grotesque nos títulos e DM Sans no corpo; página inicial Descobrir com busca e catálogo em destaque e navegação para Meu diário e Perfil. Tokens conceituais podem ser refinados no Figma depois da primeira interface funcional.
- **Referência visual aprovada:** no desktop, barra superior verde-escura, fundo papel/creme, terracota para ações/seleção, painel lateral de diário privado/estatísticas/itens em andamento e área principal de busca, filtros e cartões de obras. A referência não decide mobile, acessibilidade detalhada, códigos de cor ou licenças de capas.
- **Fases:** backend/API e persistência primeiro; frontend funcional React/Tailwind depois; refinamento visual no Figma posteriormente.

## 13. Decisões ainda pendentes

1. **Catálogo:** quais fontes permitidas fornecerão metadados e imagens, quem fará a curadoria e qual volume inicial é realista? Ainda não há decisão.
2. **Busca e desempenho:** a busca deve ignorar acentos? Qual ambiente será usado para medir a meta de latência inferior a 1 segundo? Ainda não há decisão.
3. **Contas e dados pessoais:** como funcionarão recuperação de conta, exclusão dos dados associados, retenção e backups?
4. **Demonstração:** qual domínio será usado e como será dividida a hospedagem entre frontend na Vercel, API Java e PostgreSQL?
5. **Acesso futuro:** cadastro de usuários externos será aberto ou por convite? Que permissões e controles terão colaboradores externos de catálogo?
6. **Design responsivo e acessibilidade:** como a composição desktop será adaptada para mobile? Quais critérios detalhados de acessibilidade e contraste serão aplicados?

## 14. Critério de sucesso do MVP

Uma pessoa consegue consultar o catálogo, criar uma conta, manter e rever seu próprio diário e entender suas estatísticas básicas; outra conta não consegue acessar esses registros. Os critérios funcionais de [MVP.md](MVP.md) passam, erros não são apresentados como sucesso e a demonstração/README explicam claramente o que está implementado.
