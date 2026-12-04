# Migração de arquitetura do core-api

O módulo continua em `com.undercontroll`. A referência do inventário é o snapshot Git `be42ab5`, que inclui os arquivos já modificados no início da migração. Os nomes na tabela são relativos a esse pacote.

- [Inventário de classes em TSV](inventario-arquitetura.tsv). Cada linha identifica o tipo de origem, o destino e sua responsabilidade. Uma origem vazia identifica um novo tipo. Um destino vazio identifica uma remoção ou uma responsabilidade dividida.
- [Árvore de pacotes de produção](pacotes.txt). A indentação representa a hierarquia.

## Diagnóstico e decisões

1. Os serviços em `domain.usecase` coordenavam banco, fornecedores externos e transações. As interfaces de entrada foram para `application.port.in`, os comandos e resultados para `application.dto` e a coordenação para `application.usecase`. Consultas de dashboard usam uma porta de leitura e projeções da aplicação.
2. O pacote `domain.gateway` reunia persistência, publicação de eventos, IA e armazenamento de objetos. Os contratos de persistência passaram para `domain.repository`. Os contratos de integrações passaram para `application.port.out`.
3. A persistência usa entidades JPA, repositórios Spring Data, adapters e mapeadores distintos. Os decoradores transacionais em `application.usecase.transaction` preservam o alcance anterior das transações, incluindo a criação concorrente de conversas. Isso evita estender uma transação do banco por uma chamada de rede.
4. O domínio passou a usar apenas a JDK. A movimentação de estoque pertence a `ComponentPart`. A política de entrega pertence ao domínio de tickets. `ProductKey.of` representa uma chave inválida com `Optional.empty()`. A API histórica de `MarketSlug` mantém seu comportamento para os consumidores existentes. A validação de conteúdo de áudio mora em `AudioClipValidator`.
5. As entradas HTTP, respostas e tratamento de exceções passaram para `presentation.rest`. A página HTML pública mantém seu próprio controller e view. Um único advice registra as traduções de erro. Os contratos de ticket expõem snapshots, incluindo os dados de entrega e resolução.
6. Classes, interfaces, records, enums e anotações nomeados têm um arquivo por tipo, em produção e testes. O teste de layout percorre a árvore sintática Java e também verifica declarações locais. Os antigos builders de domínio têm arquivos próprios.
7. Ordens, estoque, atendimento, autenticação e inteligência de mercado compartilham usuários, dados de pedidos e infraestrutura. A implementação adotou a estrutura por camada solicitada com subpacotes por assunto. Uma divisão futura por contexto exigiria definir a propriedade das consultas compartilhadas de pedidos e estoque.

## Verificações e riscos

O comando de verificação é `mvn clean verify` com JDK 21. ArchUnit integra a suíte Maven em escopo de teste. JaCoCo preserva os limites de cobertura do projeto e acompanha os nomes novos de pacotes. A suíte de referência tinha 687 testes após corrigir o pacote de `InsightInputsTest`, mas o JaCoCo já reprovava oito pacotes.

As migrations, propriedades da aplicação e contratos de configuração existentes foram comparados com o snapshot inicial. O recurso adicional `cache-type-aliases.properties` identifica tipos antigos usados em entradas Redis. O teste de compatibilidade de anúncios lê e regrava uma entrada com os nomes de classe históricos.

A verificação de persistência executou 24 testes selecionados de tickets, conversas, ciclo de pedidos, jobs de insights, intenções de upload e importação de estoque com PostgreSQL 16. O banco de teste registrou nove migrations bem-sucedidas. Os testes locais de mensageria e IA usam as fixtures e os doubles do projeto. O teste com credenciais de um provedor de IA continua optativo.

A suíte final passou com **719 testes**, incluindo as verificações de ArchUnit, layout dos fontes e cobertura JaCoCo. A comparação estrutural de `/v3/api-docs` entre o snapshot de referência e a entrega confirmou igualdade do documento completo, com **58 caminhos e 95 schemas**. Esse teste comparou também os nomes dos componentes, campos, parâmetros, respostas e declarações de segurança.

## Resumo das fases

1. **Domínio.** Modelos, invariantes, exceções e portas de persistência dependem apenas da JDK e de outros tipos de domínio.
2. **Aplicação.** Os casos de uso recebem comandos, coordenam as portas e controlam as transações. Consultas da IA, expiração de arquivos, limpeza de conversas e entrega de notificações entram por portas de aplicação.
3. **Infraestrutura.** Entidades e repositórios JPA, integrações HTTP, mensageria, IA e cache têm adapters próprios. A infraestrutura converte as projeções e os identificadores de cache usados em versões anteriores.
4. **Apresentação.** Controllers REST e página pública dependem de contratos da aplicação. A tradução de exceções mantém códigos, mensagens e escopo de rotas. ArchUnit verifica o bytecode, incluindo os mapeadores gerados.
5. **Limpeza.** Cada tipo nomeado tem arquivo próprio. A verificação cobre o fonte de produção e testes e também o bytecode de produção, inclusive builders anteriormente gerados como classes aninhadas pelo Lombok. A tabela de migração cobre as 900 declarações nomeadas de produção encontradas no snapshot inicial.

## Alternativa por contexto

Se as equipes passarem a publicar ou manter funcionalidades de forma independente, uma alternativa é agrupar `order`, `inventory`, `market` e `support`, cada um com as quatro camadas. As consultas que combinam peças e pedidos e a relação dos tickets com os usuários precisariam de portas entre os contextos. A entrega atual usa um módulo organizado por camada.

## Débitos e limites de verificação

- `MarketSlug` usa o locale padrão da JVM na conversão para minúsculas. Mudar essa regra pode alterar chaves de produtos já armazenadas.
- A representação textual histórica de `User` inclui o campo de senha. O uso dessa representação em logs merece revisão separada.
- A cobertura por pacote e a compilação do teste de insights já apresentavam falhas no snapshot inicial. O resultado acima corresponde à revisão final. As revisões intermediárias não têm todas uma execução completa de `verify` aprovada.
- A comparação do OpenAPI verifica o contrato publicado. Os testes HTTP e de persistência exercitam o comportamento coberto pela suíte. Chamadas a provedores externos com credenciais de produção ficaram fora da validação.
