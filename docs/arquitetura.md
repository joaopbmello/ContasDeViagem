# Arquitetura

O ContasDeViagem é um app Kotlin Multiplatform com Compose Multiplatform, em que todo o código do app fica no módulo `shared`, em `commonMain`. Os módulos `androidApp` e `desktopApp` servem apenas para abrir a janela e informar ao app em qual pasta ele pode guardar seus arquivos.

## Camadas

O código foi separado em três pacotes, com as dependências sempre apontando para o domínio.

```mermaid
flowchart TB
    subgraph apresentacao["presentation"]
        Telas["Telas Compose<br/>ViagensScreen, ViagemScreen,<br/>NovaViagemScreen, NovaDespesaScreen"]
        VM["ViewModels<br/>ViagensViewModel, NovaViagemViewModel,<br/>NovaDespesaViewModel"]
        Telas -- eventos --> VM
        VM -- "StateFlow (EstadoTela)" --> Telas
    end

    subgraph dominio["domain"]
        Entidades["Viagem, Despesa"]
        Interface["RepositorioDeViagens<br/>(interface)"]
        Falhas["FalhaDoBackend<br/>SemConexao, RespostaInvalida"]
    end

    subgraph dados["data"]
        ComCache["RepositorioComCache"]
        Remoto["RepositorioRemoto<br/>Ktor + kotlinx.serialization"]
        Cache["CacheEmDataStore<br/>DataStore Preferences"]
        DTOs["ViagemDto, DespesaDto"]
        ComCache --> Remoto
        ComCache --> Cache
        Remoto --> DTOs
        Cache --> DTOs
    end

    Modulo["di/ModuloDoApp<br/>monta as peças"]

    VM --> Interface
    ComCache -. implementa .-> Interface
    Remoto -. implementa .-> Interface
    Modulo --> ComCache
    Modulo --> VM
    Remoto --> Supabase[("Supabase<br/>PostgREST")]
    Cache --> Arquivo[("arquivo no aparelho")]
```

O domínio (`domain`) reúne as entidades `Viagem` e `Despesa`, a interface `RepositorioDeViagens` e as falhas com nome, em `FalhaDoBackend`. É a única camada que não importa nenhuma biblioteca, nem Compose, nem Ktor, nem DataStore, o que permite que as outras dependam dela sem que ela dependa de nada.

Os dados (`data`) ficam com as implementações do repositório. Os DTOs, que seguem o formato das linhas do banco em `snake_case`, não saem desse pacote, uma vez que o resto do app só conhece `Viagem` e `Despesa`.

A apresentação (`presentation`) tem as telas e os ViewModels. As telas não guardam estado, apenas recebem o estado pronto e devolvem os eventos do usuário.

Por fim, o `ModuloDoApp`, em `di`, é o único lugar em que as peças são criadas e ligadas umas às outras.

## O caminho de um dado, do backend até a tela

Quando a `ViagensScreen` abre, o `ViagensViewModel` chama `carregar()` e o estado passa a ser `EstadoTela.Carregando`, o que faz a tela mostrar o indicador de carregamento. Em seguida, numa corrotina do `viewModelScope`, o ViewModel pede a lista com `repositorio.listar()`.

Quem recebe esse pedido é o `RepositorioComCache`, que o repassa ao `RepositorioRemoto`. Este faz `GET /rest/v1/viagens?select=*,despesas(*)` no Supabase com o Ktor Client e lê a resposta como `List<ViagemDto>`. Duas configurações do cliente importam aqui: com `ignoreUnknownKeys = true`, colunas que o app não conhece são ignoradas em vez de quebrar a leitura, e com `expectSuccess = true`, respostas 4xx e 5xx viram exceção em vez de serem lidas como se fossem a lista. Cada `ViagemDto` é então convertido em `Viagem` por `paraDominio()`.

De volta ao `RepositorioComCache`, a lista é guardada no DataStore e devolvida como `ListaDeViagens`. O ViewModel publica `EstadoTela.Sucesso(viagens)` no seu `StateFlow`, ou `Vazio`, caso a lista venha vazia. A tela lê esse estado com `collectAsStateWithLifecycle()`, e um `when` sem `else` decide o que desenhar.

O caminho muda quando algo dá errado. O `RepositorioRemoto` traduz as exceções do Ktor em `FalhaDoBackend`: erro 4xx ou 5xx e JSON fora do formato viram `RespostaInvalida`, enquanto qualquer falha em que não houve resposta (sem internet, servidor fora do ar, tempo esgotado) vira `SemConexao`.

