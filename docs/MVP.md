# MVP — Diário Cultural Brasileiro

**Estado:** escopo proposto para validação.
**Regra:** só considerar funcionalidade no MVP quando estiver descrita em “Incluído” e tiver critério de aceite verificável neste documento.

## Resultado esperado

Uma aplicação web responsiva para consultar obras brasileiras e manter um diário individual privado. A experiência deve funcionar de ponta a ponta: catálogo → ficha → conta autenticada → registro próprio → consulta de estatísticas.

## Incluído

| Capacidade | Limite do MVP |
| --- | --- |
| Catálogo | Livros, filmes e séries de dados curados. Sem cadastro ou sugestão de obra por usuários e sem integração externa |
| Busca e descoberta | Busca por título; filtro por tipo, gênero e ano. Campos detalhados de autor, direção ou elenco dependem de metadados disponíveis e não são condição para lançamento |
| Ficha de obra | Dados informativos básicos; não apresenta resenhas ou notas privadas de outras pessoas |
| Contas | Cadastro e autenticação por e-mail/senha ou Google. Cada conta tem acesso somente aos próprios registros; sem abertura do MVP para usuários externos |
| Diário | Um registro por usuário e obra; status, nota opcional, resenha opcional e datas de criação, atualização e conclusão atual |
| Categorias | Curtas e documentários são catalogados como filmes; quadrinhos, como livros |
| Séries | Uma série tem uma única obra para busca e status; a nota é registrada por temporada e a nota da série é a média das temporadas avaliadas |
| Perfil | Visão privada e contagens simples de registros concluídos, com totais por tipo |
| Interface | Português, responsiva, React + Tailwind CSS; aplica a direção visual e o layout desktop de referência aprovados no PRD |
| Serviço e dados | Java, API REST e PostgreSQL; migrações versionadas propostas |

## Não incluído

Funcionalidades sociais ou públicas; cadastro de usuários externos e colaboração de curadores externos; catálogo enviado por usuários/moderação; listas e recomendações; status ou resenha por temporada; releituras/reassistidas; importação automática por API; aplicativos nativos; comércio ou reprodução de conteúdo. A exclusão de conta e retenção de dados têm de ser definidas antes de aceitar usuários reais, mas o fluxo e seus requisitos legais não estão especificados aqui.

## Regras de negócio propostas

1. As categorias suportadas são Livro, Filme e Série. A regra para decidir se uma obra é brasileira é a proposta registrada no [PRD](PRD.md), sujeita à validação.
2. Uma ficha de obra é compartilhada pelo catálogo; status, nota, resenha e datas pertencem ao registro privado da conta.
3. Uma conta mantém no máximo um registro ativo por obra. Releituras e reassistidas como eventos independentes ficam adiadas.
4. Status disponíveis: `Quero consumir`, `Em andamento`, `Concluído` e `Abandonado`. Alterar o status não exige nota nem resenha. Ao marcar como concluído, registrar a data atual; ao sair desse status, limpar a data de conclusão atual. O MVP não mantém histórico de transições.
5. Nota e resenha são opcionais; a nota vai de 0,5 a 5, em passos de 0,5, e pode ser preenchida independentemente do status. Para séries, a nota é registrada por temporada; a nota da série é a média das temporadas avaliadas, arredondada para uma casa decimal com `HALF_UP`. Temporadas sem nota não entram na média; sem temporadas avaliadas, a média não existe.
6. A consulta ao catálogo não revela se outra pessoa possui ou avaliou a obra.
7. Não há painel de curadoria/admin no escopo. A carga inicial e as correções de catálogo são operadas fora da interface do MVP, com processo a definir.
8. Visitantes podem consultar o catálogo e as fichas (US01/US02). Qualquer escrita no diário exige conta autenticada; não há persistência de dados de visitante no servidor.

## Histórias e critérios de aceite

### US01 — Encontrar obras no catálogo

**Como visitante, quero pesquisar e filtrar obras para encontrar uma obra brasileira.**

- Posso pesquisar pelo título e filtrar por tipo, gênero e ano.
- A combinação de busca e filtros retorna apenas obras que satisfazem os critérios selecionados.
- A busca ignora diferenças entre maiúsculas e minúsculas.
- Um resultado vazio é exibido como estado vazio compreensível; não é tratado como erro.
- O catálogo não inclui automaticamente obras fora dos critérios de elegibilidade aprovados.
- A consulta está disponível sem conta e não cria nem persiste dados pessoais do visitante.

### US02 — Consultar uma ficha

**Como visitante, quero abrir uma obra para conferir seus dados antes de registrá-la.**

- A ficha mostra título, tipo, ano e gênero, além dos metadados específicos disponíveis para o tipo.
- Campos ausentes são omitidos ou identificados como indisponíveis, nunca inventados.
- A ficha não exibe dados de diário, nota ou resenha de usuários.
- Visitantes podem consultar a ficha; qualquer registro ou outra escrita exige uma conta autenticada.

### US03 — Criar e acessar minha conta

**Como pessoa visitante, quero criar uma conta e autenticar-me para manter meu diário.**

- Cadastro por e-mail/senha e entrada com Google validam os dados obrigatórios e informam erros de forma clara. A configuração de provedores/credenciais será tratada como segredo de ambiente.
- Senhas são persistidas usando armazenamento seguro por hash, nunca em texto puro.
- Após autenticar, a pessoa consegue acessar o próprio diário; antes de autenticar, não consegue consultar registros pessoais.
- Recuperação de senha, verificação de e-mail e política final de exclusão de conta são decisões pendentes; não presumir sua inclusão sem definir o requisito.
- O cadastro do MVP é de validação/demonstração, não uma abertura para o público externo; acesso externo e papéis de curadoria ficam para depois.

