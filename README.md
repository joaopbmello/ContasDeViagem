# ContasDeViagem

Aplicativo móvel para registro de despesas de viagem e geração da prestação de contas. Projeto da disciplina DIM0524 — Desenvolvimento de Sistemas para Dispositivos Móveis, UFRN, 2026.2.

## Equipe

| Nome | Matrícula | Papel |
|---|---|---|
| João Mello | 20250050643 | Desenvolvimento integral (equipe de um integrante) |

**Coorte de apresentação:** B

## Vídeos

- Sprint 0: https://drive.google.com/file/d/1n7WC4DXrIGBSrXHMZNYD5Gspc28wOtb7/view
- Sprint 1: https://drive.google.com/file/d/1rRtJx4mMn5j6U4KTWovo6HP-xtek0bT7/view
- Sprint 2: https://drive.google.com/file/d/1iTW3hMi3hAV_zZxKdrnF4j1MntI30J8P/view

## Alvos

Android (prioritário) e desktop. Os alvos iOS estão declarados no projeto, mas não são compiláveis no ambiente de desenvolvimento usado.

## Baixar o app

O APK de debug para Android está na [última release](https://github.com/joaopbmello/ContasDeViagem/releases/latest). No celular, baixe o arquivo `.apk` e permita a instalação de fontes desconhecidas quando o Android pedir.

## Rodar o projeto

### Pré-requisitos

- **JDK 21**. O Android Studio já traz um; fora dele, o [Temurin 21](https://adoptium.net/) serve.
- **Android Studio** (Panda ou mais novo), só para rodar no Android. Para o desktop e os testes, basta o JDK.
- Git.

### Passos

```bash
git clone https://github.com/joaopbmello/ContasDeViagem.git
cd ContasDeViagem
```

| O quê | Windows (PowerShell) | Linux / macOS |
|---|---|---|
| App no desktop | `.\gradlew.bat :desktopApp:run` | `./gradlew :desktopApp:run` |
| App no Android (emulador ou celular conectado) | `.\gradlew.bat :androidApp:installDebug` | `./gradlew :androidApp:installDebug` |
| Gerar o APK de debug | `.\gradlew.bat :androidApp:assembleDebug` | `./gradlew :androidApp:assembleDebug` |
| Testes (ViewModel, interface e dados) | `.\gradlew.bat :shared:jvmTest` | `./gradlew :shared:jvmTest` |
| Estilo e qualidade | `.\gradlew.bat ktlintCheck detekt` | `./gradlew ktlintCheck detekt` |

O APK gerado fica em `androidApp/build/outputs/apk/debug/`. O relatório dos testes fica em `shared/build/reports/tests/jvmTest/index.html`.

A primeira execução baixa o Gradle e as dependências e pode levar alguns minutos. No Linux, os testes de interface precisam de `libgl1 libegl1 libfontconfig1` (`sudo apt-get install -y libgl1 libegl1 libfontconfig1`).

### Backend

O app já vem apontando para o projeto Supabase da disciplina, com dados fictícios. Não é preciso configurar nada para rodar.

Para usar outro projeto Supabase:

1. Crie um projeto em [supabase.com](https://supabase.com).
2. No **SQL Editor**, rode o arquivo [`supabase/schema.sql`](supabase/schema.sql). Ele cria as tabelas, as permissões e alguns dados de exemplo.
3. Em **Project Settings → API Keys**, copie a URL do projeto e a **Publishable key**.
4. Troque os dois valores em `shared/src/commonMain/kotlin/io/github/joaopbmello/contasdeviagem/data/remoto/Backend.kt`. A URL termina em `/rest/v1/`.

## Arquitetura

As camadas, o caminho de um dado do backend até a tela e as justificativas estão em [`docs/arquitetura.md`](docs/arquitetura.md).

## Ambiente

Desenvolvido em Windows. O `kdoctor` é exclusivo de macOS; a verificação de ambiente foi feita pelas checagens do plugin de Kotlin Multiplatform no Android Studio.

## Deep link

Com o app instalado no emulador, o comando abaixo abre direto a viagem 1:

    adb shell am start -a android.intent.action.VIEW -d "contasdeviagem://viagem/1"

Um id inexistente, como 99, mostra a tela de viagem não encontrada.

## Acessibilidade

Testado com o TalkBack no emulador. O que foi verificado:

- Títulos de tela anunciados como cabeçalho
- Cada cartão de viagem e de despesa lido como um bloco só
- Botões com texto visível (Voltar, Nova viagem, Lançar despesa, Salvar)
- Mensagens de erro dos formulários anunciadas junto do campo
- Opções de comprovante lidas como botões de opção
- Alvos de toque de pelo menos 48 dp
- Cores só pelos papéis do tema, sem cor fixa