No caso de `SemConexao`, o `RepositorioComCache` devolve as viagens que estavam guardadas, marcadas como desatualizadas, e a tela mostra a lista com um aviso no topo. Só quando não há nada guardado a falha segue até o ViewModel, que a transforma em `EstadoTela.Erro.SemConexao` ou `EstadoTela.Erro.RespostaInvalida`, cada uma com título e mensagem próprios e um botão "Tentar de novo".

Já ao salvar uma viagem ou despesa, uma falha não apaga nada. O formulário continua preenchido e um aviso aparece acima do botão, para que o usuário possa tentar de novo sem digitar tudo outra vez.

## Por que o estado é gerenciado assim

O estado fica num ViewModel com `StateFlow` porque assim ele sobrevive à rotação da tela e à navegação, e a corrotina de carregamento é cancelada sozinha quando o ViewModel deixa de existir. O `MutableStateFlow` é privado, então só o ViewModel altera o estado, e as telas apenas leem.

Os estados possíveis estão na interface selada `EstadoTela` (`Carregando`, `Vazio`, `Sucesso`, `Erro.SemConexao` e `Erro.RespostaInvalida`). Por ser selada, o compilador conhece todos os casos, e um `when` sem `else` deixa de compilar se um estado novo não for tratado na tela. O que evita que o app chegue a um caso esquecido e mostre uma tela em branco.

As telas sem estado também têm uma vantagem prática. Como recebem tudo por parâmetro, as previews e os testes de interface conseguem montar qualquer estado sem rede e sem ViewModel.

O repositório declarado por interface segue a mesma lógica. Os ViewModels não sabem de onde vêm os dados, e nos testes recebem um dublê (`RepositorioFalso`) que responde na hora ou falha quando mandado.

## Por que a injeção de dependências é manual

O app tem um repositório e três ViewModels, e uma classe comum, o `ModuloDoApp`, monta tudo em poucas linhas. Além disso, o compilador confere essa montagem, então uma peça faltando aparece como erro ao compilar, e não ao abrir a tela.

O Koin traria mais uma biblioteca e mais uma forma de errar, sem ganho real para um app desse tamanho. Caso o app cresça, trocar o `ModuloDoApp` por um módulo do Koin não exige mudar os ViewModels, uma vez que eles já recebem tudo pelo construtor.

## Por que a persistência é com DataStore

O app só precisa guardar uma cópia da última lista recebida, para conseguir abrir sem rede. Não há consultas, filtros nem relações a resolver no aparelho, já que o banco de verdade é o Supabase.

Dessa forma, o DataStore Preferences é suficiente. A lista é gravada como um texto JSON, com os mesmos DTOs da rede, a cada resposta do backend, e lida de volta quando falta conexão. Room ou SQLDelight exigiriam esquema, migrações e geração de código para guardar uma única lista.

A pasta do arquivo vem de cada plataforma: `filesDir` no Android, `~/.contasdeviagem` no desktop e a pasta Documents no iOS.

## Backend

O backend é o Supabase (PostgreSQL), acessado pela API REST que o PostgREST gera a partir das tabelas. O esquema está em [`supabase/schema.sql`](../supabase/schema.sql), com as tabelas `viagens` e `despesas`, as permissões e as regras de segurança (RLS).

A chave usada no app é a publicável do Supabase, feita justamente para ficar dentro de aplicativos. Sozinha, ela só dá ao papel `anon` o que as regras do banco permitem, que é ler e criar viagens e despesas, sem alterar nem apagar nada. A chave secreta e a senha do banco não estão no repositório.

## Testes

Os testes ficam em `shared/src/commonTest` e rodam no alvo desktop com `./gradlew :shared:jvmTest`, inclusive no CI.

Os de ViewModel usam Turbine, `runTest` e um `StandardTestDispatcher` no lugar do `Main`, e cobrem a sequência de carregando a sucesso, a lista vazia, cada falha, o tentar de novo, os dados desatualizados e os eventos de salvar. Os de interface, com `runComposeUiTest`, passam por cada estado da lista, pelo formulário inválido e válido, pela tela da viagem e pela navegação.

Há ainda os testes da camada de dados. O `RepositorioRemoto` é testado com o `MockEngine` do Ktor, inclusive em cada falha, e o `RepositorioComCache` em três situações: com conexão ele guarda, sem conexão ele devolve o que estava guardado, e sem nada guardado o erro continua.