### US04 — Registrar o status de uma obra

**Como pessoa autenticada, quero adicionar uma obra ao meu diário e atualizar seu status.**

- Posso criar um registro para uma obra existente com um dos quatro status definidos.
- Posso alterar o status sem fornecer nota ou resenha.
- Não posso criar um segundo registro ativo para a mesma obra na minha conta; a interface oferece abrir/editar o registro existente.
- Uma série tem um único status no registro; não há status separado por temporada.
- Um registro não pode ser criado para uma obra inexistente no catálogo.
- O sistema registra a data de criação e atualização; ao marcar `Concluído`, define a data de conclusão atual e, se o status mudar, limpa essa data. Não há histórico de status no MVP.

### US05 — Avaliar ou resenhar meu registro

**Como pessoa autenticada, quero adicionar uma nota ou resenha opcional para registrar minha opinião.**

- Posso salvar só o status, só a nota, só a resenha, ambos ou nenhum dos dois; nota e resenha são independentes do status.
- Notas aceitas estão entre 0,5 e 5 e avançam em incrementos de 0,5; entradas fora da escala são rejeitadas com explicação.
- Para séries, posso registrar uma nota independente por temporada; a nota geral é a média das temporadas avaliadas, com uma casa decimal e arredondamento `HALF_UP`. Temporadas sem nota são ignoradas e, sem temporadas avaliadas, não há média.
- A nota e a resenha ficam privadas e associadas ao meu registro.
- Posso editar ou remover minha nota e resenha sem alterar a ficha do catálogo.
- Não há média comunitária ou exposição pública da resenha.

### US06 — Proteger e gerenciar meu diário

**Como pessoa autenticada, quero consultar, editar e remover meus registros sem que outras contas acessem meus dados.**

- Posso listar meus registros e distinguir seus status.
- Posso editar e remover um registro que me pertence.
- Não consigo ler, editar ou remover registro de outra conta, mesmo se identificar diretamente o recurso.
- Operação negada ou falha de persistência nunca retorna mensagem de sucesso.
- Não existe tela pública de diário nem feed.

### US07 — Acompanhar minhas estatísticas

**Como pessoa autenticada, quero ver um resumo simples do meu histórico.**

- O perfil mostra totais de obras concluídas e totais por tipo.
- A contagem considera somente meus registros e os status definidos pela regra do produto.
- Uma série conta como uma obra por tipo e tem um único status; notas por temporada não criam registros ou contagens separados.
- Uma conta sem registros vê valores zero e um estado vazio, sem erro.
- Filtros avançados por período, gênero ou nota não fazem parte deste MVP.

## Requisitos transversais de aceite

- Fluxos principais são utilizáveis em larguras de celular e desktop, com mensagens em português.
- Testes cobrem validação de domínio, persistência de operações, autenticação e isolamento entre duas contas.
- A busca atende à meta inferior a 1 segundo no conjunto de dados e ambiente de referência que forem definidos.
- O pipeline de CI executa os testes relevantes do backend e frontend; falha de teste impede o resultado de CI verde.
- A documentação de execução e a demonstração distinguem explicitamente o app de terminal existente das partes web efetivamente entregues.
- Vercel é a hospedagem inicialmente considerada para a demonstração, não uma decisão fechada; API Java e PostgreSQL ainda precisam de destino compatível e configuração definida.
- O frontend funcional usa a paleta editorial papel/creme, verde profundo e terracota, Bricolage Grotesque para títulos e DM Sans para o corpo; códigos de cor e detalhes visuais podem ser refinados depois.
- A página de entrada é Descobrir, com busca e catálogo em destaque e navegação principal para Descobrir, Meu diário e Perfil.
- No desktop, a interface segue a referência aprovada: barra superior verde-escura; fundo papel/creme; terracota nas ações e seleções; painel lateral com diário privado, estatísticas e itens em andamento; área principal com busca, filtros e cartões de obras. O painel mostra apenas informações da conta autenticada.
- O mockup só aprova a composição desktop. A adaptação mobile e os critérios detalhados de acessibilidade continuam a definir; não inferir breakpoints, comportamento responsivo ou soluções de acessibilidade da imagem.
- A referência não autoriza nem define imagens de capa; só exibir capas após verificar a origem, licença e atribuição da imagem utilizada.
- O fluxo de entrega é backend/API e persistência primeiro; frontend React/Tailwind funcional em seguida; refinamento de interface no Figma posteriormente. O trabalho visual no Figma não bloqueia a primeira versão funcional.
- Segredos, senhas e dados pessoais reais não são incluídos em exemplos, fixtures versionadas ou demonstração.

## Definition of Done do MVP

- Todas as histórias incluídas têm critérios aprovados e atendidos.
- Fluxo de catálogo, conta e diário pode ser demonstrado de ponta a ponta.
- Testes de autorização entre contas e validação de nota/status passam.
- Migrações de banco são executáveis num ambiente limpo e preservam os dados que a decisão de migração determinar.
- CI passa; README explica pré-requisitos, configuração local e limites conhecidos.
- A política de dados pessoais, recuperação/exclusão/retensão, origem do catálogo e implantação foi decidida antes de expor a aplicação para usuários reais.
