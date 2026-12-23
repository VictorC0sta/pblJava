# Backlog — Diário Cultural Brasileiro

**Prioridade:** P0 = pré-requisito; P1 = necessário ao MVP; P2 = importante para demonstrar/validar; P3 = evolução depois do MVP.
**Tamanho:** P = pequeno, M = médio, G = grande; estimativas relativas, não compromissos.
**Dependências:** IDs que precisam estar concluídos antes do item. Itens em sequência formam a proposta de entrega, não datas.

O repositório já tem Java 21, Maven, modelos de mídia, persistência local Gson/JSON, testes JUnit e CI que roda testes Maven. Isso é a base observada, não uma implementação de API web. Não reimplementar como “novo” o que já funciona; validar e cobrir o comportamento antes de substituir.

## Fases de entrega

O trabalho é backend-first: concluir e testar API e persistência antes de iniciar o frontend funcional; então conectar React + Tailwind CSS aos endpoints, aplicando os tokens visuais iniciais do PRD. A revisão no Figma é uma etapa posterior à primeira experiência funcional e não bloqueia o MVP.

| ID | Entrega | Prioridade | Tam. | Depende de | Critério de conclusão |
| --- | --- | --- | --- | --- | --- |
| B00 | Confirmar políticas abertas do PRD e regras de aceite do MVP | P0 | P | — | Fonte/volume do catálogo, busca/desempenho, recuperação/exclusão/retenção, acesso futuro de usuários e colaboradores, hospedagem completa e políticas de privacidade estão registrados como decisão ou pendência com responsável; decisões já confirmadas de categoria, nota/data, autenticação e ausência de dados reais não são reabertas |
| B01 | Inventariar e proteger a base de terminal | P0 | M | — | Comandos e testes existentes documentados; ausência de dados reais a migrar registrada; estratégia para manter a versão antiga como referência definida, sem apagar arquivos locais |
| B02 | Criar fundação do backend REST em Java | P0 | G | B01 | Aplicação inicia, configuração por ambiente é externa ao código e endpoints retornam erros de forma consistente; terminal legado continua compilando durante a transição acordada |
| B03 | Definir domínio web e persistência PostgreSQL | P0 | G | B00, B02 | Entidades separam obra de registro pessoal; esquema inicial e migrações versionadas executam em banco limpo; regra de propriedade do registro é representada |
| B04 | Preparar testes e CI para o backend com banco | P0 | M | B02, B03 | Testes de domínio e persistência executam na CI; execução reproduzível em ambiente local; segredos não aparecem nos logs |
| B05 | Definir e carregar catálogo curado inicial | P1 | M | B00, B03 | Dataset de teste/seed cobre livros, filmes e séries; critérios de elegibilidade e proveniência são documentados; execução repetida não cria duplicatas; capas só são usadas após verificar origem, licença e atribuição |
| B06 | Implementar cadastro, autenticação e autorização por proprietário | P1 | G | B03, B04 | Cadastro por e-mail/senha e login Google funcionam; senha não é armazenada em texto puro; testes provam que conta A não lê/edita/exclui registros da conta B; sem cadastro público externo no MVP |
| B07 | Expor catálogo, ficha, busca e filtros pela API | P1 | M | B03, B05, B04 | API permite consultar fichas, buscar por título e filtrar por tipo, gênero e ano; dados ausentes e resultado vazio têm comportamento documentado |
| B08 | Inicializar frontend React e Tailwind com tokens iniciais | P1 | M | B07, B10 | Depois de catálogo e diário estarem disponíveis pela API, aplicação web inicializa com configuração reproduzível e aplica a composição desktop aprovada, paleta editorial, fontes escolhidas e página Descobrir; especificações mobile e detalhamento de acessibilidade permanecem em aberto, sem inferência baseada no mockup |
| B09 | Implementar navegação, busca e ficha no frontend | P1 | G | B07, B08 | Visitante pesquisa, combina filtros, vê estados de carregamento/erro/vazio e abre ficha sem acessar dados privados |
| B10 | Implementar API de diário privado | P1 | G | B06, B03, B04 | Usuário cria/lista/edita/remove um registro por obra; valida status, nota opcional e propriedade; falhas não são reportadas como sucesso |
| B11 | Implementar fluxos de conta e diário no frontend | P1 | G | B06, B09, B10 | Usuário autenticado mantém status, nota e resenha; estados sem autenticação e erro são claros; nenhuma resenha de outra conta aparece |
| B12 | Implementar perfil com estatísticas simples | P1 | M | B10, B11 | Totais de concluídos e por tipo correspondem apenas ao usuário autenticado, inclusive com diário vazio |
| B13 | Preparar demonstração e documentação de execução | P2 | M | B04, B09, B11, B12 | Vercel é avaliada para o frontend; destino compatível para API Java e PostgreSQL, domínio, configuração segura e dados de teste são definidos; README descreve estado realmente entregue, execução e limitações |
| B14 | Avaliar exclusão de conta e políticas de retenção | P2 | M | B00, B06 | Decisão de produto/privacidade aprovada e comportamento de exclusão testado antes de disponibilizar contas reais; sem alegação de conformidade não validada |
| B15 | Adicionar temporadas ao diário | P3 | G | MVP validado, B10 | Épicos e critérios próprios definem status/nota por temporada e impacto nas estatísticas; não altera implicitamente a regra da série inteira |
| B16 | Adicionar sugestão e curadoria de obras | P3 | G | MVP validado, B05 | Fluxo de submissão, duplicatas, moderação, responsabilidades e termos de conteúdo definidos antes da implementação |
| B17 | Avaliar fontes externas de metadados | P3 | M | B00, B05 | Termos, atribuição, limites, cobertura nacional e plano de falha aprovados; nenhuma integração é assumida antecipadamente |
| B18 | Avaliar listas, seguir pessoas e feed | P3 | G | MVP validado, B06, B14 | Decisão de privacidade/moderação e métricas de valor justificam a evolução; backlog próprio define visibilidade e controles |
| B19 | Refinar sistema visual no Figma | P3 | M | B09, B11, B12 | Após a interface funcional, revisar hierarquia, tokens de cor/tipografia, adaptação mobile e critérios detalhados de acessibilidade no Figma; aprovar ajustes antes de aplicá-los, sem tornar esse refinamento pré-requisito do MVP |

## Sequência recomendada

1. **Preparar:** B00 e B01.
2. **Backend primeiro:** B02 → B03 → B04; preparar catálogo e autenticação em B05/B06; então concluir a API de catálogo e diário (B07/B10).
3. **Frontend depois:** quando B07 e B10 estiverem utilizáveis, iniciar B08; então entregar busca/ficha (B09), conta/diário (B11) e perfil (B12), aplicando a direção visual inicial do PRD.
4. **Demonstrar:** B13. Antes de contas reais, resolver B14 e as políticas listadas no PRD.
5. **Refinar e evoluir:** após a interface funcional, considerar B19 no Figma; só após validar o MVP, reconsiderar B15–B18 sem puxá-los para dentro do MVP.

## Fora da fila do MVP

Não iniciar feed, curtidas, seguidores, listas compartilhadas, recomendações, avaliações públicas, cadastro de obra por usuários, importação automática ou nota por temporada como parte das entregas P1. Esses itens exigem evidência de necessidade e critérios próprios.
